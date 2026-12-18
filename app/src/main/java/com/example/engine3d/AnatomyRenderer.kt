package com.example.engine3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.data.OrgansData
import com.example.model.AnatomyLayerMode
import com.example.model.CameraViewPreset
import com.example.model.OrganCategory
import com.example.model.OrganSystemId
import com.example.model.Vec3
import com.example.physiology.PhysiologyProcessId
import com.example.physiology.PhysiologySnapshot
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class RenderSceneConfig(
    val selectedOrganId: String? = null,
    val hoveredOrganId: String? = null,
    val activeSystem: OrganSystemId = OrganSystemId.ALL,
    val layerMode: AnatomyLayerMode = AnatomyLayerMode.FULL_STUDIO,
    val hiddenOrganIds: Set<String> = emptySet(),
    val isolatedOrganId: String? = null,
    val showBodyShell: Boolean = false,
    val showSkeletalOverlay: Boolean = true,
    val showMuscularOverlay: Boolean = false,
    val physiologyPlaying: Boolean = true,
    val heartRateBpm: Int = 72,
    val activeProcess: PhysiologyProcessId = PhysiologyProcessId.CARDIOVASCULAR,
    val showFlowParticles: Boolean = true,
    val physiologySnapshot: PhysiologySnapshot = PhysiologySnapshot()
)

private class GpuMesh(
    val posBuf: FloatBuffer,
    val normBuf: FloatBuffer,
    val idxBuf: ShortBuffer,
    val indexCount: Int,
    val meshData: MeshData
)

class AnatomyRenderer(
    private val modelRepository: ModelRepository
) : GLSurfaceView.Renderer {

    @Volatile
    var sceneConfig: RenderSceneConfig = RenderSceneConfig()

    // Studio hero framing on launch (thorax, shoulders, vessels, nerves, viscera)
    private var curYawDeg = 22f
    private var curPitchDeg = 8f
    private var curDistance = 2.05f
    private var curTargetX = 0f
    private var curTargetY = 0.48f
    private var curTargetZ = 0f

    @Volatile var targetYawDeg = 22f
    @Volatile var targetPitchDeg = 8f
    @Volatile var targetDistance = 2.05f
    @Volatile var targetFocusX = 0f
    @Volatile var targetFocusY = 0.48f
    @Volatile var targetFocusZ = 0f

    private var viewportWidth = 1
    private var viewportHeight = 1

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private var shaderProgram = 0
    private var aPosition = 0
    private var aNormal = 0
    private var uMvpMatrix = 0
    private var uModelMatrix = 0
    private var uCameraPos = 0
    private var uBaseColor = 0
    private var uAlpha = 0
    private var uEmissive = 0
    private var uRimStrength = 0
    private var uGlossiness = 0

    private val gpuMeshes = HashMap<String, GpuMesh>()
    private var bodyShellGpu: GpuMesh? = null
    private var simTimeSec = 0f
    private var lastFrameNs = System.nanoTime()

    private val heartIds = setOf("right_atrium", "left_atrium", "right_ventricle", "left_ventricle", "aorta")
    private val lungIds = setOf("right_lung", "left_lung", "ribcage")
    private val particleRenderer = PhysiologyParticleRenderer()

    @Volatile
    var meshVersionToSync = 0
    private var syncedMeshVersion = -1

    fun applyPreset(preset: CameraViewPreset) {
        targetYawDeg = preset.yawDeg
        targetPitchDeg = preset.pitchDeg
        if (preset == CameraViewPreset.RESET) {
            targetDistance = 2.05f
            targetFocusX = 0f
            targetFocusY = 0.48f
            targetFocusZ = 0f
        }
    }

    fun focusOn(target: Vec3, distance: Float) {
        targetFocusX = target.x
        targetFocusY = target.y
        targetFocusZ = target.z
        targetDistance = distance.coerceIn(0.60f, 4.8f)
    }

    fun orbitBy(deltaYaw: Float, deltaPitch: Float) {
        targetYawDeg += deltaYaw
        targetPitchDeg = (targetPitchDeg + deltaPitch).coerceIn(-75f, 75f)
    }

    fun zoomBy(scaleFactor: Float) {
        targetDistance = (targetDistance / scaleFactor).coerceIn(0.50f, 5.2f)
    }

    fun panBy(dxScreen: Float, dyScreen: Float) {
        val yawRad = targetYawDeg * PI.toFloat() / 180f
        val panSpeed = targetDistance * 0.0014f
        val rightX = cos(yawRad)
        val rightZ = -sin(yawRad)
        targetFocusX = (targetFocusX - rightX * dxScreen * panSpeed).coerceIn(-1.2f, 1.2f)
        targetFocusZ = (targetFocusZ - rightZ * dxScreen * panSpeed).coerceIn(-1.2f, 1.2f)
        targetFocusY = (targetFocusY + dyScreen * panSpeed).coerceIn(-1.5f, 1.8f)
    }

    fun pickOrganAt(tapX: Float, tapY: Float): String? {
        if (viewportWidth <= 0 || viewportHeight <= 0) return null
        val ndcX = (2f * tapX) / viewportWidth - 1f
        val ndcY = 1f - (2f * tapY) / viewportHeight

        val vp = FloatArray(16)
        val invVp = FloatArray(16)
        synchronized(this) {
            Matrix.multiplyMM(vp, 0, projMatrix, 0, viewMatrix, 0)
        }
        if (!Matrix.invertM(invVp, 0, vp, 0)) return null

        val nearWorld = FloatArray(4)
        val farWorld = FloatArray(4)
        Matrix.multiplyMV(nearWorld, 0, invVp, 0, floatArrayOf(ndcX, ndcY, -1f, 1f), 0)
        Matrix.multiplyMV(farWorld, 0, invVp, 0, floatArrayOf(ndcX, ndcY, 1f, 1f), 0)
        if (abs(nearWorld[3]) < 1e-6f || abs(farWorld[3]) < 1e-6f) return null

        val origin = Vec3(nearWorld[0] / nearWorld[3], nearWorld[1] / nearWorld[3], nearWorld[2] / nearWorld[3])
        val farPt = Vec3(farWorld[0] / farWorld[3], farWorld[1] / farWorld[3], farWorld[2] / farWorld[3])
        val dir = normalize(Vec3(farPt.x - origin.x, farPt.y - origin.y, farPt.z - origin.z))

        val cfg = sceneConfig
        var bestOrganId: String? = null
        var bestDist = Float.MAX_VALUE

        for (organ in OrgansData.allOrgans) {
            if (!isOrganVisible(organ.id, cfg)) continue
            val gpu = gpuMeshes[organ.id] ?: continue
            val hitDist = rayHitMeshOrSphere(origin, dir, gpu.meshData)
            if (hitDist != null) {
                val effectiveDist = if (organ.isBodyOverlay) hitDist + 0.08f else hitDist
                if (effectiveDist < bestDist) {
                    bestDist = effectiveDist
                    bestOrganId = organ.id
                }
            }
        }
        return bestOrganId
    }

    private fun rayHitMeshOrSphere(origin: Vec3, dir: Vec3, mesh: MeshData): Float? {
        val ocX = origin.x - mesh.center.x
        val ocY = origin.y - mesh.center.y
        val ocZ = origin.z - mesh.center.z
        val b = ocX * dir.x + ocY * dir.y + ocZ * dir.z
        val r = mesh.boundingRadius * 1.12f
        val c = ocX * ocX + ocY * ocY + ocZ * ocZ - r * r
        val disc = b * b - c
        if (disc < 0f) return null

        var closestT = Float.MAX_VALUE
        val pos = mesh.positions
        val idx = mesh.indices
        for (i in idx.indices step 3) {
            val i0 = (idx[i].toInt() and 0xFFFF) * 3
            val i1 = (idx[i + 1].toInt() and 0xFFFF) * 3
            val i2 = (idx[i + 2].toInt() and 0xFFFF) * 3
            val t = rayTriangleIntersect(
                origin, dir,
                pos[i0], pos[i0 + 1], pos[i0 + 2],
                pos[i1], pos[i1 + 1], pos[i1 + 2],
                pos[i2], pos[i2 + 1], pos[i2 + 2]
            )
            if (t != null && t < closestT) {
                closestT = t
            }
        }
        return if (closestT < Float.MAX_VALUE) closestT else null
    }

    private fun rayTriangleIntersect(
        orig: Vec3, dir: Vec3,
        v0x: Float, v0y: Float, v0z: Float,
        v1x: Float, v1y: Float, v1z: Float,
        v2x: Float, v2y: Float, v2z: Float
    ): Float? {
        val e1x = v1x - v0x; val e1y = v1y - v0y; val e1z = v1z - v0z
        val e2x = v2x - v0x; val e2y = v2y - v0y; val e2z = v2z - v0z
        val px = dir.y * e2z - dir.z * e2y
        val py = dir.z * e2x - dir.x * e2z
        val pz = dir.x * e2y - dir.y * e2x
        val det = e1x * px + e1y * py + e1z * pz
        if (abs(det) < 1e-6f) return null
        val invDet = 1f / det
        val tx = orig.x - v0x; val ty = orig.y - v0y; val tz = orig.z - v0z
        val u = (tx * px + ty * py + tz * pz) * invDet
        if (u < 0f || u > 1f) return null
        val qx = ty * e1z - tz * e1y
        val qy = tz * e1x - tx * e1z
        val qz = tx * e1y - ty * e1x
        val v = (dir.x * qx + dir.y * qy + dir.z * qz) * invDet
        if (v < 0f || u + v > 1f) return null
        val t = (e2x * qx + e2y * qy + e2z * qz) * invDet
        return if (t > 0.01f) t else null
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        // Clinical obsidian-black studio background matching BioDigital medical visualization
        GLES20.glClearColor(0.012f, 0.016f, 0.024f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)

        shaderProgram = buildProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        aPosition = GLES20.glGetAttribLocation(shaderProgram, "aPosition")
        aNormal = GLES20.glGetAttribLocation(shaderProgram, "aNormal")
        uMvpMatrix = GLES20.glGetUniformLocation(shaderProgram, "uMvpMatrix")
        uModelMatrix = GLES20.glGetUniformLocation(shaderProgram, "uModelMatrix")
        uCameraPos = GLES20.glGetUniformLocation(shaderProgram, "uCameraPos")
        uBaseColor = GLES20.glGetUniformLocation(shaderProgram, "uBaseColor")
        uAlpha = GLES20.glGetUniformLocation(shaderProgram, "uAlpha")
        uEmissive = GLES20.glGetUniformLocation(shaderProgram, "uEmissive")
        uRimStrength = GLES20.glGetUniformLocation(shaderProgram, "uRimStrength")
        uGlossiness = GLES20.glGetUniformLocation(shaderProgram, "uGlossiness")

        particleRenderer.init()
        syncMeshesFromRepo()
    }

    private fun syncMeshesFromRepo() {
        val shell = modelRepository.getBodyShellMesh()
        bodyShellGpu = GpuMesh(
            shell.toPositionBuffer(),
            shell.toNormalBuffer(),
            shell.toIndexBuffer(),
            shell.indices.size,
            shell
        )
        for (organ in OrgansData.allOrgans) {
            val mesh = modelRepository.getMeshForOrgan(organ.id)
                ?: AnatomicalMeshBuilder.buildOrganMesh(organ.id)
            gpuMeshes[organ.id] = GpuMesh(
                mesh.toPositionBuffer(),
                mesh.toNormalBuffer(),
                mesh.toIndexBuffer(),
                mesh.indices.size,
                mesh
            )
        }
        syncedMeshVersion = meshVersionToSync
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportWidth = max(width, 1)
        viewportHeight = max(height, 1)
        GLES20.glViewport(0, 0, viewportWidth, viewportHeight)
        val aspect = viewportWidth.toFloat() / viewportHeight.toFloat()
        Matrix.perspectiveM(projMatrix, 0, 38f, aspect, 0.08f, 30f)
    }

    override fun onDrawFrame(gl: GL10?) {
        if (syncedMeshVersion != meshVersionToSync) {
            syncMeshesFromRepo()
        }

        val nowNs = System.nanoTime()
        val dt = ((nowNs - lastFrameNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
        lastFrameNs = nowNs

        val cfg = sceneConfig
        if (cfg.physiologyPlaying) {
            simTimeSec += dt
        }

        val lerp = 0.16f
        curYawDeg += (targetYawDeg - curYawDeg) * lerp
        curPitchDeg += (targetPitchDeg - curPitchDeg) * lerp
        curDistance += (targetDistance - curDistance) * lerp
        curTargetX += (targetFocusX - curTargetX) * lerp
        curTargetY += (targetFocusY - curTargetY) * lerp
        curTargetZ += (targetFocusZ - curTargetZ) * lerp

        val yawRad = curYawDeg * PI.toFloat() / 180f
        val pitchRad = curPitchDeg * PI.toFloat() / 180f
        val camX = curTargetX + curDistance * cos(pitchRad) * sin(yawRad)
        val camY = curTargetY + curDistance * sin(pitchRad)
        val camZ = curTargetZ + curDistance * cos(pitchRad) * cos(yawRad)

        synchronized(this) {
            Matrix.setLookAtM(
                viewMatrix, 0,
                camX, camY, camZ,
                curTargetX, curTargetY, curTargetZ,
                0f, 1f, 0f
            )
        }

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(shaderProgram)
        GLES20.glUniform3f(uCameraPos, camX, camY, camZ)

        // Synchronized Scientifically Grounded Physiological Waveforms
        val snap = cfg.physiologySnapshot
        val systoleWave = snap.elastance
        val heartbeatScale = if (cfg.physiologyPlaying) 1f + 0.055f * systoleWave else 1f
        val aortaScale = if (cfg.physiologyPlaying) 1f + 0.036f * snap.bpNorm else 1f
        val lungScale = if (cfg.physiologyPlaying) {
            val amp = if (cfg.activeProcess == PhysiologyProcessId.RESPIRATORY) 0.068f else 0.022f
            1f + amp * snap.lungVolNorm
        } else 1f
        val ribScale = if (cfg.physiologyPlaying && cfg.activeProcess == PhysiologyProcessId.RESPIRATORY) {
            1f + 0.032f * snap.lungVolNorm
        } else 1f
        val nervePulse = if (cfg.physiologyPlaying) {
            val spk = ((snap.fhnV + 1.0f) / 2.2f).coerceIn(0f, 1f)
            if (cfg.activeProcess == PhysiologyProcessId.NERVOUS) 0.14f + 0.36f * spk else 0.08f + 0.10f * spk
        } else 0.04f
        val selectPulse = 0.26f + 0.12f * sin(simTimeSec * 4.2f)
        val limbHingeDeg = if (cfg.physiologyPlaying && cfg.activeProcess == PhysiologyProcessId.MUSCULOSKELETAL) {
            (snap.elbowDeg - 28f) * 0.22f
        } else 0f

        GLES20.glDisable(GLES20.GL_BLEND)
        GLES20.glDepthMask(true)

        val translucentQueue = ArrayList<Pair<GpuMesh, RenderMeta>>()

        for (organ in OrgansData.allOrgans) {
            if (!isOrganVisible(organ.id, cfg)) continue
            val gpu = gpuMeshes[organ.id] ?: continue

            val isSelected = cfg.selectedOrganId == organ.id
            val isHovered = cfg.hoveredOrganId == organ.id
            val inActiveSystem = cfg.activeSystem == OrganSystemId.ALL || organ.systems.contains(cfg.activeSystem)

            // Gently ghost non-essential outer structures during active flow visualization so internal particles shine
            val isProcessFocus = when (cfg.activeProcess) {
                PhysiologyProcessId.CARDIOVASCULAR -> organ.id in heartIds || organ.id in setOf("arterial_tree", "venous_tree")
                PhysiologyProcessId.RESPIRATORY -> organ.id in setOf("right_lung", "left_lung", "trachea", "bronchi")
                PhysiologyProcessId.NERVOUS -> organ.id in setOf("cerebrum", "cerebellum", "brainstem", "peripheral_nerves")
                PhysiologyProcessId.DIGESTIVE -> organ.id in setOf("stomach", "liver", "pancreas", "small_intestine", "large_intestine", "gallbladder")
                PhysiologyProcessId.RENAL -> organ.id in setOf("right_kidney", "left_kidney", "urinary_bladder", "aorta")
                PhysiologyProcessId.MUSCULOSKELETAL -> organ.id in setOf("musculature_limbs", "musculature_torso", "upper_limb_bones", "lower_limb_bones", "pelvis")
            }

            val shouldGhost = (!inActiveSystem && !isSelected) ||
                (cfg.showFlowParticles && cfg.activeProcess == PhysiologyProcessId.RENAL && organ.id in setOf("small_intestine", "large_intestine", "liver", "ribcage") && !isSelected) ||
                (cfg.showFlowParticles && cfg.activeProcess == PhysiologyProcessId.CARDIOVASCULAR && organ.id == "ribcage" && !isSelected) ||
                (cfg.showFlowParticles && cfg.activeProcess == PhysiologyProcessId.DIGESTIVE && organ.id == "ribcage" && !isSelected) ||
                (cfg.showFlowParticles && cfg.activeProcess == PhysiologyProcessId.NERVOUS && organ.id in setOf("skull", "ribcage") && !isSelected)

            val physEmissive = when {
                organ.id in setOf("left_ventricle", "right_ventricle", "left_atrium", "right_atrium") -> 0.22f * systoleWave
                organ.id == "aorta" || organ.id == "arterial_tree" -> 0.20f * snap.bpNorm
                organ.id == "peripheral_nerves" || (cfg.activeProcess == PhysiologyProcessId.NERVOUS && organ.id == "cerebrum") -> nervePulse
                cfg.activeProcess == PhysiologyProcessId.RESPIRATORY && organ.id in setOf("right_lung", "left_lung") -> 0.16f * snap.lungVolNorm
                cfg.activeProcess == PhysiologyProcessId.DIGESTIVE && organ.id in setOf("stomach", "small_intestine") -> 0.14f * snap.peristalsisWave
                cfg.activeProcess == PhysiologyProcessId.RENAL && organ.id in setOf("right_kidney", "left_kidney") -> 0.16f + 0.14f * snap.ureterPulse
                cfg.activeProcess == PhysiologyProcessId.MUSCULOSKELETAL && organ.id in setOf("musculature_limbs", "musculature_torso") -> 0.26f * snap.muscleAct
                organ.id == "lymphatic_system" -> 0.06f
                else -> 0f
            }

            val scalePulse = when {
                organ.id == "aorta" -> aortaScale
                organ.id in heartIds -> heartbeatScale
                organ.id == "ribcage" -> ribScale
                organ.id in lungIds -> lungScale
                organ.id == "stomach" && cfg.activeProcess == PhysiologyProcessId.DIGESTIVE -> 1f + 0.045f * snap.peristalsisWave
                organ.id == "small_intestine" && cfg.activeProcess == PhysiologyProcessId.DIGESTIVE -> 1f + 0.025f * sin(simTimeSec * 2.8f)
                organ.id == "urinary_bladder" && cfg.activeProcess == PhysiologyProcessId.RENAL -> 0.88f + 0.30f * (snap.bladderPct / 100f)
                organ.id in setOf("musculature_limbs", "musculature_torso") && cfg.activeProcess == PhysiologyProcessId.MUSCULOSKELETAL -> 1f + 0.055f * snap.muscleAct
                else -> 1f
            }

            val tiltDeg = when {
                organ.id in setOf("upper_limb_bones", "musculature_limbs") -> limbHingeDeg
                organ.id == "lower_limb_bones" -> -limbHingeDeg * 0.45f
                else -> 0f
            }

            val meta = RenderMeta(
                r = organ.colorRgb.first,
                g = organ.colorRgb.second,
                b = organ.colorRgb.third,
                alpha = when {
                    isSelected -> 1f
                    shouldGhost -> 0.16f
                    else -> 1f
                },
                emissive = when {
                    isSelected -> selectPulse
                    isHovered -> 0.22f
                    isProcessFocus && cfg.showFlowParticles -> 0.08f + physEmissive
                    inActiveSystem && cfg.activeSystem != OrganSystemId.ALL -> 0.08f + physEmissive
                    else -> physEmissive
                },
                rimStrength = when {
                    isSelected -> 0.72f
                    organ.category == OrganCategory.SKELETAL -> 0.10f
                    else -> 0.16f
                },
                glossiness = organ.glossiness,
                scalePulse = scalePulse,
                hingeTiltDeg = tiltDeg
            )

            if (meta.alpha < 0.99f) {
                translucentQueue.add(gpu to meta)
            } else {
                drawGpuMesh(gpu, meta)
            }
        }

        // Translucent ghosted organs + optional Body Silhouette Shell
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glDepthMask(false)

        for ((gpu, meta) in translucentQueue) {
            drawGpuMesh(gpu, meta)
        }

        if (cfg.showBodyShell && cfg.isolatedOrganId == null) {
            bodyShellGpu?.let { shell ->
                drawGpuMesh(
                    shell,
                    RenderMeta(
                        r = 0.24f,
                        g = 0.65f,
                        b = 0.90f,
                        alpha = 0.10f,
                        emissive = 0.02f,
                        rimStrength = 0.80f,
                        glossiness = 0.5f,
                        scalePulse = 1f
                    )
                )
            }
        }

        GLES20.glDepthMask(true)
        GLES20.glDisable(GLES20.GL_BLEND)

        // Draw live glowing 3D physiological flow particles over the translucent anatomy
        if (cfg.showFlowParticles) {
            val vp = FloatArray(16)
            Matrix.multiplyMM(vp, 0, projMatrix, 0, viewMatrix, 0)
            particleRenderer.draw(vp, cfg.activeProcess, snap)
        }
    }

    private fun isOrganVisible(organId: String, cfg: RenderSceneConfig): Boolean {
        if (cfg.isolatedOrganId != null) {
            return cfg.isolatedOrganId == organId
        }
        if (organId in cfg.hiddenOrganIds) return false

        // Layer Dissection Modes
        when (cfg.layerMode) {
            AnatomyLayerMode.VISCERA_VESSELS -> {
                if (organId in setOf("skull", "clavicle_scapula", "ribcage", "upper_limb_bones", "lower_limb_bones", "musculature_torso", "musculature_limbs")) {
                    return cfg.selectedOrganId == organId
                }
            }
            AnatomyLayerMode.NEURO_VASCULAR -> {
                val keep = setOf(
                    "cerebrum", "cerebellum", "brainstem", "peripheral_nerves",
                    "right_atrium", "left_atrium", "right_ventricle", "left_ventricle",
                    "aorta", "arterial_tree", "venous_tree", "lymphatic_system", "spine"
                )
                if (organId !in keep && cfg.selectedOrganId != organId) return false
            }
            AnatomyLayerMode.SKELETAL_ONLY -> {
                val skel = setOf("skull", "clavicle_scapula", "ribcage", "spine", "upper_limb_bones", "pelvis", "lower_limb_bones")
                if (organId !in skel && cfg.selectedOrganId != organId) return false
            }
            AnatomyLayerMode.FULL_STUDIO, AnatomyLayerMode.MUSCULAR_SURFACE -> Unit
        }

        val isSkeletal = organId in setOf("skull", "clavicle_scapula", "ribcage", "spine", "upper_limb_bones", "pelvis", "lower_limb_bones")
        if (isSkeletal) {
            return cfg.showSkeletalOverlay || cfg.activeSystem == OrganSystemId.SKELETAL || cfg.selectedOrganId == organId
        }
        val isMuscular = organId in setOf("musculature_torso", "musculature_limbs")
        if (isMuscular) {
            return cfg.showMuscularOverlay ||
                cfg.layerMode == AnatomyLayerMode.MUSCULAR_SURFACE ||
                cfg.activeSystem == OrganSystemId.MUSCULAR ||
                cfg.selectedOrganId == organId
        }
        return true
    }

    private fun drawGpuMesh(gpu: GpuMesh, meta: RenderMeta) {
        Matrix.setIdentityM(modelMatrix, 0)
        if (meta.scalePulse != 1f || meta.hingeTiltDeg != 0f) {
            val c = gpu.meshData.center
            Matrix.translateM(modelMatrix, 0, c.x, c.y, c.z)
            if (meta.hingeTiltDeg != 0f) {
                Matrix.rotateM(modelMatrix, 0, meta.hingeTiltDeg, 1f, 0f, 0f)
            }
            if (meta.scalePulse != 1f) {
                Matrix.scaleM(modelMatrix, 0, meta.scalePulse, meta.scalePulse, meta.scalePulse)
            }
            Matrix.translateM(modelMatrix, 0, -c.x, -c.y, -c.z)
        }

        val vp = FloatArray(16)
        Matrix.multiplyMM(vp, 0, projMatrix, 0, viewMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, vp, 0, modelMatrix, 0)

        GLES20.glUniformMatrix4fv(uMvpMatrix, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelMatrix, 1, false, modelMatrix, 0)
        GLES20.glUniform3f(uBaseColor, meta.r, meta.g, meta.b)
        GLES20.glUniform1f(uAlpha, meta.alpha)
        GLES20.glUniform1f(uEmissive, meta.emissive)
        GLES20.glUniform1f(uRimStrength, meta.rimStrength)
        GLES20.glUniform1f(uGlossiness, meta.glossiness)

        gpu.posBuf.position(0)
        GLES20.glEnableVertexAttribArray(aPosition)
        GLES20.glVertexAttribPointer(aPosition, 3, GLES20.GL_FLOAT, false, 0, gpu.posBuf)

        gpu.normBuf.position(0)
        GLES20.glEnableVertexAttribArray(aNormal)
        GLES20.glVertexAttribPointer(aNormal, 3, GLES20.GL_FLOAT, false, 0, gpu.normBuf)

        gpu.idxBuf.position(0)
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, gpu.indexCount, GLES20.GL_UNSIGNED_SHORT, gpu.idxBuf)

        GLES20.glDisableVertexAttribArray(aPosition)
        GLES20.glDisableVertexAttribArray(aNormal)
    }

    private fun buildProgram(vsSource: String, fsSource: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vsSource)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fsSource)
        return GLES20.glCreateProgram().also { prog ->
            GLES20.glAttachShader(prog, vs)
            GLES20.glAttachShader(prog, fs)
            GLES20.glLinkProgram(prog)
        }
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        return shader
    }

    private fun normalize(v: Vec3): Vec3 {
        val l = sqrt(v.x * v.x + v.y * v.y + v.z * v.z).coerceAtLeast(1e-6f)
        return Vec3(v.x / l, v.y / l, v.z / l)
    }

    private data class RenderMeta(
        val r: Float,
        val g: Float,
        val b: Float,
        val alpha: Float,
        val emissive: Float,
        val rimStrength: Float,
        val glossiness: Float,
        val scalePulse: Float,
        val hingeTiltDeg: Float = 0f
    )

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMvpMatrix;
            uniform mat4 uModelMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            varying vec3 vWorldPos;
            varying vec3 vWorldNormal;
            void main() {
                vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
                vWorldPos = worldPos.xyz;
                vWorldNormal = normalize((uModelMatrix * vec4(aNormal, 0.0)).xyz);
                gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec3 uCameraPos;
            uniform vec3 uBaseColor;
            uniform float uAlpha;
            uniform float uEmissive;
            uniform float uRimStrength;
            uniform float uGlossiness;
            varying vec3 vWorldPos;
            varying vec3 vWorldNormal;
            void main() {
                vec3 N = normalize(vWorldNormal);
                vec3 V = normalize(uCameraPos - vWorldPos);
                // Three-point clinical studio lighting for crisp anatomical depth
                vec3 L1 = normalize(vec3(1.6, 2.4, 2.6));
                vec3 L2 = normalize(vec3(-2.1, 0.5, 1.0));
                vec3 L3 = normalize(vec3(0.0, -1.2, -2.0));
                float diff1 = max(dot(N, L1), 0.0);
                float diff2 = max(dot(N, L2), 0.0) * 0.36;
                float diff3 = max(dot(N, L3), 0.0) * 0.22;
                vec3 H1 = normalize(L1 + V);
                float shininess = mix(14.0, 56.0, uGlossiness);
                float spec = pow(max(dot(N, H1), 0.0), shininess) * (0.20 + 0.55 * uGlossiness);
                float fresnel = pow(1.0 - max(dot(N, V), 0.0), 2.8);
                vec3 rimColor = vec3(0.55, 0.88, 1.0) * fresnel * uRimStrength;
                vec3 lit = uBaseColor * (0.22 + 0.78 * diff1 + diff2 + diff3) + vec3(spec) + rimColor + uBaseColor * uEmissive;
                gl_FragColor = vec4(lit, uAlpha);
            }
        """
    }
}
