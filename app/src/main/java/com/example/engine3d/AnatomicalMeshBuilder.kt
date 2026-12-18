package com.example.engine3d

import com.example.model.Vec3
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Generates multi-part, anatomically shaped 3D parametric meshes as high-detail fallback
 * representations whenever external GLB/GLTF files are not supplied.
 * Coordinate frame: Human height centered roughly from y = -1.35 (feet) to y = +1.55 (crown),
 * +Y = Superior, +Z = Anterior (Front), +X = Anatomical Left (Viewer's Right in front view).
 */
object AnatomicalMeshBuilder {

    fun buildOrganMesh(organId: String): MeshData = when (organId) {
        "cerebrum" -> buildCerebrum()
        "cerebellum" -> buildCerebellum()
        "brainstem" -> buildBrainstem()
        "right_atrium" -> buildRightAtrium()
        "left_atrium" -> buildLeftAtrium()
        "right_ventricle" -> buildRightVentricle()
        "left_ventricle" -> buildLeftVentricle()
        "aorta" -> buildAorta()
        "trachea" -> buildTrachea()
        "bronchi" -> buildBronchi()
        "right_lung" -> buildRightLung()
        "left_lung" -> buildLeftLung()
        "thyroid_gland" -> buildThyroid()
        "liver" -> buildLiver()
        "gallbladder" -> buildGallbladder()
        "stomach" -> buildStomach()
        "pancreas" -> buildPancreas()
        "small_intestine" -> buildSmallIntestine()
        "large_intestine" -> buildLargeIntestine()
        "spleen" -> buildSpleen()
        "right_kidney" -> buildKidney(isRight = true)
        "left_kidney" -> buildKidney(isRight = false)
        "urinary_bladder" -> buildBladder()
        "skull" -> buildSkull()
        "ribcage" -> buildRibcage()
        "spine" -> buildSpine()
        "pelvis" -> buildPelvis()
        "musculature_torso" -> buildMusculatureTorso()
        "musculature_limbs" -> buildMusculatureLimbs()
        else -> MeshBuilder().apply { addEllipsoid(0f, 0.5f, 0f, 0.1f, 0.1f, 0.1f) }.build()
    }

    fun buildBodyShell(): MeshData {
        val b = MeshBuilder()
        // Cranial head silhouette
        b.addEllipsoid(0f, 1.38f, 0.01f, 0.175f, 0.21f, 0.195f, rings = 18, sectors = 22)
        // Neck column
        b.addTubePath(
            points = listOf(Vec3(0f, 1.20f, 0f), Vec3(0f, 1.04f, 0f), Vec3(0f, 0.94f, 0.01f)),
            radii = listOf(0.095f, 0.098f, 0.125f),
            radialSegs = 14
        )
        // Sculpted Torso (shoulders -> chest -> waist -> hips)
        b.addTubePath(
            points = listOf(
                Vec3(0f, 0.94f, 0f),
                Vec3(0f, 0.78f, 0.02f),
                Vec3(0f, 0.56f, 0.03f),
                Vec3(0f, 0.30f, 0.02f),
                Vec3(0f, 0.05f, 0.01f),
                Vec3(0f, -0.22f, 0.01f),
                Vec3(0f, -0.44f, 0f)
            ),
            radii = listOf(0.24f, 0.33f, 0.31f, 0.26f, 0.245f, 0.28f, 0.25f),
            radialSegs = 20,
            ovalScaleX = 1.18f,
            ovalScaleZ = 0.68f
        )
        // Left & Right Arms (hanging anatomically)
        for (side in listOf(-1f, 1f)) {
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.34f, 0.85f, -0.01f),
                    Vec3(side * 0.42f, 0.62f, -0.02f),
                    Vec3(side * 0.46f, 0.35f, 0.00f),
                    Vec3(side * 0.49f, 0.05f, 0.03f),
                    Vec3(side * 0.52f, -0.22f, 0.05f),
                    Vec3(side * 0.53f, -0.36f, 0.06f)
                ),
                radii = listOf(0.11f, 0.09f, 0.075f, 0.065f, 0.052f, 0.042f),
                radialSegs = 12
            )
            // Legs
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.16f, -0.40f, 0f),
                    Vec3(side * 0.17f, -0.68f, 0.01f),
                    Vec3(side * 0.17f, -0.95f, 0.01f),
                    Vec3(side * 0.17f, -1.24f, 0f),
                    Vec3(side * 0.17f, -1.48f, 0.01f)
                ),
                radii = listOf(0.145f, 0.125f, 0.095f, 0.082f, 0.065f),
                radialSegs = 14
            )
        }
        return b.build()
    }

    private fun buildCerebrum(): MeshData {
        val b = MeshBuilder()
        // Right & Left Cerebral Hemispheres with gyri sinusoidal undulation
        for (side in listOf(-1f, 1f)) {
            val cx = side * 0.064f
            b.addEllipsoid(cx, 1.44f, 0.01f, 0.068f, 0.092f, 0.125f, rings = 22, sectors = 26) { nx, ny, nz ->
                val gyri = 1f + 0.035f * sin(nx * 14f) * cos(ny * 16f) * sin(nz * 14f)
                // Flatten medial wall near longitudinal fissure
                val medialFlatten = if (side * nx < 0f) 0.72f else 1f
                Vec3(
                    cx + nx * 0.068f * medialFlatten * gyri,
                    1.44f + ny * 0.092f * gyri,
                    0.01f + nz * 0.125f * gyri
                )
            }
            // Temporal lobe lateral-inferior bulge
            b.addEllipsoid(side * 0.092f, 1.38f, 0.01f, 0.036f, 0.038f, 0.072f, rings = 12, sectors = 16)
        }
        return b.build()
    }

    private fun buildCerebellum(): MeshData {
        val b = MeshBuilder()
        for (side in listOf(-1f, 1f)) {
            val cx = side * 0.048f
            b.addEllipsoid(cx, 1.32f, -0.095f, 0.048f, 0.036f, 0.045f, rings = 14, sectors = 18) { nx, ny, nz ->
                val folia = 1f + 0.03f * sin(ny * 28f)
                Vec3(cx + nx * 0.048f * folia, 1.32f + ny * 0.036f, -0.095f + nz * 0.045f * folia)
            }
        }
        // Central vermis
        b.addEllipsoid(0f, 1.32f, -0.095f, 0.022f, 0.034f, 0.038f, rings = 12, sectors = 14)
        return b.build()
    }

    private fun buildBrainstem(): MeshData {
        val b = MeshBuilder()
        // Midbrain -> Pons -> Medulla -> Upper Cervical Cord
        b.addTubePath(
            points = listOf(
                Vec3(0f, 1.37f, -0.01f),
                Vec3(0f, 1.33f, -0.02f),
                Vec3(0f, 1.29f, -0.03f),
                Vec3(0f, 1.24f, -0.045f),
                Vec3(0f, 1.15f, -0.055f)
            ),
            radii = listOf(0.026f, 0.034f, 0.024f, 0.019f, 0.015f),
            radialSegs = 12
        )
        return b.build()
    }

    private fun buildRightAtrium(): MeshData {
        val b = MeshBuilder()
        b.addEllipsoid(-0.072f, 0.625f, 0.075f, 0.044f, 0.052f, 0.046f, rings = 16, sectors = 18)
        // Superior & Inferior Vena Cava stumps
        b.addTubePath(
            points = listOf(Vec3(-0.072f, 0.75f, 0.055f), Vec3(-0.072f, 0.66f, 0.068f)),
            radii = listOf(0.018f, 0.020f),
            radialSegs = 10
        )
        return b.build()
    }

    private fun buildLeftAtrium(): MeshData {
        val b = MeshBuilder()
        b.addEllipsoid(0.052f, 0.625f, 0.032f, 0.045f, 0.046f, 0.044f, rings = 16, sectors = 18)
        return b.build()
    }

    private fun buildRightVentricle(): MeshData {
        val b = MeshBuilder()
        b.addEllipsoid(-0.034f, 0.515f, 0.098f, 0.054f, 0.078f, 0.052f, rings = 18, sectors = 20) { nx, ny, nz ->
            val taper = 1f - (1f - ny) * 0.22f
            Vec3(-0.034f + nx * 0.054f * taper + ny * 0.012f, 0.515f + ny * 0.078f, 0.098f + nz * 0.052f * taper)
        }
        return b.build()
    }

    private fun buildLeftVentricle(): MeshData {
        val b = MeshBuilder()
        // Conical tilted apex pointing inferior-left (+X, -Y, +Z)
        b.addEllipsoid(0.052f, 0.495f, 0.082f, 0.058f, 0.092f, 0.058f, rings = 20, sectors = 22) { nx, ny, nz ->
            val apexTaper = (0.55f + 0.45f * (ny + 1f) * 0.5f)
            val tiltX = -ny * 0.028f
            Vec3(
                0.052f + nx * 0.058f * apexTaper + tiltX,
                0.495f + ny * 0.092f,
                0.082f + nz * 0.058f * apexTaper
            )
        }
        return b.build()
    }

    private fun buildAorta(): MeshData {
        val b = MeshBuilder()
        // Ascending aorta -> Arch -> Descending Thoracic & Abdominal Aorta
        b.addTubePath(
            points = listOf(
                Vec3(0.015f, 0.59f, 0.08f),
                Vec3(-0.01f, 0.69f, 0.075f),
                Vec3(0.00f, 0.745f, 0.045f),
                Vec3(0.025f, 0.735f, -0.01f),
                Vec3(0.030f, 0.66f, -0.045f),
                Vec3(0.020f, 0.48f, -0.055f),
                Vec3(0.010f, 0.25f, -0.055f),
                Vec3(0.005f, 0.02f, -0.05f),
                Vec3(0.00f, -0.18f, -0.045f)
            ),
            radii = listOf(0.023f, 0.024f, 0.023f, 0.021f, 0.019f, 0.017f, 0.016f, 0.015f, 0.014f),
            radialSegs = 12
        )
        // Three aortic arch supra-aortic trunks
        b.addTubePath(
            points = listOf(Vec3(-0.01f, 0.745f, 0.048f), Vec3(-0.035f, 0.85f, 0.045f)),
            radii = listOf(0.011f, 0.009f),
            radialSegs = 8
        )
        b.addTubePath(
            points = listOf(Vec3(0.008f, 0.752f, 0.030f), Vec3(0.012f, 0.87f, 0.032f)),
            radii = listOf(0.009f, 0.008f),
            radialSegs = 8
        )
        b.addTubePath(
            points = listOf(Vec3(0.022f, 0.742f, 0.005f), Vec3(0.052f, 0.85f, 0.008f)),
            radii = listOf(0.009f, 0.008f),
            radialSegs = 8
        )
        return b.build()
    }

    private fun buildTrachea(): MeshData {
        val b = MeshBuilder()
        // Smooth inner airway cylinder + cartilaginous C-rings
        b.addTubePath(
            points = listOf(
                Vec3(0f, 1.01f, 0.038f),
                Vec3(0f, 0.88f, 0.035f),
                Vec3(0f, 0.74f, 0.028f)
            ),
            radii = listOf(0.022f, 0.021f, 0.021f),
            radialSegs = 14,
            rippleFreq = 12f,
            rippleAmp = 0.08f
        )
        // Larynx / Thyroid Cartilage top flare
        b.addEllipsoid(0f, 1.01f, 0.045f, 0.030f, 0.028f, 0.028f, rings = 10, sectors = 14)
        return b.build()
    }

    private fun buildBronchi(): MeshData {
        val b = MeshBuilder()
        // Right Main Bronchus + lobar branches
        b.addTubePath(
            points = listOf(
                Vec3(0f, 0.745f, 0.028f),
                Vec3(-0.085f, 0.67f, 0.020f),
                Vec3(-0.155f, 0.61f, 0.015f)
            ),
            radii = listOf(0.019f, 0.015f, 0.010f),
            radialSegs = 10
        )
        b.addTubePath(
            points = listOf(Vec3(-0.095f, 0.665f, 0.020f), Vec3(-0.175f, 0.70f, 0.018f)),
            radii = listOf(0.011f, 0.007f),
            radialSegs = 8
        )
        b.addTubePath(
            points = listOf(Vec3(-0.125f, 0.635f, 0.018f), Vec3(-0.195f, 0.52f, 0.012f)),
            radii = listOf(0.011f, 0.007f),
            radialSegs = 8
        )
        // Left Main Bronchus + lobar branches
        b.addTubePath(
            points = listOf(
                Vec3(0f, 0.745f, 0.028f),
                Vec3(0.095f, 0.685f, 0.020f),
                Vec3(0.175f, 0.625f, 0.014f)
            ),
            radii = listOf(0.018f, 0.014f, 0.010f),
            radialSegs = 10
        )
        b.addTubePath(
            points = listOf(Vec3(0.115f, 0.67f, 0.018f), Vec3(0.195f, 0.70f, 0.015f)),
            radii = listOf(0.011f, 0.007f),
            radialSegs = 8
        )
        b.addTubePath(
            points = listOf(Vec3(0.135f, 0.65f, 0.016f), Vec3(0.205f, 0.51f, 0.010f)),
            radii = listOf(0.011f, 0.007f),
            radialSegs = 8
        )
        return b.build()
    }

    private fun buildRightLung(): MeshData {
        val b = MeshBuilder()
        // Sculpted 3-lobe right lung (wider, slightly shorter)
        b.addEllipsoid(-0.178f, 0.625f, 0.015f, 0.112f, 0.215f, 0.125f, rings = 22, sectors = 24) { nx, ny, nz ->
            // Narrow apex at top, flared concave diaphragmatic base, flat mediastinal medial wall
            val apexTapering = (0.55f + 0.45f * (1f - ny) * 0.5f).coerceIn(0.42f, 1.15f)
            val medialFlatten = if (nx > 0f) 0.58f else 1.0f
            // Subtle oblique & horizontal fissure indentations
            val fissure = 1f - 0.05f * kotlin.math.exp(-((ny - 0.15f) * 14f) * ((ny - 0.15f) * 14f))
            Vec3(
                -0.178f + nx * 0.112f * apexTapering * medialFlatten * fissure,
                0.625f + ny * 0.215f,
                0.015f + nz * 0.125f * apexTapering * fissure
            )
        }
        return b.build()
    }

    private fun buildLeftLung(): MeshData {
        val b = MeshBuilder()
        // Sculpted 2-lobe left lung with medial cardiac notch indentation
        b.addEllipsoid(0.184f, 0.620f, 0.012f, 0.105f, 0.220f, 0.122f, rings = 22, sectors = 24) { nx, ny, nz ->
            val apexTapering = (0.52f + 0.48f * (1f - ny) * 0.5f).coerceIn(0.40f, 1.12f)
            val medialFlatten = if (nx < 0f) 0.58f else 1.0f
            // Cardiac notch carve-out on inferior-anterior-medial surface
            val notch = if (nx < -0.1f && ny < 0.1f && nz > -0.2f) 0.68f else 1f
            Vec3(
                0.184f + nx * 0.105f * apexTapering * medialFlatten * notch,
                0.620f + ny * 0.220f,
                0.012f + nz * 0.122f * apexTapering
            )
        }
        return b.build()
    }

    private fun buildThyroid(): MeshData {
        val b = MeshBuilder()
        // Right & Left lateral lobes + connecting isthmus
        b.addEllipsoid(-0.036f, 0.945f, 0.056f, 0.022f, 0.040f, 0.020f, rings = 12, sectors = 14)
        b.addEllipsoid(0.036f, 0.945f, 0.056f, 0.022f, 0.040f, 0.020f, rings = 12, sectors = 14)
        b.addEllipsoid(0f, 0.935f, 0.060f, 0.030f, 0.016f, 0.012f, rings = 10, sectors = 12)
        return b.build()
    }

    private fun buildLiver(): MeshData {
        val b = MeshBuilder()
        // Large right hepatic wedge lobe + tapering left lobe crossing midline
        b.addEllipsoid(-0.125f, 0.285f, 0.055f, 0.135f, 0.095f, 0.098f, rings = 20, sectors = 22) { nx, ny, nz ->
            // Taper leftward toward +X and flatten inferior visceral surface
            val leftTaper = if (nx > 0f) (1f - nx * 0.35f) else 1f
            val flatBottom = if (ny < 0f && nx < 0f) 0.72f else 1f
            Vec3(
                -0.125f + nx * 0.145f,
                0.285f + ny * 0.095f * leftTaper * flatBottom,
                0.055f + nz * 0.098f * leftTaper
            )
        }
        // Left hepatic lobe extension
        b.addEllipsoid(0.035f, 0.305f, 0.065f, 0.075f, 0.048f, 0.058f, rings = 14, sectors = 16)
        return b.build()
    }

    private fun buildGallbladder(): MeshData {
        val b = MeshBuilder()
        b.addTubePath(
            points = listOf(
                Vec3(-0.145f, 0.175f, 0.112f),
                Vec3(-0.120f, 0.195f, 0.095f),
                Vec3(-0.088f, 0.215f, 0.072f)
            ),
            radii = listOf(0.024f, 0.020f, 0.008f),
            radialSegs = 12
        )
        return b.build()
    }

    private fun buildStomach(): MeshData {
        val b = MeshBuilder()
        // J-shaped curved gastric pouch (Fundus -> Body -> Pyloric Antrum -> Duodenal cap)
        b.addTubePath(
            points = listOf(
                Vec3(0.055f, 0.355f, 0.035f),
                Vec3(0.145f, 0.315f, 0.055f),
                Vec3(0.168f, 0.235f, 0.075f),
                Vec3(0.125f, 0.170f, 0.082f),
                Vec3(0.055f, 0.165f, 0.072f),
                Vec3(-0.015f, 0.195f, 0.055f)
            ),
            radii = listOf(0.028f, 0.062f, 0.068f, 0.054f, 0.034f, 0.020f),
            radialSegs = 16
        )
        return b.build()
    }

    private fun buildPancreas(): MeshData {
        val b = MeshBuilder()
        // Head in duodenal C-loop -> Body -> Tail reaching splenic hilum
        b.addTubePath(
            points = listOf(
                Vec3(-0.035f, 0.115f, 0.012f),
                Vec3(-0.010f, 0.140f, 0.018f),
                Vec3(0.075f, 0.160f, 0.008f),
                Vec3(0.165f, 0.185f, -0.015f),
                Vec3(0.220f, 0.205f, -0.028f)
            ),
            radii = listOf(0.034f, 0.030f, 0.024f, 0.019f, 0.012f),
            radialSegs = 12,
            ovalScaleX = 1f,
            ovalScaleZ = 0.72f
        )
        return b.build()
    }

    private fun buildSmallIntestine(): MeshData {
        val b = MeshBuilder()
        // Continuous meandering abdominal loops
        val pts = ArrayList<Vec3>()
        val radii = ArrayList<Float>()
        val steps = 72
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val loops = t * 5.2f * PI.toFloat()
            val x = 0.115f * sin(loops) * (0.95f - 0.18f * abs(t - 0.5f))
            val y = 0.06f - t * 0.26f + 0.022f * cos(loops * 2f)
            val z = 0.068f + 0.028f * cos(loops)
            pts.add(Vec3(x, y, z))
            radii.add(0.022f)
        }
        b.addTubePath(pts, radii, radialSegs = 10)
        return b.build()
    }

    private fun buildLargeIntestine(): MeshData {
        val b = MeshBuilder()
        // Cecum -> Ascending -> Transverse -> Descending -> Sigmoid -> Rectum with haustra ripples
        val pts = listOf(
            Vec3(-0.175f, -0.20f, 0.055f),
            Vec3(-0.185f, -0.08f, 0.058f),
            Vec3(-0.185f, 0.06f, 0.058f),
            Vec3(-0.165f, 0.14f, 0.072f),
            Vec3(-0.07f, 0.12f, 0.095f),
            Vec3(0.04f, 0.11f, 0.095f),
            Vec3(0.155f, 0.14f, 0.075f),
            Vec3(0.185f, 0.06f, 0.055f),
            Vec3(0.185f, -0.09f, 0.050f),
            Vec3(0.165f, -0.21f, 0.042f),
            Vec3(0.085f, -0.27f, 0.015f),
            Vec3(0.010f, -0.32f, -0.035f),
            Vec3(0.0f, -0.41f, -0.055f)
        )
        val radii = listOf(
            0.038f, 0.034f, 0.032f, 0.032f, 0.030f, 0.030f, 0.031f,
            0.030f, 0.030f, 0.032f, 0.030f, 0.028f, 0.025f
        )
        b.addTubePath(pts, radii, radialSegs = 12, rippleFreq = 16f, rippleAmp = 0.15f)
        // Vermiform Appendix
        b.addTubePath(
            points = listOf(
                Vec3(-0.175f, -0.22f, 0.048f),
                Vec3(-0.145f, -0.26f, 0.035f),
                Vec3(-0.120f, -0.28f, 0.025f)
            ),
            radii = listOf(0.008f, 0.007f, 0.006f),
            radialSegs = 8
        )
        return b.build()
    }

    private fun buildSpleen(): MeshData {
        val b = MeshBuilder()
        b.addEllipsoid(0.245f, 0.255f, -0.035f, 0.042f, 0.068f, 0.055f, rings = 14, sectors = 16) { nx, ny, nz ->
            Vec3(0.245f + nx * 0.042f - nz * 0.012f, 0.255f + ny * 0.068f, -0.035f + nz * 0.055f)
        }
        return b.build()
    }

    private fun buildKidney(isRight: Boolean): MeshData {
        val b = MeshBuilder()
        val xCenter = if (isRight) -0.135f else 0.135f
        val yCenter = if (isRight) 0.085f else 0.115f // Right kidney sits lower beneath liver
        val sideSign = if (isRight) -1f else 1f
        b.addEllipsoid(xCenter, yCenter, -0.078f, 0.042f, 0.068f, 0.034f, rings = 16, sectors = 18) { nx, ny, nz ->
            // Bean-shaped medial renal hilum indentation
            val hilumIndent = if (sideSign * nx < 0f && abs(ny) < 0.55f) 0.65f else 1f
            Vec3(
                xCenter + nx * 0.042f * hilumIndent,
                yCenter + ny * 0.068f,
                -0.078f + nz * 0.034f
            )
        }
        // Ureter descending toward pelvic bladder
        b.addTubePath(
            points = listOf(
                Vec3(xCenter - sideSign * 0.025f, yCenter - 0.01f, -0.068f),
                Vec3(xCenter * 0.72f, -0.12f, -0.035f),
                Vec3(xCenter * 0.26f, -0.32f, 0.045f)
            ),
            radii = listOf(0.008f, 0.006f, 0.006f),
            radialSegs = 8
        )
        return b.build()
    }

    private fun buildBladder(): MeshData {
        val b = MeshBuilder()
        b.addEllipsoid(0f, -0.345f, 0.068f, 0.056f, 0.050f, 0.052f, rings = 16, sectors = 18) { nx, ny, nz ->
            val dome = if (ny > 0f) 1.05f else 0.85f
            Vec3(nx * 0.056f * dome, -0.345f + ny * 0.050f, 0.068f + nz * 0.052f * dome)
        }
        return b.build()
    }

    private fun buildSkull(): MeshData {
        val b = MeshBuilder()
        // Cranial vault
        b.addEllipsoid(0f, 1.43f, 0.00f, 0.142f, 0.145f, 0.165f, rings = 16, sectors = 20)
        // Facial maxilla & mandible jaw
        b.addEllipsoid(0f, 1.29f, 0.075f, 0.095f, 0.095f, 0.078f, rings = 14, sectors = 16)
        return b.build()
    }

    private fun buildRibcage(): MeshData {
        val b = MeshBuilder()
        // Sternum (Manubrium + Body)
        b.addTubePath(
            points = listOf(Vec3(0f, 0.84f, 0.145f), Vec3(0f, 0.68f, 0.165f), Vec3(0f, 0.50f, 0.158f)),
            radii = listOf(0.028f, 0.024f, 0.018f),
            radialSegs = 8,
            ovalScaleX = 1.3f,
            ovalScaleZ = 0.45f
        )
        // 10 visible bilateral rib arches wrapping spine to anterior costal margin
        for (r in 0..9) {
            val t = r / 9f
            val yBack = 0.88f - t * 0.46f
            val yFront = 0.84f - t * 0.48f
            val width = 0.15f + 0.135f * sin(t * 0.85f * PI.toFloat() + 0.25f)
            val depth = 0.115f + 0.045f * sin(t * PI.toFloat())
            for (side in listOf(-1f, 1f)) {
                val ribPts = ArrayList<Vec3>()
                val ribRadii = ArrayList<Float>()
                val segs = 10
                val endAngle = if (r >= 8) 0.72f * PI.toFloat() else 0.94f * PI.toFloat()
                for (s in 0..segs) {
                    val a = s.toFloat() / segs * endAngle
                    val rx = side * width * sin(a)
                    val rz = -0.11f + depth * (1f - cos(a))
                    val ry = yBack * (1f - s.toFloat() / segs) + yFront * (s.toFloat() / segs) - 0.025f * sin(a)
                    ribPts.add(Vec3(rx, ry, rz))
                    ribRadii.add(0.011f)
                }
                b.addTubePath(ribPts, ribRadii, radialSegs = 6)
            }
        }
        return b.build()
    }

    private fun buildSpine(): MeshData {
        val b = MeshBuilder()
        // S-curved Vertebral Column from C1 (y=1.18) down to Sacrum (y=-0.34)
        val pts = ArrayList<Vec3>()
        val radii = ArrayList<Float>()
        val count = 24
        for (i in 0 until count) {
            val t = i.toFloat() / (count - 1)
            val y = 1.16f - t * 1.48f
            // Physiological cervical lordosis, thoracic kyphosis, lumbar lordosis
            val z = -0.10f - 0.045f * sin(t * 2.1f * PI.toFloat())
            pts.add(Vec3(0f, y, z))
            radii.add(0.024f + t * 0.022f)
        }
        b.addTubePath(pts, radii, radialSegs = 10, rippleFreq = 22f, rippleAmp = 0.14f)
        return b.build()
    }

    private fun buildPelvis(): MeshData {
        val b = MeshBuilder()
        for (side in listOf(-1f, 1f)) {
            // Iliac wings
            b.addEllipsoid(side * 0.175f, -0.27f, -0.02f, 0.085f, 0.105f, 0.095f, rings = 12, sectors = 14) { nx, ny, nz ->
                Vec3(
                    side * 0.175f + nx * 0.085f - side * ny * 0.03f,
                    -0.27f + ny * 0.105f,
                    -0.02f + nz * 0.095f
                )
            }
        }
        // Anterior pelvic ring & pubic symphysis
        b.addTubePath(
            points = listOf(
                Vec3(-0.16f, -0.34f, 0.02f),
                Vec3(-0.08f, -0.40f, 0.10f),
                Vec3(0.0f, -0.41f, 0.12f),
                Vec3(0.08f, -0.40f, 0.10f),
                Vec3(0.16f, -0.34f, 0.02f)
            ),
            radii = listOf(0.030f, 0.025f, 0.026f, 0.025f, 0.030f),
            radialSegs = 10
        )
        return b.build()
    }

    private fun buildMusculatureTorso(): MeshData {
        val b = MeshBuilder()
        // Bilateral Pectoralis Major sheets
        for (side in listOf(-1f, 1f)) {
            b.addEllipsoid(side * 0.135f, 0.72f, 0.148f, 0.115f, 0.095f, 0.038f, rings = 12, sectors = 14)
        }
        // Bilateral Rectus Abdominis muscle bellies
        for (side in listOf(-1f, 1f)) {
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.055f, 0.50f, 0.145f),
                    Vec3(side * 0.055f, 0.30f, 0.155f),
                    Vec3(side * 0.050f, 0.08f, 0.145f),
                    Vec3(side * 0.042f, -0.18f, 0.125f)
                ),
                radii = listOf(0.042f, 0.045f, 0.044f, 0.036f),
                radialSegs = 10,
                ovalScaleX = 1.15f,
                ovalScaleZ = 0.45f,
                rippleFreq = 4f,
                rippleAmp = 0.12f
            )
        }
        return b.build()
    }

    private fun buildMusculatureLimbs(): MeshData {
        val b = MeshBuilder()
        for (side in listOf(-1f, 1f)) {
            // Deltoid & Biceps
            b.addEllipsoid(side * 0.355f, 0.80f, 0f, 0.085f, 0.095f, 0.082f, rings = 12, sectors = 14)
            b.addEllipsoid(side * 0.435f, 0.54f, 0.01f, 0.064f, 0.14f, 0.068f, rings = 12, sectors = 14)
            // Quadriceps & Gastrocnemius
            b.addEllipsoid(side * 0.165f, -0.66f, 0.025f, 0.102f, 0.22f, 0.098f, rings = 14, sectors = 16)
            b.addEllipsoid(side * 0.17f, -1.14f, -0.02f, 0.068f, 0.17f, 0.072f, rings = 12, sectors = 14)
        }
        return b.build()
    }
}
