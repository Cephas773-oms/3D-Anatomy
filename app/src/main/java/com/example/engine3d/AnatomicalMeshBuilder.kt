package com.example.engine3d

import com.example.model.Vec3
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Generates multi-part, anatomically sculpted 3D parametric meshes for all organs,
 * full appendicular/axial osteology, arterial & venous vascular trees, peripheral nerves,
 * lymphatic chains, and translucent body silhouette.
 * Coordinate frame: +Y = Superior, +Z = Anterior (Front), +X = Anatomical Left (Viewer's Right).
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
        "arterial_tree" -> buildArterialTree()
        "venous_tree" -> buildVenousTree()
        "peripheral_nerves" -> buildPeripheralNerves()
        "lymphatic_system" -> buildLymphaticSystem()
        "trachea" -> buildTrachea()
        "bronchi" -> buildBronchi()
        "right_lung" -> buildRightLung()
        "left_lung" -> buildLeftLung()
        "thyroid_gland" -> buildThyroid()
        "parotid_salivary_glands" -> buildSalivaryGlands()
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
        "clavicle_scapula" -> buildClavicleScapula()
        "ribcage" -> buildRibcage()
        "spine" -> buildSpine()
        "upper_limb_bones" -> buildUpperLimbBones()
        "pelvis" -> buildPelvis()
        "lower_limb_bones" -> buildLowerLimbBones()
        "musculature_torso" -> buildMusculatureTorso()
        "musculature_limbs" -> buildMusculatureLimbs()
        else -> MeshBuilder().apply { addEllipsoid(0f, 0.5f, 0f, 0.1f, 0.1f, 0.1f) }.build()
    }

    fun buildBodyShell(): MeshData {
        val b = MeshBuilder()
        b.addEllipsoid(0f, 1.38f, 0.01f, 0.175f, 0.21f, 0.195f, rings = 16, sectors = 20)
        b.addTubePath(
            points = listOf(Vec3(0f, 1.20f, 0f), Vec3(0f, 1.04f, 0f), Vec3(0f, 0.94f, 0.01f)),
            radii = listOf(0.095f, 0.098f, 0.125f),
            radialSegs = 12
        )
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
            radialSegs = 18,
            ovalScaleX = 1.18f,
            ovalScaleZ = 0.68f
        )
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
                radialSegs = 10
            )
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.16f, -0.40f, 0f),
                    Vec3(side * 0.17f, -0.68f, 0.01f),
                    Vec3(side * 0.17f, -0.95f, 0.01f),
                    Vec3(side * 0.17f, -1.24f, 0f),
                    Vec3(side * 0.17f, -1.48f, 0.01f)
                ),
                radii = listOf(0.145f, 0.125f, 0.095f, 0.082f, 0.065f),
                radialSegs = 12
            )
        }
        return b.build()
    }

    private fun buildCerebrum(): MeshData {
        val b = MeshBuilder()
        for (side in listOf(-1f, 1f)) {
            val cx = side * 0.064f
            b.addEllipsoid(cx, 1.44f, 0.01f, 0.068f, 0.092f, 0.125f, rings = 20, sectors = 24) { nx, ny, nz ->
                val gyri = 1f + 0.038f * sin(nx * 14f) * cos(ny * 16f) * sin(nz * 14f)
                val medialFlatten = if (side * nx < 0f) 0.72f else 1f
                Vec3(cx + nx * 0.068f * medialFlatten * gyri, 1.44f + ny * 0.092f * gyri, 0.01f + nz * 0.125f * gyri)
            }
            b.addEllipsoid(side * 0.092f, 1.38f, 0.01f, 0.036f, 0.038f, 0.072f, rings = 10, sectors = 14)
        }
        return b.build()
    }

    private fun buildCerebellum(): MeshData {
        val b = MeshBuilder()
        for (side in listOf(-1f, 1f)) {
            val cx = side * 0.048f
            b.addEllipsoid(cx, 1.32f, -0.095f, 0.048f, 0.036f, 0.045f, rings = 14, sectors = 16) { nx, ny, nz ->
                val folia = 1f + 0.03f * sin(ny * 28f)
                Vec3(cx + nx * 0.048f * folia, 1.32f + ny * 0.036f, -0.095f + nz * 0.045f * folia)
            }
        }
        b.addEllipsoid(0f, 1.32f, -0.095f, 0.022f, 0.034f, 0.038f, rings = 10, sectors = 12)
        return b.build()
    }

    private fun buildBrainstem(): MeshData {
        val b = MeshBuilder()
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
        b.addTubePath(
            points = listOf(Vec3(-0.072f, 0.74f, 0.055f), Vec3(-0.072f, 0.66f, 0.068f)),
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
        b.addEllipsoid(0.052f, 0.495f, 0.082f, 0.058f, 0.092f, 0.058f, rings = 18, sectors = 20) { nx, ny, nz ->
            val apexTaper = (0.55f + 0.45f * (ny + 1f) * 0.5f)
            val tiltX = -ny * 0.028f
            Vec3(0.052f + nx * 0.058f * apexTaper + tiltX, 0.495f + ny * 0.092f, 0.082f + nz * 0.058f * apexTaper)
        }
        return b.build()
    }

    private fun buildAorta(): MeshData {
        val b = MeshBuilder()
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
                Vec3(0.00f, -0.22f, -0.04f)
            ),
            radii = listOf(0.023f, 0.024f, 0.023f, 0.021f, 0.019f, 0.017f, 0.016f, 0.015f, 0.014f),
            radialSegs = 12
        )
        return b.build()
    }

    private fun buildArterialTree(): MeshData {
        val b = MeshBuilder()
        // Bilateral Common Carotid -> Internal/External Carotids into head/neck
        for (side in listOf(-1f, 1f)) {
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.022f, 0.75f, 0.025f),
                    Vec3(side * 0.048f, 0.88f, 0.028f),
                    Vec3(side * 0.055f, 1.05f, 0.025f),
                    Vec3(side * 0.062f, 1.18f, 0.032f),
                    Vec3(side * 0.075f, 1.31f, 0.025f)
                ),
                radii = listOf(0.010f, 0.009f, 0.008f, 0.007f, 0.005f),
                radialSegs = 8
            )
            // Facial / Temporal branches
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.060f, 1.16f, 0.032f),
                    Vec3(side * 0.095f, 1.24f, 0.075f),
                    Vec3(side * 0.115f, 1.36f, 0.040f)
                ),
                radii = listOf(0.006f, 0.0045f, 0.0035f),
                radialSegs = 6
            )
            // Subclavian -> Axillary -> Brachial -> Radial & Ulnar down the arms
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.025f, 0.76f, 0.025f),
                    Vec3(side * 0.14f, 0.86f, 0.02f),
                    Vec3(side * 0.27f, 0.83f, 0.01f),
                    Vec3(side * 0.35f, 0.73f, -0.005f),
                    Vec3(side * 0.39f, 0.56f, 0.005f),
                    Vec3(side * 0.43f, 0.38f, 0.02f)
                ),
                radii = listOf(0.010f, 0.0095f, 0.0085f, 0.0075f, 0.007f, 0.0065f),
                radialSegs = 8
            )
            // Radial (lateral) artery
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.43f, 0.38f, 0.02f),
                    Vec3(side * 0.485f, 0.20f, 0.045f),
                    Vec3(side * 0.525f, 0.02f, 0.065f),
                    Vec3(side * 0.54f, -0.14f, 0.075f)
                ),
                radii = listOf(0.0055f, 0.0048f, 0.0042f, 0.0035f),
                radialSegs = 6
            )
            // Ulnar (medial) artery
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.43f, 0.38f, 0.02f),
                    Vec3(side * 0.455f, 0.19f, 0.02f),
                    Vec3(side * 0.485f, 0.01f, 0.04f),
                    Vec3(side * 0.515f, -0.15f, 0.06f)
                ),
                radii = listOf(0.0055f, 0.0048f, 0.0042f, 0.0035f),
                radialSegs = 6
            )
            // Iliac -> Femoral -> Popliteal -> Tibial arteries down the legs
            b.addTubePath(
                points = listOf(
                    Vec3(0f, -0.22f, -0.04f),
                    Vec3(side * 0.085f, -0.32f, 0.01f),
                    Vec3(side * 0.145f, -0.48f, 0.03f),
                    Vec3(side * 0.155f, -0.72f, 0.01f),
                    Vec3(side * 0.165f, -0.94f, -0.02f),
                    Vec3(side * 0.165f, -1.24f, 0.005f),
                    Vec3(side * 0.165f, -1.44f, 0.035f)
                ),
                radii = listOf(0.011f, 0.0095f, 0.0085f, 0.0075f, 0.0065f, 0.0052f, 0.004f),
                radialSegs = 8
            )
        }
        // Coronary arteries over heart surface
        b.addTubePath(
            points = listOf(
                Vec3(0.01f, 0.58f, 0.105f),
                Vec3(0.03f, 0.51f, 0.132f),
                Vec3(0.065f, 0.44f, 0.125f)
            ),
            radii = listOf(0.0045f, 0.004f, 0.003f),
            radialSegs = 6
        )
        return b.build()
    }

    private fun buildVenousTree(): MeshData {
        val b = MeshBuilder()
        // Superior & Inferior Vena Cava
        b.addTubePath(
            points = listOf(
                Vec3(-0.058f, 0.80f, 0.045f),
                Vec3(-0.066f, 0.66f, 0.060f)
            ),
            radii = listOf(0.016f, 0.018f),
            radialSegs = 10
        )
        b.addTubePath(
            points = listOf(
                Vec3(-0.045f, 0.46f, 0.02f),
                Vec3(-0.035f, 0.25f, -0.03f),
                Vec3(-0.032f, 0.02f, -0.035f),
                Vec3(-0.028f, -0.22f, -0.03f)
            ),
            radii = listOf(0.016f, 0.015f, 0.014f, 0.013f),
            radialSegs = 10
        )

        for (side in listOf(-1f, 1f)) {
            // Brachiocephalic -> Internal Jugular veins
            b.addTubePath(
                points = listOf(
                    Vec3(-0.058f, 0.78f, 0.045f),
                    Vec3(side * 0.062f, 0.89f, 0.038f),
                    Vec3(side * 0.068f, 1.07f, 0.028f),
                    Vec3(side * 0.078f, 1.24f, 0.018f),
                    Vec3(side * 0.088f, 1.35f, 0.012f)
                ),
                radii = listOf(0.011f, 0.010f, 0.009f, 0.0075f, 0.006f),
                radialSegs = 8
            )
            // Subclavian -> Axillary -> Cephalic & Basilic veins down arms
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.062f, 0.84f, 0.038f),
                    Vec3(side * 0.17f, 0.875f, 0.025f),
                    Vec3(side * 0.30f, 0.84f, 0.018f),
                    Vec3(side * 0.37f, 0.71f, 0.015f),
                    Vec3(side * 0.42f, 0.54f, 0.022f),
                    Vec3(side * 0.46f, 0.37f, 0.032f),
                    Vec3(side * 0.50f, 0.16f, 0.050f),
                    Vec3(side * 0.53f, -0.08f, 0.065f)
                ),
                radii = listOf(0.010f, 0.009f, 0.0085f, 0.0075f, 0.0065f, 0.006f, 0.005f, 0.004f),
                radialSegs = 8
            )
            // Iliac -> Femoral -> Great Saphenous veins down legs
            b.addTubePath(
                points = listOf(
                    Vec3(-0.028f, -0.22f, -0.03f),
                    Vec3(side * 0.075f, -0.33f, 0.02f),
                    Vec3(side * 0.128f, -0.49f, 0.04f),
                    Vec3(side * 0.135f, -0.75f, 0.028f),
                    Vec3(side * 0.145f, -0.98f, 0.015f),
                    Vec3(side * 0.150f, -1.28f, 0.018f)
                ),
                radii = listOf(0.011f, 0.0095f, 0.0085f, 0.0075f, 0.0065f, 0.005f),
                radialSegs = 8
            )
        }
        return b.build()
    }

    private fun buildPeripheralNerves(): MeshData {
        val b = MeshBuilder()
        // Spinal cord inside canal
        b.addTubePath(
            points = listOf(
                Vec3(0f, 1.18f, -0.058f),
                Vec3(0f, 0.85f, -0.085f),
                Vec3(0f, 0.48f, -0.105f),
                Vec3(0f, 0.12f, -0.095f),
                Vec3(0f, -0.12f, -0.082f)
            ),
            radii = listOf(0.012f, 0.011f, 0.010f, 0.010f, 0.008f),
            radialSegs = 8
        )

        for (side in listOf(-1f, 1f)) {
            // Brachial Plexus roots -> Radial & Median/Ulnar cords down the arm
            for (rootY in listOf(1.02f, 0.96f, 0.90f)) {
                b.addTubePath(
                    points = listOf(
                        Vec3(side * 0.02f, rootY, -0.06f),
                        Vec3(side * 0.14f, 0.90f, -0.02f),
                        Vec3(side * 0.28f, 0.83f, 0.00f)
                    ),
                    radii = listOf(0.0045f, 0.0055f, 0.0055f),
                    radialSegs = 6
                )
            }
            // Median nerve down anterior arm
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.28f, 0.83f, 0.00f),
                    Vec3(side * 0.36f, 0.69f, 0.01f),
                    Vec3(side * 0.41f, 0.50f, 0.015f),
                    Vec3(side * 0.44f, 0.34f, 0.025f),
                    Vec3(side * 0.48f, 0.14f, 0.045f),
                    Vec3(side * 0.525f, -0.12f, 0.068f)
                ),
                radii = listOf(0.0055f, 0.005f, 0.0045f, 0.0042f, 0.0038f, 0.003f),
                radialSegs = 6
            )
            // Radial/Ulnar nerve branch along lateral/posterior arm
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.28f, 0.83f, 0.00f),
                    Vec3(side * 0.39f, 0.66f, -0.025f),
                    Vec3(side * 0.45f, 0.44f, -0.015f),
                    Vec3(side * 0.50f, 0.20f, 0.015f),
                    Vec3(side * 0.54f, -0.10f, 0.045f)
                ),
                radii = listOf(0.005f, 0.0045f, 0.004f, 0.0035f, 0.0028f),
                radialSegs = 6
            )
            // Thoracic Intercostal Nerves tracing ribs
            for (r in 0..5) {
                val t = r / 5f
                val y = 0.82f - t * 0.32f
                val w = 0.14f + 0.12f * sin(t * 0.8f * PI.toFloat() + 0.3f)
                b.addTubePath(
                    points = listOf(
                        Vec3(side * 0.02f, y + 0.02f, -0.085f),
                        Vec3(side * w * 0.85f, y, -0.02f),
                        Vec3(side * w, y - 0.02f, 0.07f),
                        Vec3(side * w * 0.55f, y - 0.03f, 0.14f)
                    ),
                    radii = listOf(0.003f, 0.003f, 0.0028f, 0.0022f),
                    radialSegs = 5
                )
            }
            // Sciatic & Femoral Nerves down the legs
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.03f, -0.18f, -0.06f),
                    Vec3(side * 0.12f, -0.34f, -0.055f),
                    Vec3(side * 0.17f, -0.58f, -0.035f),
                    Vec3(side * 0.175f, -0.92f, -0.025f),
                    Vec3(side * 0.175f, -1.26f, -0.015f)
                ),
                radii = listOf(0.007f, 0.0068f, 0.006f, 0.0048f, 0.0038f),
                radialSegs = 6
            )
        }
        return b.build()
    }

    private fun buildLymphaticSystem(): MeshData {
        val b = MeshBuilder()
        // Thoracic Duct ascending anterior to spine toward left venous angle
        b.addTubePath(
            points = listOf(
                Vec3(0.01f, 0.14f, -0.02f),
                Vec3(0.015f, 0.45f, -0.015f),
                Vec3(0.03f, 0.72f, 0.00f),
                Vec3(0.06f, 0.85f, 0.025f)
            ),
            radii = listOf(0.0055f, 0.0045f, 0.0045f, 0.004f),
            radialSegs = 6
        )
        // Bilateral Cervical & Axillary lymph chains & nodes
        for (side in listOf(-1f, 1f)) {
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.075f, 1.12f, 0.035f),
                    Vec3(side * 0.072f, 0.96f, 0.042f),
                    Vec3(side * 0.12f, 0.85f, 0.035f),
                    Vec3(side * 0.25f, 0.80f, 0.02f),
                    Vec3(side * 0.31f, 0.70f, 0.015f)
                ),
                radii = listOf(0.004f, 0.004f, 0.004f, 0.004f, 0.0035f),
                radialSegs = 6
            )
            // Lymph node clusters (neck & axilla)
            b.addEllipsoid(side * 0.075f, 1.06f, 0.042f, 0.012f, 0.016f, 0.011f, rings = 8, sectors = 10)
            b.addEllipsoid(side * 0.080f, 0.98f, 0.046f, 0.011f, 0.015f, 0.010f, rings = 8, sectors = 10)
            b.addEllipsoid(side * 0.26f, 0.79f, 0.022f, 0.015f, 0.015f, 0.013f, rings = 8, sectors = 10)
            b.addEllipsoid(side * 0.29f, 0.74f, 0.020f, 0.013f, 0.014f, 0.012f, rings = 8, sectors = 10)
        }
        return b.build()
    }

    private fun buildTrachea(): MeshData {
        val b = MeshBuilder()
        b.addTubePath(
            points = listOf(
                Vec3(0f, 1.01f, 0.038f),
                Vec3(0f, 0.88f, 0.035f),
                Vec3(0f, 0.74f, 0.028f)
            ),
            radii = listOf(0.022f, 0.021f, 0.021f),
            radialSegs = 14,
            rippleFreq = 12f,
            rippleAmp = 0.09f
        )
        b.addEllipsoid(0f, 1.02f, 0.045f, 0.030f, 0.028f, 0.028f, rings = 10, sectors = 14)
        return b.build()
    }

    private fun buildBronchi(): MeshData {
        val b = MeshBuilder()
        b.addTubePath(
            points = listOf(Vec3(0f, 0.745f, 0.028f), Vec3(-0.085f, 0.67f, 0.020f), Vec3(-0.155f, 0.61f, 0.015f)),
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
        b.addTubePath(
            points = listOf(Vec3(0f, 0.745f, 0.028f), Vec3(0.095f, 0.685f, 0.020f), Vec3(0.175f, 0.625f, 0.014f)),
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
        b.addEllipsoid(-0.172f, 0.625f, 0.012f, 0.106f, 0.210f, 0.118f, rings = 20, sectors = 22) { nx, ny, nz ->
            val apexTapering = (0.55f + 0.45f * (1f - ny) * 0.5f).coerceIn(0.42f, 1.12f)
            val medialFlatten = if (nx > 0f) 0.58f else 1.0f
            val fissure = 1f - 0.05f * kotlin.math.exp(-((ny - 0.15f) * 14f) * ((ny - 0.15f) * 14f))
            Vec3(-0.172f + nx * 0.106f * apexTapering * medialFlatten * fissure, 0.625f + ny * 0.210f, 0.012f + nz * 0.118f * apexTapering * fissure)
        }
        return b.build()
    }

    private fun buildLeftLung(): MeshData {
        val b = MeshBuilder()
        b.addEllipsoid(0.178f, 0.620f, 0.010f, 0.100f, 0.215f, 0.115f, rings = 20, sectors = 22) { nx, ny, nz ->
            val apexTapering = (0.52f + 0.48f * (1f - ny) * 0.5f).coerceIn(0.40f, 1.10f)
            val medialFlatten = if (nx < 0f) 0.58f else 1.0f
            val notch = if (nx < -0.1f && ny < 0.1f && nz > -0.2f) 0.68f else 1f
            Vec3(0.178f + nx * 0.100f * apexTapering * medialFlatten * notch, 0.620f + ny * 0.215f, 0.010f + nz * 0.115f * apexTapering)
        }
        return b.build()
    }

    private fun buildThyroid(): MeshData {
        val b = MeshBuilder()
        b.addEllipsoid(-0.036f, 0.945f, 0.056f, 0.022f, 0.040f, 0.020f, rings = 12, sectors = 14)
        b.addEllipsoid(0.036f, 0.945f, 0.056f, 0.022f, 0.040f, 0.020f, rings = 12, sectors = 14)
        b.addEllipsoid(0f, 0.935f, 0.060f, 0.030f, 0.016f, 0.012f, rings = 10, sectors = 12)
        return b.build()
    }

    private fun buildSalivaryGlands(): MeshData {
        val b = MeshBuilder()
        for (side in listOf(-1f, 1f)) {
            // Parotid gland cluster near mandibular ramus
            b.addEllipsoid(side * 0.088f, 1.195f, 0.048f, 0.024f, 0.036f, 0.026f, rings = 12, sectors = 14) { nx, ny, nz ->
                val lobules = 1f + 0.06f * sin(nx * 18f) * cos(ny * 18f)
                Vec3(side * 0.088f + nx * 0.024f * lobules, 1.195f + ny * 0.036f * lobules, 0.048f + nz * 0.026f * lobules)
            }
            // Submandibular gland
            b.addEllipsoid(side * 0.052f, 1.135f, 0.065f, 0.020f, 0.018f, 0.020f, rings = 10, sectors = 12)
        }
        return b.build()
    }

    private fun buildLiver(): MeshData {
        val b = MeshBuilder()
        b.addEllipsoid(-0.122f, 0.285f, 0.058f, 0.135f, 0.095f, 0.098f, rings = 20, sectors = 22) { nx, ny, nz ->
            val leftTaper = if (nx > 0f) (1f - nx * 0.35f) else 1f
            val flatBottom = if (ny < 0f && nx < 0f) 0.72f else 1f
            Vec3(-0.122f + nx * 0.145f, 0.285f + ny * 0.095f * leftTaper * flatBottom, 0.058f + nz * 0.098f * leftTaper)
        }
        b.addEllipsoid(0.035f, 0.305f, 0.066f, 0.075f, 0.048f, 0.058f, rings = 14, sectors = 16)
        return b.build()
    }

    private fun buildGallbladder(): MeshData {
        val b = MeshBuilder()
        b.addTubePath(
            points = listOf(Vec3(-0.145f, 0.175f, 0.112f), Vec3(-0.120f, 0.195f, 0.095f), Vec3(-0.088f, 0.215f, 0.072f)),
            radii = listOf(0.024f, 0.020f, 0.008f),
            radialSegs = 12
        )
        return b.build()
    }

    private fun buildStomach(): MeshData {
        val b = MeshBuilder()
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
        b.addTubePath(pts, radii, radialSegs = 12, rippleFreq = 18f, rippleAmp = 0.16f)
        b.addTubePath(
            points = listOf(Vec3(-0.175f, -0.22f, 0.048f), Vec3(-0.145f, -0.26f, 0.035f), Vec3(-0.120f, -0.28f, 0.025f)),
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
        val yCenter = if (isRight) 0.085f else 0.115f
        val sideSign = if (isRight) -1f else 1f
        b.addEllipsoid(xCenter, yCenter, -0.078f, 0.042f, 0.068f, 0.034f, rings = 16, sectors = 18) { nx, ny, nz ->
            val hilumIndent = if (sideSign * nx < 0f && abs(ny) < 0.55f) 0.65f else 1f
            Vec3(xCenter + nx * 0.042f * hilumIndent, yCenter + ny * 0.068f, -0.078f + nz * 0.034f)
        }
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
        b.addEllipsoid(0f, 1.43f, 0.00f, 0.138f, 0.142f, 0.162f, rings = 16, sectors = 20)
        // Cheekbones & upper maxilla
        b.addEllipsoid(0f, 1.32f, 0.075f, 0.098f, 0.065f, 0.078f, rings = 12, sectors = 14)
        // U-shaped Mandible jaw
        b.addTubePath(
            points = listOf(
                Vec3(-0.088f, 1.31f, 0.03f),
                Vec3(-0.078f, 1.23f, 0.065f),
                Vec3(0f, 1.205f, 0.115f),
                Vec3(0.078f, 1.23f, 0.065f),
                Vec3(0.088f, 1.31f, 0.03f)
            ),
            radii = listOf(0.018f, 0.020f, 0.022f, 0.020f, 0.018f),
            radialSegs = 8
        )
        return b.build()
    }

    private fun buildClavicleScapula(): MeshData {
        val b = MeshBuilder()
        for (side in listOf(-1f, 1f)) {
            // S-shaped Clavicle from sternal manubrium to acromion
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.025f, 0.875f, 0.132f),
                    Vec3(side * 0.105f, 0.895f, 0.135f),
                    Vec3(side * 0.215f, 0.895f, 0.085f),
                    Vec3(side * 0.315f, 0.890f, 0.015f)
                ),
                radii = listOf(0.016f, 0.014f, 0.013f, 0.016f),
                radialSegs = 8
            )
            // Scapular blade + Spine + Glenoid socket
            b.addEllipsoid(side * 0.21f, 0.72f, -0.13f, 0.085f, 0.125f, 0.020f, rings = 10, sectors = 12)
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.13f, 0.80f, -0.135f),
                    Vec3(side * 0.24f, 0.84f, -0.10f),
                    Vec3(side * 0.325f, 0.885f, -0.005f)
                ),
                radii = listOf(0.014f, 0.016f, 0.018f),
                radialSegs = 8
            )
            // Glenoid / Acromioclavicular socket
            b.addEllipsoid(side * 0.32f, 0.84f, 0.0f, 0.028f, 0.036f, 0.028f, rings = 10, sectors = 10)
        }
        return b.build()
    }

    private fun buildRibcage(): MeshData {
        val b = MeshBuilder()
        // Sculpted Manubrium, Body of Sternum & Xiphoid Process
        b.addEllipsoid(0f, 0.835f, 0.145f, 0.044f, 0.048f, 0.015f, rings = 10, sectors = 12)
        b.addTubePath(
            points = listOf(
                Vec3(0f, 0.79f, 0.155f),
                Vec3(0f, 0.65f, 0.168f),
                Vec3(0f, 0.51f, 0.155f),
                Vec3(0f, 0.44f, 0.142f)
            ),
            radii = listOf(0.028f, 0.026f, 0.022f, 0.010f),
            radialSegs = 8,
            ovalScaleX = 1.45f,
            ovalScaleZ = 0.42f
        )

        // 12 Pairs of broad flattened ribs + anterior costal arches
        for (r in 0..11) {
            val t = r / 11f
            val yBack = 0.90f - t * 0.54f
            val yFront = 0.85f - t * 0.55f
            val width = 0.15f + 0.145f * sin(t * 0.85f * PI.toFloat() + 0.25f)
            val depth = 0.115f + 0.052f * sin(t * 0.9f * PI.toFloat())
            for (side in listOf(-1f, 1f)) {
                val ribPts = ArrayList<Vec3>()
                val ribRadii = ArrayList<Float>()
                val segs = 12
                val endAngle = when {
                    r >= 10 -> 0.58f * PI.toFloat() // Floating ribs 11-12
                    r >= 7 -> 0.84f * PI.toFloat()  // False ribs 8-10 sweeping up to costal margin
                    else -> 0.96f * PI.toFloat()    // True ribs 1-7 reaching sternum
                }
                for (s in 0..segs) {
                    val u = s.toFloat() / segs
                    val a = u * endAngle
                    val rx = side * width * sin(a)
                    val rz = -0.105f + depth * (1f - cos(a))
                    val costalLift = if (r in 7..9 && u > 0.7f) (u - 0.7f) * 0.16f else 0f
                    val ry = yBack * (1f - u) + yFront * u - 0.032f * sin(a) + costalLift
                    ribPts.add(Vec3(rx, ry, rz))
                    ribRadii.add(0.0125f)
                }
                b.addTubePath(ribPts, ribRadii, radialSegs = 6, ovalScaleX = 1.25f, ovalScaleZ = 0.52f)
            }
        }
        return b.build()
    }

    private fun buildSpine(): MeshData {
        val b = MeshBuilder()
        val pts = ArrayList<Vec3>()
        val radii = ArrayList<Float>()
        val count = 24
        for (i in 0 until count) {
            val t = i.toFloat() / (count - 1)
            val y = 1.16f - t * 1.48f
            val z = -0.095f - 0.045f * sin(t * 2.1f * PI.toFloat())
            pts.add(Vec3(0f, y, z))
            radii.add(0.025f + t * 0.023f)
        }
        b.addTubePath(pts, radii, radialSegs = 10, rippleFreq = 22f, rippleAmp = 0.15f)
        return b.build()
    }

    private fun buildUpperLimbBones(): MeshData {
        val b = MeshBuilder()
        for (side in listOf(-1f, 1f)) {
            // Humeral Head & Shaft
            b.addEllipsoid(side * 0.345f, 0.835f, 0.0f, 0.038f, 0.038f, 0.038f, rings = 10, sectors = 12)
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.355f, 0.81f, 0.0f),
                    Vec3(side * 0.405f, 0.62f, 0.0f),
                    Vec3(side * 0.445f, 0.41f, 0.01f)
                ),
                radii = listOf(0.024f, 0.018f, 0.026f),
                radialSegs = 10
            )
            // Radius (lateral) & Ulna (medial)
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.460f, 0.39f, 0.015f),
                    Vec3(side * 0.495f, 0.20f, 0.035f),
                    Vec3(side * 0.535f, 0.00f, 0.060f)
                ),
                radii = listOf(0.014f, 0.012f, 0.016f),
                radialSegs = 8
            )
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.432f, 0.40f, 0.00f),
                    Vec3(side * 0.462f, 0.20f, 0.015f),
                    Vec3(side * 0.502f, 0.00f, 0.045f)
                ),
                radii = listOf(0.016f, 0.011f, 0.012f),
                radialSegs = 8
            )
            // Carpals + 5 Hand Metacarpal/Phalanx Rays
            b.addEllipsoid(side * 0.520f, -0.03f, 0.052f, 0.026f, 0.020f, 0.014f, rings = 8, sectors = 10)
            for (d in -2..2) {
                val spread = d * 0.012f
                b.addTubePath(
                    points = listOf(
                        Vec3(side * (0.52f + spread * 0.6f), -0.05f, 0.055f + d * 0.005f),
                        Vec3(side * (0.535f + spread), -0.15f, 0.070f + d * 0.006f),
                        Vec3(side * (0.545f + spread * 1.15f), -0.22f + abs(d) * 0.012f, 0.080f + d * 0.006f)
                    ),
                    radii = listOf(0.0065f, 0.0052f, 0.004f),
                    radialSegs = 6
                )
            }
        }
        return b.build()
    }

    private fun buildPelvis(): MeshData {
        val b = MeshBuilder()
        for (side in listOf(-1f, 1f)) {
            b.addEllipsoid(side * 0.175f, -0.27f, -0.02f, 0.085f, 0.105f, 0.095f, rings = 12, sectors = 14) { nx, ny, nz ->
                Vec3(side * 0.175f + nx * 0.085f - side * ny * 0.03f, -0.27f + ny * 0.105f, -0.02f + nz * 0.095f)
            }
        }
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

    private fun buildLowerLimbBones(): MeshData {
        val b = MeshBuilder()
        for (side in listOf(-1f, 1f)) {
            // Femoral Head + Neck -> Shaft -> Distal Condyles
            b.addEllipsoid(side * 0.155f, -0.38f, 0.01f, 0.036f, 0.036f, 0.036f, rings = 10, sectors = 10)
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.155f, -0.38f, 0.01f),
                    Vec3(side * 0.205f, -0.42f, 0.005f),
                    Vec3(side * 0.185f, -0.66f, 0.015f),
                    Vec3(side * 0.172f, -0.90f, 0.01f)
                ),
                radii = listOf(0.024f, 0.028f, 0.024f, 0.034f),
                radialSegs = 10
            )
            // Patella
            b.addEllipsoid(side * 0.172f, -0.91f, 0.052f, 0.024f, 0.024f, 0.014f, rings = 8, sectors = 10)
            // Tibia (medial) & Fibula (lateral)
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.165f, -0.94f, 0.012f),
                    Vec3(side * 0.162f, -1.18f, 0.012f),
                    Vec3(side * 0.162f, -1.42f, 0.008f)
                ),
                radii = listOf(0.030f, 0.020f, 0.024f),
                radialSegs = 10
            )
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.198f, -0.96f, -0.005f),
                    Vec3(side * 0.196f, -1.18f, -0.005f),
                    Vec3(side * 0.192f, -1.42f, -0.005f)
                ),
                radii = listOf(0.012f, 0.009f, 0.012f),
                radialSegs = 8
            )
            // Foot Tarsals & Metatarsals
            b.addTubePath(
                points = listOf(
                    Vec3(side * 0.172f, -1.45f, -0.02f),
                    Vec3(side * 0.172f, -1.48f, 0.05f),
                    Vec3(side * 0.172f, -1.49f, 0.13f)
                ),
                radii = listOf(0.028f, 0.030f, 0.024f),
                radialSegs = 8,
                ovalScaleX = 1.35f,
                ovalScaleZ = 0.55f
            )
        }
        return b.build()
    }

    private fun buildMusculatureTorso(): MeshData {
        val b = MeshBuilder()
        for (side in listOf(-1f, 1f)) {
            b.addEllipsoid(side * 0.135f, 0.72f, 0.148f, 0.115f, 0.095f, 0.038f, rings = 12, sectors = 14)
        }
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
            b.addEllipsoid(side * 0.355f, 0.80f, 0f, 0.085f, 0.095f, 0.082f, rings = 12, sectors = 14)
            b.addEllipsoid(side * 0.435f, 0.54f, 0.01f, 0.064f, 0.14f, 0.068f, rings = 12, sectors = 14)
            b.addEllipsoid(side * 0.165f, -0.66f, 0.025f, 0.102f, 0.22f, 0.098f, rings = 14, sectors = 16)
            b.addEllipsoid(side * 0.17f, -1.14f, -0.02f, 0.068f, 0.17f, 0.072f, rings = 12, sectors = 14)
        }
        return b.build()
    }
}
