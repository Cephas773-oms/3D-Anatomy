package com.example.engine3d

import android.util.Base64
import com.example.model.Vec3
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Lightweight GLTF 2.0 / Binary GLB parser supporting POSITION, NORMAL, and INDICES accessors.
 * Allows anatomical .glb/.gltf models to be bundled in assets/models/ or hot-loaded at runtime.
 */
object GlbParser {
    private const val GLB_MAGIC = 0x46546C67 // "glTF"
    private const val CHUNK_JSON = 0x4E4F534A // "JSON"
    private const val CHUNK_BIN = 0x004E4942  // "BIN\0"

    fun parse(bytes: ByteArray, fitTargetCenter: Vec3? = null, fitTargetRadius: Float? = null): Result<MeshData> {
        return runCatching {
            val textPrefix = String(bytes.take(32).toByteArray(), Charsets.UTF_8).trimStart()
            val (json, binChunk) = if (textPrefix.startsWith("{")) {
                val jsonObj = JSONObject(String(bytes, Charsets.UTF_8))
                val embeddedBin = extractEmbeddedBuffer(jsonObj)
                jsonObj to embeddedBin
            } else {
                parseGlbContainer(bytes)
            }

            val accessors = json.optJSONArray("accessors")
                ?: error("GLTF/GLB contains no accessors")
            val bufferViews = json.optJSONArray("bufferViews")
                ?: error("GLTF/GLB contains no bufferViews")
            val meshes = json.optJSONArray("meshes")
                ?: error("GLTF/GLB contains no meshes")

            val allPositions = ArrayList<Float>()
            val allNormals = ArrayList<Float>()
            val allIndices = ArrayList<Short>()

            for (m in 0 until meshes.length()) {
                val primitives = meshes.getJSONObject(m).getJSONArray("primitives")
                for (p in 0 until primitives.length()) {
                    val prim = primitives.getJSONObject(p)
                    val attrs = prim.getJSONObject("attributes")
                    if (!attrs.has("POSITION")) continue

                    val posAccIdx = attrs.getInt("POSITION")
                    val posData = readVec3FloatAccessor(accessors.getJSONObject(posAccIdx), bufferViews, binChunk)

                    val normData = if (attrs.has("NORMAL")) {
                        val normAccIdx = attrs.getInt("NORMAL")
                        readVec3FloatAccessor(accessors.getJSONObject(normAccIdx), bufferViews, binChunk)
                    } else {
                        FloatArray(posData.size) // Filled after index resolution
                    }

                    val vertexOffset = allPositions.size / 3
                    if (vertexOffset + (posData.size / 3) > 65000) {
                        // Keep index count compatible with GLES20 unsigned short indices
                        continue
                    }

                    for (f in posData) allPositions.add(f)

                    val primIndices: IntArray = if (prim.has("indices")) {
                        val idxAcc = accessors.getJSONObject(prim.getInt("indices"))
                        readScalarIntAccessor(idxAcc, bufferViews, binChunk)
                    } else {
                        IntArray(posData.size / 3) { it }
                    }

                    if (!attrs.has("NORMAL")) {
                        computeSmoothNormals(posData, primIndices, normData)
                    }
                    for (f in normData) allNormals.add(f)

                    for (idx in primIndices) {
                        allIndices.add((vertexOffset + idx).toShort())
                    }
                }
            }

            require(allPositions.isNotEmpty() && allIndices.isNotEmpty()) {
                "No valid triangle geometry found in GLB/GLTF file"
            }

            val rawPos = allPositions.toFloatArray()
            val rawNorm = allNormals.toFloatArray()
            val rawIdx = allIndices.toShortArray()

            val mesh = MeshBuilder.computeBoundsAndMesh(rawPos, rawNorm, rawIdx)
            if (fitTargetCenter != null && fitTargetRadius != null && mesh.boundingRadius > 1e-5f) {
                val scale = fitTargetRadius / mesh.boundingRadius
                val fittedPos = FloatArray(rawPos.size)
                for (i in rawPos.indices step 3) {
                    fittedPos[i] = fitTargetCenter.x + (rawPos[i] - mesh.center.x) * scale
                    fittedPos[i + 1] = fitTargetCenter.y + (rawPos[i + 1] - mesh.center.y) * scale
                    fittedPos[i + 2] = fitTargetCenter.z + (rawPos[i + 2] - mesh.center.z) * scale
                }
                MeshBuilder.computeBoundsAndMesh(fittedPos, rawNorm, rawIdx)
            } else {
                mesh
            }
        }
    }

    private fun parseGlbContainer(bytes: ByteArray): Pair<JSONObject, ByteArray> {
        require(bytes.size >= 20) { "File too small to be a valid GLB" }
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val magic = buf.int
        require(magic == GLB_MAGIC) { "Invalid GLB header magic" }
        val version = buf.int
        require(version == 2) { "Unsupported GLTF version $version (requires 2.0)" }
        buf.int // total length

        var jsonObj: JSONObject? = null
        var binData = ByteArray(0)

        while (buf.remaining() >= 8) {
            val chunkLen = buf.int
            val chunkType = buf.int
            if (chunkLen < 0 || chunkLen > buf.remaining()) break
            val chunkBytes = ByteArray(chunkLen)
            buf.get(chunkBytes)
            when (chunkType) {
                CHUNK_JSON -> jsonObj = JSONObject(String(chunkBytes, Charsets.UTF_8))
                CHUNK_BIN -> binData = chunkBytes
            }
        }
        return (jsonObj ?: error("Missing JSON chunk in GLB")) to binData
    }

    private fun extractEmbeddedBuffer(json: JSONObject): ByteArray {
        val buffers = json.optJSONArray("buffers") ?: return ByteArray(0)
        if (buffers.length() == 0) return ByteArray(0)
        val uri = buffers.getJSONObject(0).optString("uri", "")
        if (uri.startsWith("data:") && uri.contains(";base64,")) {
            val b64 = uri.substringAfter(";base64,")
            return Base64.decode(b64, Base64.DEFAULT)
        }
        return ByteArray(0)
    }

    private fun readVec3FloatAccessor(
        accessor: JSONObject,
        bufferViews: org.json.JSONArray,
        bin: ByteArray
    ): FloatArray {
        val bvIndex = accessor.getInt("bufferView")
        val bv = bufferViews.getJSONObject(bvIndex)
        val bvOffset = bv.optInt("byteOffset", 0)
        val accOffset = accessor.optInt("byteOffset", 0)
        val stride = bv.optInt("byteStride", 12).let { if (it < 12) 12 else it }
        val count = accessor.getInt("count")

        val out = FloatArray(count * 3)
        val bb = ByteBuffer.wrap(bin).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until count) {
            val pos = bvOffset + accOffset + i * stride
            if (pos + 12 > bin.size) break
            out[i * 3] = bb.getFloat(pos)
            out[i * 3 + 1] = bb.getFloat(pos + 4)
            out[i * 3 + 2] = bb.getFloat(pos + 8)
        }
        return out
    }

    private fun readScalarIntAccessor(
        accessor: JSONObject,
        bufferViews: org.json.JSONArray,
        bin: ByteArray
    ): IntArray {
        val bv = bufferViews.getJSONObject(accessor.getInt("bufferView"))
        val bvOffset = bv.optInt("byteOffset", 0)
        val accOffset = accessor.optInt("byteOffset", 0)
        val compType = accessor.getInt("componentType") // 5121 UBYTE, 5123 USHORT, 5125 UINT
        val count = accessor.getInt("count")
        val out = IntArray(count)
        val bb = ByteBuffer.wrap(bin).order(ByteOrder.LITTLE_ENDIAN)
        val start = bvOffset + accOffset

        when (compType) {
            5121 -> for (i in 0 until count) {
                if (start + i < bin.size) out[i] = bin[start + i].toInt() and 0xFF
            }
            5123 -> for (i in 0 until count) {
                if (start + i * 2 + 2 <= bin.size) out[i] = bb.getShort(start + i * 2).toInt() and 0xFFFF
            }
            5125 -> for (i in 0 until count) {
                if (start + i * 4 + 4 <= bin.size) out[i] = bb.getInt(start + i * 4)
            }
        }
        return out
    }

    private fun computeSmoothNormals(pos: FloatArray, indices: IntArray, outNorm: FloatArray) {
        for (t in indices.indices step 3) {
            if (t + 2 >= indices.size) break
            val i0 = indices[t] * 3
            val i1 = indices[t + 1] * 3
            val i2 = indices[t + 2] * 3
            if (i0 + 2 >= pos.size || i1 + 2 >= pos.size || i2 + 2 >= pos.size) continue

            val ux = pos[i1] - pos[i0]; val uy = pos[i1 + 1] - pos[i0 + 1]; val uz = pos[i1 + 2] - pos[i0 + 2]
            val vx = pos[i2] - pos[i0]; val vy = pos[i2 + 1] - pos[i0 + 1]; val vz = pos[i2 + 2] - pos[i0 + 2]
            val nx = uy * vz - uz * vy
            val ny = uz * vx - ux * vz
            val nz = ux * vy - uy * vx

            outNorm[i0] += nx; outNorm[i0 + 1] += ny; outNorm[i0 + 2] += nz
            outNorm[i1] += nx; outNorm[i1 + 1] += ny; outNorm[i1 + 2] += nz
            outNorm[i2] += nx; outNorm[i2 + 1] += ny; outNorm[i2 + 2] += nz
        }
        for (i in outNorm.indices step 3) {
            val len = max(sqrt(outNorm[i] * outNorm[i] + outNorm[i + 1] * outNorm[i + 1] + outNorm[i + 2] * outNorm[i + 2]), 1e-5f)
            outNorm[i] /= len; outNorm[i + 1] /= len; outNorm[i + 2] /= len
        }
    }
}
