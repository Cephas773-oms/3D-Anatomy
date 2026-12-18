package com.example.model

import androidx.compose.ui.graphics.Color

enum class OrganCategory(val label: String, val folderName: String) {
    BRAIN("Brain & Neuroanatomy", "brain"),
    HEART("Heart & Great Vessels", "heart"),
    VASCULAR("Arteries, Veins & Lymphatics", "vascular"),
    RESPIRATORY("Respiratory System", "respiratory"),
    DIGESTIVE("Digestive System", "digestive"),
    URINARY("Urinary System", "urinary"),
    OTHER("Endocrine & Glands", "other"),
    SKELETAL("Skeletal Framework", "skeletal"),
    MUSCULAR("Muscular Layer", "muscular")
}

enum class OrganSystemId(val displayName: String) {
    ALL("All Systems"),
    SKELETAL("Skeletal System"),
    MUSCULAR("Muscular System"),
    NERVOUS("Nervous System"),
    CARDIOVASCULAR("Cardiovascular System"),
    RESPIRATORY("Respiratory System"),
    DIGESTIVE("Digestive System"),
    ENDOCRINE("Endocrine System"),
    URINARY("Urinary System"),
    REPRODUCTIVE("Reproductive System"),
    INTEGUMENTARY("Integumentary System")
}

enum class BodyRegion(val label: String) {
    HEAD_NECK("Head & Neck"),
    THORAX("Thorax & Chest"),
    ABDOMEN("Abdomen"),
    PELVIS("Pelvis"),
    UPPER_LIMBS("Upper Limbs"),
    LOWER_LIMBS("Lower Limbs")
}

enum class AnatomyLayerMode(val label: String) {
    FULL_STUDIO("Full Dissection"),
    VISCERA_VESSELS("Viscera & Vessels"),
    NEURO_VASCULAR("Neuro-Vascular"),
    SKELETAL_ONLY("Skeletal Focus"),
    MUSCULAR_SURFACE("Muscular Surface")
}

enum class CameraViewPreset(val label: String, val yawDeg: Float, val pitchDeg: Float) {
    FRONT("Front", 0f, 8f),
    BACK("Back", 180f, 8f),
    LEFT("Left", -90f, 8f),
    RIGHT("Right", 90f, 8f),
    RESET("Reset", 22f, 10f)
}

enum class DifficultyLevel(val label: String) {
    ALL("All Levels"),
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class ModelSourceType(val label: String) {
    PROCEDURAL_ANATOMICAL("Procedural 3D Fallback"),
    ASSET_GLB("Bundled GLB/GLTF Asset"),
    USER_IMPORTED_GLB("Custom Imported GLB/GLTF")
}

data class Vec3(val x: Float, val y: Float, val z: Float)

data class OrganInfo(
    val id: String,
    val name: String,
    val latinName: String,
    val category: OrganCategory,
    val region: BodyRegion,
    val systems: List<OrganSystemId>,
    val description: String,
    val location: String,
    val mainFunctions: List<String>,
    val importantStructures: List<String>,
    val clinicalRelevance: String,
    val interestingFacts: List<String>,
    val colorRgb: Triple<Float, Float, Float>,
    val glossiness: Float = 0.45f,
    val focusTarget: Vec3,
    val focusDistance: Float,
    val assetRelativePath: String,
    val isBodyOverlay: Boolean = false
)

data class OrganSystemInfo(
    val id: OrganSystemId,
    val name: String,
    val shortSummary: String,
    val detailedDescription: String,
    val homeostaticRole: String,
    val keyOrgansText: List<String>,
    val linkedOrganIds: List<String>,
    val clinicalHighlights: String,
    val accentColor: Color,
    val defaultFocus: Vec3,
    val defaultDistance: Float
)

data class QuizQuestion(
    val id: String,
    val system: OrganSystemId,
    val difficulty: DifficultyLevel,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val relatedOrganId: String? = null
)

data class LessonStep(
    val title: String,
    val identificationTip: String,
    val functionSummary: String,
    val clinicalNote: String,
    val organId: String,
    val systemId: OrganSystemId
)

data class LearningLesson(
    val id: String,
    val title: String,
    val subtitle: String,
    val level: String,
    val durationMinutes: Int,
    val systemId: OrganSystemId,
    val overview: String,
    val steps: List<LessonStep>
)

enum class AppNavItem(val title: String, val group: String) {
    DASHBOARD("Dashboard", "Core"),
    EXPLORE_BODY("Explore Human Body", "3D Studio"),
    ORGAN_SYSTEMS("Organ Systems", "3D Studio"),
    INDIVIDUAL_ORGANS("Individual Organs", "3D Studio"),
    SKELETAL_SYSTEM("Skeletal System", "Systems"),
    MUSCULAR_SYSTEM("Muscular System", "Systems"),
    CARDIOVASCULAR_SYSTEM("Cardiovascular System", "Systems"),
    NERVOUS_SYSTEM("Nervous System", "Systems"),
    RESPIRATORY_SYSTEM("Respiratory System", "Systems"),
    DIGESTIVE_SYSTEM("Digestive System", "Systems"),
    LEARNING_MODE("Learning Mode", "Education"),
    QUIZZES("Quizzes", "Education"),
    ABOUT("About & Models", "Platform")
}

data class LoadedModelSlot(
    val organId: String,
    val organName: String,
    val expectedAssetPath: String,
    val sourceType: ModelSourceType,
    val vertexCount: Int,
    val triangleCount: Int,
    val customDisplayName: String? = null
)
