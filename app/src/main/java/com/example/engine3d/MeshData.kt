package com.example.engine3d

import com.example.model.Vec3
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class MeshData(
    val positions: FloatArray,
    val normals: FloatArray,
    val indices: ShortArray,
    val center: Vec3,
    val boundingRadius: Float,
    val minBounds: Vec3,
    val maxBounds: Vec3
) {
    val vertexCount: Int get() = positions.size / 3
    val triangleCount: Int get() = indices.size / 3

    fun toPositionBuffer(): FloatBuffer =
        ByteBuffer.allocateDirect(positions.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(positions); position(0) }

    fun toNormalBuffer(): FloatBuffer =
        ByteBuffer.allocateDirect(normals.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(normals); position(0) }

    fun toIndexBuffer(): ShortBuffer =
        ByteBuffer.allocateDirect(indices.size * 2)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer()
            .apply { put(indices); position(0) }
}

class MeshBuilder {
    private val posList = ArrayList<Float>(4096)
    private val normList = ArrayList<Float>(4096)
    private val idxList = ArrayList<Short>(8192)

    fun addEllipsoid(
        cx: Float,
        cy: Float,
        cz: Float,
        rx: Float,
        ry: Float,
        rz: Float,
        rings: Int = 18,
        sectors: Int = 24,
        deform: ((nx: Float, ny: Float, nz: Float) -> Vec3)? = null
    ) {
        val baseVertex = posList.size / 3
        for (r in 0..rings) {
            val v = r.toFloat() / rings
            val phi = v * PI.toFloat()
            val sinPhi = sin(phi)
            val cosPhi = cos(phi)
            for (s in 0..sectors) {
                val u = s.toFloat() / sectors
                val theta = u * 2f * PI.toFloat()
                val nx = sinPhi * cos(theta)
                val ny = cosPhi
                val nz = sinPhi * sin(theta)
                val p = if (deform != null) {
                    deform(nx, ny, nz)
                } else {
                    Vec3(cx + rx * nx, cy + ry * ny, cz + rz * nz)
                }
                posList.add(p.x)
                posList.add(p.y)
                posList.add(p.z)

                // Approximate smooth normal scaled by inverse radii
                val nnx = nx / max(rx, 0.001f)
                val nny = ny / max(ry, 0.001f)
                val nnz = nz / max(rz, 0.001f)
                val len = sqrt(nnx * nnx + nny * nny + nnz * nnz).coerceAtLeast(1e-5f)
                normList.add(nnx / len)
                normList.add(nny / len)
                normList.add(nnz / len)
            }
        }
        val stride = sectors + 1
        for (r in 0 until rings) {
            for (s in 0 until sectors) {
                val i0 = (baseVertex + r * stride + s).toShort()
                val i1 = (baseVertex + (r + 1) * stride + s).toShort()
                val i2 = (baseVertex + (r + 1) * stride + (s + 1)).toShort()
                val i3 = (baseVertex + r * stride + (s + 1)).toShort()
                idxList.add(i0); idxList.add(i1); idxList.add(i2)
                idxList.add(i0); idxList.add(i2); idxList.add(i3)
            }
        }
    }

    fun addTubePath(
        points: List<Vec3>,
        radii: List<Float>,
        radialSegs: Int = 12,
        capEnds: Boolean = true,
        ovalScaleX: Float = 1f,
        ovalScaleZ: Float = 1f,
        rippleFreq: Float = 0f,
        rippleAmp: Float = 0f
    ) {
        if (points.size < 2) return
        val baseVertex = posList.size / 3
        val nPts = points.size

        var prevTangent = normalize(sub(points[1], points[0]))
        var normal = perpendicular(prevTangent)

        for (i in 0 until nPts) {
            val tangent = when (i) {
                0 -> normalize(sub(points[1], points[0]))
                nPts - 1 -> normalize(sub(points[nPts - 1], points[nPts - 2]))
                else -> normalize(sub(points[i + 1], points[i - 1]))
            }
            // Parallel transport normal
            val axis = cross(prevTangent, tangent)
            val axisLen = length(axis)
            if (axisLen > 1e-4f) {
                val dotT = dot(prevTangent, tangent).coerceIn(-1f, 1f)
                val angle = kotlin.math.acos(dotT)
                normal = rotateAroundAxis(normal, normalize(axis), angle)
            }
            normal = normalize(sub(normal, scale(tangent, dot(normal, tangent))))
            val binormal = normalize(cross(tangent, normal))
            prevTangent = tangent

            val baseR = radii[i.coerceIn(0, radii.lastIndex)]
            val ripple = if (rippleFreq > 0f) {
                1f + rippleAmp * sin(i.toFloat() / (nPts - 1) * rippleFreq * 2f * PI.toFloat())
            } else 1f
            val r = baseR * ripple
            val p = points[i]

            for (s in 0..radialSegs) {
                val theta = s.toFloat() / radialSegs * 2f * PI.toFloat()
                val ct = cos(theta) * ovalScaleX
                val st = sin(theta) * ovalScaleZ
                val dir = normalize(add(scale(normal, ct), scale(binormal, st)))
                val vPos = add(p, scale(dir, r))
                posList.add(vPos.x)
                posList.add(vPos.y)
                posList.add(vPos.z)
                normList.add(dir.x)
                normList.add(dir.y)
                normList.add(dir.z)
            }
        }

        val stride = radialSegs + 1
        for (i in 0 until nPts - 1) {
            for (s in 0 until radialSegs) {
                val i0 = (baseVertex + i * stride + s).toShort()
                val i1 = (baseVertex + (i + 1) * stride + s).toShort()
                val i2 = (baseVertex + (i + 1) * stride + (s + 1)).toShort()
                val i3 = (baseVertex + i * stride + (s + 1)).toShort()
                idxList.add(i0); idxList.add(i1); idxList.add(i2)
                idxList.add(i0); idxList.add(i2); idxList.add(i3)
            }
        }

        if (capEnds) {
            // Start cap
            val startCenterIdx = (posList.size / 3).toShort()
            val startT = normalize(sub(points[0], points[1]))
            posList.add(points.first().x); posList.add(points.first().y); posList.add(points.first().z)
            normList.add(startT.x); normList.add(startT.y); normList.add(startT.z)
            for (s in 0 until radialSegs) {
                idxList.add(startCenterIdx)
                idxList.add((baseVertex + s + 1).toShort())
                idxList.add((baseVertex + s).toShort())
            }
            // End cap
            val endCenterIdx = (posList.size / 3).toShort()
            val endT = normalize(sub(points.last(), points[points.lastIndex - 1]))
            posList.add(points.last().x); posList.add(points.last().y); posList.add(points.last().z)
            normList.add(endT.x); normList.add(endT.y); normList.add(endT.z)
            val lastRow = baseVertex + (nPts - 1) * stride
            for (s in 0 until radialSegs) {
                idxList.add(endCenterIdx)
                idxList.add((lastRow + s).toShort())
                idxList.add((lastRow + s + 1).toShort())
            }
        }
    }

    fun build(): MeshData {
        val pos = posList.toFloatArray()
        val norm = normList.toFloatArray()
        val idx = idxList.toShortArray()
        return computeBoundsAndMesh(pos, norm, idx)
    }

    companion object {
        fun computeBoundsAndMesh(pos: FloatArray, norm: FloatArray, idx: ShortArray): MeshData {
            var minX = Float.MAX_VALUE; var minY = Float.MAX_VALUE; var minZ = Float.MAX_VALUE
            var maxX = -Float.MAX_VALUE; var maxY = -Float.MAX_VALUE; var maxZ = -Float.MAX_VALUE
            for (i in pos.indices step 3) {
                val x = pos[i]; val y = pos[i + 1]; val z = pos[i + 2]
                minX = min(minX, x); minY = min(minY, y); minZ = min(minZ, z)
                maxX = max(maxX, x); maxY = max(maxY, y); maxZ = max(maxZ, z)
            }
            val cx = (minX + maxX) * 0.5f
            val cy = (minY + maxY) * 0.5f
            val cz = (minZ + maxZ) * 0.5f
            var maxR2 = 0f
            for (i in pos.indices step 3) {
                val dx = pos[i] - cx
                val dy = pos[i + 1] - cy
                val dz = pos[i + 2] - cz
                val r2 = dx * dx + dy * dy + dz * dz
                if (r2 > maxR2) maxR2 = r2
            }
            return MeshData(
                positions = pos,
                normals = norm,
                indices = idx,
                center = Vec3(cx, cy, cz),
                boundingRadius = sqrt(maxR2).coerceAtLeast(0.05f),
                minBounds = Vec3(minX, minY, minZ),
                maxBounds = Vec3(maxX, maxY, maxZ)
            )
        }

        private fun add(a: Vec3, b: Vec3) = Vec3(a.x + b.x, a.y + b.y, a.z + b.z)
        private fun sub(a: Vec3, b: Vec3) = Vec3(a.x - b.x, a.y - b.y, a.z - b.z)
        private fun scale(a: Vec3, s: Float) = Vec3(a.x * s, a.y * s, a.z * s)
        private fun dot(a: Vec3, b: Vec3) = a.x * b.x + a.y * b.y + a.z * b.z
        private fun cross(a: Vec3, b: Vec3) = Vec3(
            a.y * b.z - a.z * b.y,
            a.z * b.x - a.x * b.z,
            a.x * b.y - a.y * b.x
        )
        private fun length(a: Vec3) = sqrt(a.x * a.x + a.y * a.y + a.z * a.z)
        private fun normalize(a: Vec3): Vec3 {
            val l = length(a).coerceAtLeast(1e-6f)
            return Vec3(a.x / l, a.y / l, a.z / l)
        }
        private fun perpendicular(v: Vec3): Vec3 {
            val ref = if (kotlin.math.abs(v.y) < 0.9f) Vec3(0f, 1f, 0f) else Vec3(1f, 0f, 0f)
            return normalize(cross(v, ref))
        }
        private fun rotateAroundAxis(v: Vec3, axis: Vec3, angle: Float): Vec3 {
            val c = cos(angle)
            val s = sin(angle)
            val k = dot(axis, v)
            val cr = cross(axis, v)
            return Vec3(
                v.x * c + cr.x * s + axis.x * k * (1f - c),
                v.y * c + cr.y * s + axis.y * k * (1f - c),
                v.z * c + cr.z * s + axis.z * k * (1f - c)
            )
        }
    }
}
