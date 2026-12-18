package com.example

import com.example.data.LessonsData
import com.example.data.OrgansData
import com.example.data.QuizQuestionsData
import com.example.data.SystemsData
import com.example.engine3d.AnatomicalMeshBuilder
import com.example.model.OrganSystemId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AnatomyEngineUnitTest {

    @Test
    fun allOrgansAndBodyShellBuildValidMeshes() {
        val shell = AnatomicalMeshBuilder.buildBodyShell()
        assertTrue(shell.vertexCount > 100)
        assertTrue(shell.triangleCount > 100)
        assertTrue(shell.vertexCount < 65535)

        OrgansData.allOrgans.forEach { organ ->
            val mesh = AnatomicalMeshBuilder.buildOrganMesh(organ.id)
            assertTrue("Organ ${organ.id} has vertices", mesh.vertexCount > 10)
            assertTrue("Organ ${organ.id} has triangles", mesh.triangleCount > 10)
            assertTrue("Organ ${organ.id} fits 16-bit indices", mesh.vertexCount < 65535)
            assertTrue("Organ ${organ.id} has valid normals", mesh.normals.size == mesh.positions.size)
            assertTrue("Organ ${organ.id} has finite coords", mesh.positions.all { it.isFinite() })
        }
    }

    @Test
    fun allSystemsAndQuizQuestionsAreConsistent() {
        assertEquals(10, SystemsData.allSystems.size)
        SystemsData.allSystems.forEach { sys ->
            sys.linkedOrganIds.forEach { oid ->
                assertTrue("Linked organ $oid exists", OrgansData.findById(oid) != null)
            }
        }
        assertTrue("At least 30 quiz questions", QuizQuestionsData.allQuestions.size >= 30)
        QuizQuestionsData.allQuestions.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in 0..3)
            assertTrue(q.system != OrganSystemId.ALL)
        }
        assertTrue(LessonsData.allLessons.isNotEmpty())
    }
}
