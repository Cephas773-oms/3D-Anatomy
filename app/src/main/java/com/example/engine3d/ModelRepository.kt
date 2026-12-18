package com.example.engine3d

import android.content.Context
import android.net.Uri
import com.example.data.OrgansData
import com.example.model.LoadedModelSlot
import com.example.model.ModelSourceType
import com.example.model.OrganInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * Modular 3D model manager supporting:
 * 1. Discovery of bundled .glb/.gltf models inside assets/models/<category>/<organ_id>.glb
 * 2. Runtime replacement/loading of external .glb/.gltf files via Storage Access Framework
 * 3. Graceful fallback to high-detail procedural anatomical 3D meshes
 */
class ModelRepository(private val context: Context) {

    private val meshCache = ConcurrentHashMap<String, MeshData>()
    private val slotMetadata = ConcurrentHashMap<String, LoadedModelSlot>()
    private var bodyShellCache: MeshData? = null

    suspend fun preloadAllOrgans(
        onProgress: (loaded: Int, total: Int) -> Unit = { _, _ -> }
    ): List<LoadedModelSlot> = withContext(Dispatchers.Default) {
        if (bodyShellCache == null) {
            bodyShellCache = AnatomicalMeshBuilder.buildBodyShell()
        }
        val organs = OrgansData.allOrgans
        organs.forEachIndexed { index, organ ->
            if (!meshCache.containsKey(organ.id)) {
                loadOrganMeshInternal(organ)
            }
            onProgress(index + 1, organs.size)
        }
        getModelSlots()
    }

    fun getBodyShellMesh(): MeshData {
        return bodyShellCache ?: AnatomicalMeshBuilder.buildBodyShell().also { bodyShellCache = it }
    }

    fun getMeshForOrgan(organId: String): MeshData? = meshCache[organId]

    fun getModelSlots(): List<LoadedModelSlot> {
        return OrgansData.allOrgans.mapNotNull { slotMetadata[it.id] }
    }

    private fun loadOrganMeshInternal(organ: OrganInfo) {
        val candidatePaths = listOf(
            organ.assetRelativePath,
            organ.assetRelativePath.replace(".glb", ".gltf")
        )

        for (assetPath in candidatePaths) {
            val bytes = runCatching {
                context.assets.open(assetPath).use { it.readBytes() }
            }.getOrNull()

            if (bytes != null) {
                val parsed = GlbParser.parse(
                    bytes = bytes,
                    fitTargetCenter = organ.focusTarget,
                    fitTargetRadius = 0.14f
                )
                if (parsed.isSuccess) {
                    val mesh = parsed.getOrThrow()
                    meshCache[organ.id] = mesh
                    slotMetadata[organ.id] = LoadedModelSlot(
                        organId = organ.id,
                        organName = organ.name,
                        expectedAssetPath = organ.assetRelativePath,
                        sourceType = ModelSourceType.ASSET_GLB,
                        vertexCount = mesh.vertexCount,
                        triangleCount = mesh.triangleCount
                    )
                    return
                }
            }
        }

        // Graceful fallback to procedural multi-part anatomical mesh
        val fallbackMesh = AnatomicalMeshBuilder.buildOrganMesh(organ.id)
        meshCache[organ.id] = fallbackMesh
        slotMetadata[organ.id] = LoadedModelSlot(
            organId = organ.id,
            organName = organ.name,
            expectedAssetPath = organ.assetRelativePath,
            sourceType = ModelSourceType.PROCEDURAL_ANATOMICAL,
            vertexCount = fallbackMesh.vertexCount,
            triangleCount = fallbackMesh.triangleCount
        )
    }

    suspend fun importCustomModelForOrgan(
        organId: String,
        uri: Uri,
        displayName: String
    ): Result<LoadedModelSlot> = withContext(Dispatchers.IO) {
        runCatching {
            val organ = OrgansData.findById(organId)
                ?: error("Unknown organ slot: $organId")
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Unable to read selected 3D model file")

            val fallbackMesh = meshCache[organId] ?: AnatomicalMeshBuilder.buildOrganMesh(organId)
            val parsedMesh = GlbParser.parse(
                bytes = bytes,
                fitTargetCenter = fallbackMesh.center,
                fitTargetRadius = fallbackMesh.boundingRadius
            ).getOrThrow()

            meshCache[organId] = parsedMesh
            val slot = LoadedModelSlot(
                organId = organId,
                organName = organ.name,
                expectedAssetPath = organ.assetRelativePath,
                sourceType = ModelSourceType.USER_IMPORTED_GLB,
                vertexCount = parsedMesh.vertexCount,
                triangleCount = parsedMesh.triangleCount,
                customDisplayName = displayName
            )
            slotMetadata[organId] = slot
            slot
        }
    }

    suspend fun resetOrganToDefault(organId: String): LoadedModelSlot? = withContext(Dispatchers.Default) {
        val organ = OrgansData.findById(organId) ?: return@withContext null
        loadOrganMeshInternal(organ)
        slotMetadata[organId]
    }
}
