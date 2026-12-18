package com.example.engine3d

import android.opengl.GLES20
import com.example.model.Vec3
import com.example.physiology.PhysiologyProcessId
import com.example.physiology.PhysiologySnapshot
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders live, glowing 3D physiological flow particles (blood cells, O₂/CO₂ airflow,
 * neural action potentials, chyme peristalsis, renal filtrate, and motor sparks)
 * directly inside the OpenGL ES 2.0 3D anatomy viewport.
 */
class PhysiologyParticleRenderer {

    private var program = 0
    private var aPos = 0
    private var aColor = 0
    private var aSize = 0
    private var uVpMatrix = 0

    private val maxParticles = 240
    private val posData = FloatArray(maxParticles * 3)
    private val colorData = FloatArray(maxParticles * 4)
    private val sizeData = FloatArray(maxParticles)

    private val posBuf: FloatBuffer = ByteBuffer.allocateDirect(maxParticles * 3 * 4)
        .order(ByteOrder.nativeOrder()).asFloatBuffer()
    private val colorBuf: FloatBuffer = ByteBuffer.allocateDirect(maxParticles * 4 * 4)
        .order(ByteOrder.nativeOrder()).asFloatBuffer()
    private val sizeBuf: FloatBuffer = ByteBuffer.allocateDirect(maxParticles * 4)
        .order(ByteOrder.nativeOrder()).asFloatBuffer()

    // Anatomical coordinate splines matching AnatomicalMeshBuilder space (y ≈ -0.6..1.1)
    private val heartLv = Vec3(0.03f, 0.56f, 0.08f)
    private val heartRa = Vec3(-0.04f, 0.60f, 0.06f)
    private val aortaArch = Vec3(0.0f, 0.72f, 0.03f)
    private val aortaAbd = Vec3(-0.01f, 0.25f, -0.01f)
    private val headCenter = Vec3(0.0f, 1.00f, 0.01f)
    private val brainstem = Vec3(0.0f, 0.85f, -0.02f)
    private val spineMid = Vec3(0.0f, 0.45f, -0.07f)
    private val spineLow = Vec3(0.0f, 0.14f, -0.06f)
    private val shoulL = Vec3(0.24f, 0.68f, 0.0f)
    private val shoulR = Vec3(-0.24f, 0.68f, 0.0f)
    private val elbowL = Vec3(0.30f, 0.36f, 0.02f)
    private val elbowR = Vec3(-0.30f, 0.36f, 0.02f)
    private val handL = Vec3(0.34f, 0.04f, 0.05f)
    private val handR = Vec3(-0.34f, 0.04f, 0.05f)
    private val hipL = Vec3(0.11f, 0.08f, 0.0f)
    private val hipR = Vec3(-0.11f, 0.08f, 0.0f)
    private val kneeL = Vec3(0.12f, -0.32f, 0.02f)
    private val kneeR = Vec3(-0.12f, -0.32f, 0.02f)
    private val footL = Vec3(0.12f, -0.68f, 0.04f)
    private val footR = Vec3(-0.12f, -0.68f, 0.04f)

    private val lungL = Vec3(0.14f, 0.59f, 0.03f)
    private val lungR = Vec3(-0.14f, 0.59f, 0.03f)
    private val tracheaTop = Vec3(0.0f, 0.84f, 0.04f)
    private val tracheaBot = Vec3(0.0f, 0.68f, 0.02f)

    private val stomach = Vec3(0.08f, 0.33f, 0.07f)
    private val liver = Vec3(-0.10f, 0.38f, 0.08f)
    private val bladder = Vec3(0.0f, 0.04f, 0.07f)
    private val kidL = Vec3(0.09f, 0.30f, -0.05f)
    private val kidR = Vec3(-0.09f, 0.31f, -0.05f)

    fun init() {
        val vs = compile(GLES20.GL_VERTEX_SHADER, PARTICLE_VS)
        val fs = compile(GLES20.GL_FRAGMENT_SHADER, PARTICLE_FS)
        program = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs)
            GLES20.glAttachShader(it, fs)
            GLES20.glLinkProgram(it)
        }
        aPos = GLES20.glGetAttribLocation(program, "aPos")
        aColor = GLES20.glGetAttribLocation(program, "aColor")
        aSize = GLES20.glGetAttribLocation(program, "aSize")
        uVpMatrix = GLES20.glGetUniformLocation(program, "uVpMatrix")
    }

    fun draw(vpMatrix: FloatArray, process: PhysiologyProcessId, snap: PhysiologySnapshot) {
        if (program == 0) return
        var count = 0
        val t = snap.simTimeSec

        fun emit(x: Float, y: Float, z: Float, r: Float, g: Float, b: Float, a: Float, sz: Float) {
            if (count >= maxParticles) return
            val pi = count * 3
            val ci = count * 4
            posData[pi] = x; posData[pi + 1] = y; posData[pi + 2] = z
            colorData[ci] = r; colorData[ci + 1] = g; colorData[ci + 2] = b; colorData[ci + 3] = a
            sizeData[count] = sz
            count++
        }

        fun emitPath(
            pts: List<Vec3>,
            n: Int,
            speed: Float,
            r: Float, g: Float, b: Float, a: Float,
            sz: Float,
            bidirectional: Boolean = false,
            endColor: Triple<Float, Float, Float>? = null,
            phaseOffset: Float = 0f
        ) {
            if (pts.size < 2) return
            for (i in 0 until n) {
                val base = (i.toFloat() / n + t * speed + phaseOffset) % 1f
                val u = if (bidirectional) {
                    if (snap.airflowNorm >= 0f) base else (1f - base)
                } else base
                val p = samplePolyline(pts, u)
                val cr = if (endColor != null) r + (endColor.first - r) * u else r
                val cg = if (endColor != null) g + (endColor.second - g) * u else g
                val cb = if (endColor != null) b + (endColor.third - b) * u else b
                emit(p.x, p.y, p.z, cr, cg, cb, a, sz)
            }
        }

        when (process) {
            PhysiologyProcessId.CARDIOVASCULAR -> {
                val spd = 0.24f + 0.16f * (snap.coLpm / 5.2f).coerceIn(0.6f, 2.2f)
                val pulseSz = 13f + 7f * snap.elastance
                // Oxygenated arterial blood (bright crimson)
                emitPath(listOf(heartLv, aortaArch, headCenter), 10, spd, 1.0f, 0.18f, 0.26f, 0.96f, pulseSz)
                emitPath(listOf(heartLv, aortaArch, shoulL, elbowL, handL), 12, spd * 0.9f, 1.0f, 0.16f, 0.24f, 0.94f, 12f)
                emitPath(listOf(heartLv, aortaArch, shoulR, elbowR, handR), 12, spd * 0.9f, 1.0f, 0.16f, 0.24f, 0.94f, 12f)
                emitPath(listOf(heartLv, aortaArch, aortaAbd, hipL, kneeL, footL), 18, spd * 0.85f, 1.0f, 0.14f, 0.22f, 0.96f, pulseSz)
                emitPath(listOf(heartLv, aortaArch, aortaAbd, hipR, kneeR, footR), 18, spd * 0.85f, 1.0f, 0.14f, 0.22f, 0.96f, pulseSz)
                // Deoxygenated venous return (cobalt blue)
                emitPath(listOf(footL, kneeL, hipL, Vec3(0.03f, 0.24f, 0.0f), heartRa), 14, spd * 0.72f, 0.22f, 0.50f, 1.0f, 0.90f, 11f, phaseOffset = 0.3f)
                emitPath(listOf(footR, kneeR, hipR, Vec3(-0.03f, 0.24f, 0.0f), heartRa), 14, spd * 0.72f, 0.22f, 0.50f, 1.0f, 0.90f, 11f, phaseOffset = 0.6f)
                // Pulmonary oxygenation transition (blue -> red)
                emitPath(listOf(heartRa, lungL, heartLv), 10, spd * 0.95f, 0.28f, 0.55f, 1.0f, 0.95f, 12f, endColor = Triple(1.0f, 0.20f, 0.30f))
                emitPath(listOf(heartRa, lungR, heartLv), 10, spd * 0.95f, 0.28f, 0.55f, 1.0f, 0.95f, 12f, endColor = Triple(1.0f, 0.20f, 0.30f))
            }

            PhysiologyProcessId.RESPIRATORY -> {
                val spd = 0.28f + 0.35f * kotlin.math.abs(snap.airflowNorm)
                val inhaling = snap.airflowNorm >= 0f
                val r = if (inhaling) 0.22f else 0.98f
                val g = if (inhaling) 0.86f else 0.58f
                val b = if (inhaling) 1.0f else 0.72f
                emitPath(listOf(Vec3(0f, 0.94f, 0.09f), tracheaTop, tracheaBot, lungL), 16, spd, r, g, b, 0.95f, 14f, bidirectional = true)
                emitPath(listOf(Vec3(0f, 0.94f, 0.09f), tracheaTop, tracheaBot, lungR), 16, spd, r, g, b, 0.95f, 14f, bidirectional = true)
                // Alveolar gas-exchange cloud shimmering inside both lungs
                for (side in listOf(lungL, lungR)) {
                    for (i in 0 until 26) {
                        val ang = i * 2.39996f + t * 0.6f
                        val rad = 0.03f + 0.08f * ((i % 7) / 6f) * (0.78f + 0.28f * snap.lungVolNorm)
                        val oy = (i % 5 - 2) * 0.038f * (0.85f + 0.25f * snap.lungVolNorm)
                        val ox = cos(ang) * rad
                        val oz = sin(ang) * rad * 0.8f
                        val oxCol = (0.5f + 0.5f * sin(t * 2f + i))
                        emit(side.x + ox, side.y + oy, side.z + oz,
                            0.25f + 0.70f * oxCol, 0.85f - 0.32f * oxCol, 1.0f - 0.28f * oxCol,
                            0.85f, 11f + 4f * snap.lungVolNorm)
                    }
                }
            }

            PhysiologyProcessId.NERVOUS -> {
                val spd = 0.45f + 0.55f * (snap.firingHz / 100f)
                val spkBoost = if (snap.fhnV > 0.4f) 1.0f else 0.72f
                emitPath(listOf(headCenter, brainstem, spineMid, shoulL, elbowL, handL), 14, spd, 0.20f, 0.95f, 1.0f, 0.98f, 14f * spkBoost)
                emitPath(listOf(headCenter, brainstem, spineMid, shoulR, elbowR, handR), 14, spd, 0.20f, 0.95f, 1.0f, 0.98f, 14f * spkBoost)
                emitPath(listOf(headCenter, brainstem, spineMid, spineLow, hipL, kneeL, footL), 16, spd * 0.9f, 1.0f, 0.88f, 0.24f, 0.98f, 14f * spkBoost)
                emitPath(listOf(headCenter, brainstem, spineMid, spineLow, hipR, kneeR, footR), 16, spd * 0.9f, 1.0f, 0.88f, 0.24f, 0.98f, 14f * spkBoost)
                // Cortical synapse burst cloud
                for (i in 0 until 28) {
                    val a = i * 2.39996f + t * 1.4f
                    val flash = (0.5f + 0.5f * sin(t * 7f + i * 1.7f)).let { it * it }
                    emit(
                        headCenter.x + cos(a) * 0.08f,
                        headCenter.y + sin(a * 1.3f) * 0.055f,
                        headCenter.z + sin(a) * 0.08f,
                        0.3f + 0.7f * flash, 0.85f + 0.15f * flash, 1.0f,
                        0.55f + 0.45f * flash, 10f + 8f * flash
                    )
                }
            }

            PhysiologyProcessId.DIGESTIVE -> {
                val giPath = listOf(
                    Vec3(0f, 0.89f, 0.06f), Vec3(0f, 0.62f, 0.03f), stomach,
                    Vec3(0.02f, 0.26f, 0.08f), Vec3(0.09f, 0.21f, 0.08f), Vec3(-0.08f, 0.18f, 0.08f),
                    Vec3(0.08f, 0.13f, 0.08f), Vec3(-0.09f, 0.11f, 0.07f),
                    Vec3(-0.11f, 0.23f, 0.07f), Vec3(0.11f, 0.24f, 0.07f), Vec3(0.11f, 0.09f, 0.06f), bladder
                )
                // Peristaltic chyme bolus (amber -> olive)
                emitPath(giPath, 34, 0.16f, 1.0f, 0.72f, 0.18f, 0.96f, 16f, endColor = Triple(0.58f, 0.42f, 0.16f))
                // Bile & pancreatic digestive droplets
                emitPath(listOf(liver, Vec3(0.02f, 0.26f, 0.08f)), 10, 0.28f, 0.20f, 0.94f, 0.62f, 0.92f, 12f)
                // Nutrient absorption rising into hepatic portal vein
                emitPath(listOf(Vec3(0.02f, 0.18f, 0.08f), Vec3(-0.04f, 0.28f, 0.06f), liver), 16, 0.24f, 0.98f, 0.92f, 0.28f, 0.95f, 12f)
            }

            PhysiologyProcessId.RENAL -> {
                // Renal arterial inflow (crimson)
                emitPath(listOf(aortaArch, aortaAbd, kidL), 12, 0.34f, 1.0f, 0.18f, 0.24f, 0.94f, 13f)
                emitPath(listOf(aortaArch, aortaAbd, kidR), 12, 0.34f, 1.0f, 0.18f, 0.24f, 0.94f, 13f)
                // Filtrate droplets descending ureters -> filling bladder (amber-gold)
                val uSpd = 0.22f + 0.25f * (snap.gfrMlMin / 125f)
                emitPath(listOf(kidL, Vec3(0.06f, 0.16f, 0.01f), bladder), 12, uSpd, 1.0f, 0.84f, 0.18f, 0.96f, 13f + 4f * snap.ureterPulse)
                emitPath(listOf(kidR, Vec3(-0.06f, 0.16f, 0.01f), bladder), 12, uSpd, 1.0f, 0.84f, 0.18f, 0.96f, 13f + 4f * snap.ureterPulse)
                // Glomerular filtration sparkles inside both kidneys
                for (k in listOf(kidL, kidR)) {
                    for (i in 0 until 16) {
                        val a = i * 2.39996f + t * 2.0f
                        emit(k.x + cos(a) * 0.03f, k.y + sin(a) * 0.045f, k.z + 0.02f,
                            0.25f, 0.85f, 1.0f, 0.88f, 11f)
                    }
                }
            }

            PhysiologyProcessId.MUSCULOSKELETAL -> {
                val spd = 0.42f + 0.40f * snap.muscleAct
                // Motor command sparks CNS -> contracting muscles
                emitPath(listOf(headCenter, brainstem, spineMid, shoulL, Vec3(0.28f, 0.50f, 0.04f)), 10, spd, 1.0f, 0.92f, 0.35f, 0.96f, 13f)
                emitPath(listOf(headCenter, brainstem, spineMid, shoulR, Vec3(-0.28f, 0.50f, 0.04f)), 10, spd, 1.0f, 0.92f, 0.35f, 0.96f, 13f)
                emitPath(listOf(spineMid, spineLow, hipL, Vec3(0.12f, -0.14f, 0.05f)), 12, spd, 1.0f, 0.55f, 0.25f, 0.95f, 13f)
                emitPath(listOf(spineMid, spineLow, hipR, Vec3(-0.12f, -0.14f, 0.05f)), 12, spd, 1.0f, 0.55f, 0.25f, 0.95f, 13f)
                // Joint torque beacon glows on elbows & knees synced to contraction force
                val joints = listOf(elbowL, elbowR, kneeL, kneeR)
                for (j in joints) {
                    val pulse = 18f + 16f * snap.muscleAct
                    emit(j.x, j.y, j.z + 0.03f, 1.0f, 0.42f + 0.38f * snap.muscleAct, 0.18f, 0.92f, pulse)
                }
            }
        }

        if (count == 0) return

        posBuf.position(0); posBuf.put(posData, 0, count * 3); posBuf.position(0)
        colorBuf.position(0); colorBuf.put(colorData, 0, count * 4); colorBuf.position(0)
        sizeBuf.position(0); sizeBuf.put(sizeData, 0, count); sizeBuf.position(0)

        GLES20.glUseProgram(program)
        GLES20.glUniformMatrix4fv(uVpMatrix, 1, false, vpMatrix, 0)

        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE) // Additive volumetric glow
        GLES20.glDepthMask(false)

        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 0, posBuf)
        GLES20.glEnableVertexAttribArray(aColor)
        GLES20.glVertexAttribPointer(aColor, 4, GLES20.GL_FLOAT, false, 0, colorBuf)
        GLES20.glEnableVertexAttribArray(aSize)
        GLES20.glVertexAttribPointer(aSize, 1, GLES20.GL_FLOAT, false, 0, sizeBuf)

        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, count)

        GLES20.glDisableVertexAttribArray(aPos)
        GLES20.glDisableVertexAttribArray(aColor)
        GLES20.glDisableVertexAttribArray(aSize)
        GLES20.glDepthMask(true)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glDisable(GLES20.GL_BLEND)
    }

    private fun samplePolyline(pts: List<Vec3>, uRaw: Float): Vec3 {
        val u = uRaw.coerceIn(0f, 1f)
        val total = (pts.size - 1).toFloat()
        val f = u * total
        val idx = f.toInt().coerceIn(0, pts.size - 2)
        val frac = f - idx
        val a = pts[idx]
        val b = pts[idx + 1]
        return Vec3(
            a.x + (b.x - a.x) * frac,
            a.y + (b.y - a.y) * frac,
            a.z + (b.z - a.z) * frac
        )
    }

    private fun compile(type: Int, src: String): Int {
        val s = GLES20.glCreateShader(type)
        GLES20.glShaderSource(s, src)
        GLES20.glCompileShader(s)
        return s
    }

    companion object {
        private const val PARTICLE_VS = """
            uniform mat4 uVpMatrix;
            attribute vec3 aPos;
            attribute vec4 aColor;
            attribute float aSize;
            varying vec4 vColor;
            void main() {
                vColor = aColor;
                gl_Position = uVpMatrix * vec4(aPos, 1.0);
                gl_PointSize = aSize;
            }
        """

        private const val PARTICLE_FS = """
            precision mediump float;
            varying vec4 vColor;
            void main() {
                vec2 c = gl_PointCoord - vec2(0.5);
                float d = length(c) * 2.0;
                if (d > 1.0) discard;
                float glow = pow(1.0 - d, 1.9);
                gl_FragColor = vec4(vColor.rgb * (0.8 + 0.6 * glow), vColor.a * glow);
            }
        """
    }
}
