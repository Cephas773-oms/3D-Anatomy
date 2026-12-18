package com.example.data

import com.example.model.LearningLesson
import com.example.model.LessonStep
import com.example.model.OrganSystemId

object LessonsData {
    val allLessons: List<LearningLesson> = listOf(
        LearningLesson(
            id = "lesson_neuro",
            title = "Command Center: Brain Anatomy",
            subtitle = "Understand how the cerebrum, cerebellum, and brainstem coordinate thought, movement, and survival.",
            level = "Beginner",
            durationMinutes = 6,
            systemId = OrganSystemId.NERVOUS,
            overview = "The central nervous system processes sensory input, coordinates precise movement, and sustains automatic life functions without conscious effort.",
            steps = listOf(
                LessonStep(
                    title = "1. Identifying the Cerebrum",
                    identificationTip = "Look at the uppermost folded hemispheres filling the cranial vault. The left and right halves are divided by the longitudinal fissure.",
                    functionSummary = "Handles conscious perception, reasoning, speech, memory, and voluntary muscle initiation.",
                    clinicalNote = "Because motor pathways cross in the brainstem, damage to one cerebral hemisphere affects movement on the opposite side of the body.",
                    organId = "cerebrum",
                    systemId = OrganSystemId.NERVOUS
                ),
                LessonStep(
                    title = "2. Locating the Cerebellum",
                    identificationTip = "Rotate to the rear (Posterior) view and look directly beneath the back of the cerebrum.",
                    functionSummary = "Refines balance, posture, and smooth timing so movements aren't jerky or uncoordinated.",
                    clinicalNote = "Cerebellar injury causes ataxia—difficulty walking straight or touching a target smoothly.",
                    organId = "cerebellum",
                    systemId = OrganSystemId.NERVOUS
                ),
                LessonStep(
                    title = "3. Tracing the Brainstem",
                    identificationTip = "Examine the midline stalk descending from the base of the brain toward the spinal column.",
                    functionSummary = "Houses involuntary pacemakers for breathing, heart rate, blood pressure, and swallowing reflexes.",
                    clinicalNote = "Clinicians test pupil light reflexes and gag reflexes to rapidly evaluate brainstem integrity.",
                    organId = "brainstem",
                    systemId = OrganSystemId.NERVOUS
                )
            )
        ),
        LearningLesson(
            id = "lesson_cardio",
            title = "The Dual Pump: Heart & Aorta",
            subtitle = "Trace blood flow through all four cardiac chambers and into the systemic arterial trunk.",
            level = "Beginner",
            durationMinutes = 8,
            systemId = OrganSystemId.CARDIOVASCULAR,
            overview = "The heart operates as two synchronized pumps side by side: the right side sends venous blood to the lungs, and the left side drives oxygenated blood to the entire body.",
            steps = listOf(
                LessonStep(
                    title = "1. Right Atrium — Venous Reception",
                    identificationTip = "Find the upper-right chamber (viewer's left in anatomical front view) where deoxygenated blood enters.",
                    functionSummary = "Collects low-oxygen blood from the body and initiates each heartbeat at the SA node.",
                    clinicalNote = "Disorganized electrical firing in the atria produces atrial fibrillation.",
                    organId = "right_atrium",
                    systemId = OrganSystemId.CARDIOVASCULAR
                ),
                LessonStep(
                    title = "2. Right Ventricle — Pulmonary Drive",
                    identificationTip = "Located anteriorly below the right atrium, forming the lower-right heart border.",
                    functionSummary = "Pumps blood at gentle pressure (~25 mmHg) into the lungs so fragile capillaries aren't damaged.",
                    clinicalNote = "Chronic lung disease strains this chamber, leading to right ventricular enlargement.",
                    organId = "right_ventricle",
                    systemId = OrganSystemId.CARDIOVASCULAR
                ),
                LessonStep(
                    title = "3. Left Atrium & Left Ventricle — Systemic Power",
                    identificationTip = "Inspect the thick-walled left side pointing downward and left toward the cardiac apex.",
                    functionSummary = "The left atrium receives oxygen-rich blood from the lungs, and the muscular left ventricle ejects it at high pressure.",
                    clinicalNote = "Untreated high blood pressure forces the left ventricle to thicken over time (hypertrophy).",
                    organId = "left_ventricle",
                    systemId = OrganSystemId.CARDIOVASCULAR
                ),
                LessonStep(
                    title = "4. Aortic Arch — Great Distribution Trunk",
                    identificationTip = "Follow the prominent red curved vessel arching above the heart.",
                    functionSummary = "Its elastic wall stretches on every beat and recoils between beats to keep blood flowing smoothly.",
                    clinicalNote = "Weakening of the aortic wall can create an aneurysm requiring careful blood pressure control.",
                    organId = "aorta",
                    systemId = OrganSystemId.CARDIOVASCULAR
                )
            )
        ),
        LearningLesson(
            id = "lesson_resp",
            title = "Airway to Alveoli: Respiration",
            subtitle = "Follow inspired oxygen down the trachea, bronchi, and into the asymmetrical right and left lungs.",
            level = "Beginner",
            durationMinutes = 6,
            systemId = OrganSystemId.RESPIRATORY,
            overview = "Every cell relies on oxygen for aerobic ATP generation. The respiratory system moves air down a reinforced airway tree into microscopic gas-exchange sacs.",
            steps = listOf(
                LessonStep(
                    title = "1. Trachea — Reinforced Windpipe",
                    identificationTip = "Spot the vertical midline tube descending from the neck with visible C-shaped cartilage rings.",
                    functionSummary = "Keeps the airway open under negative chest suction while cilia sweep dust upward.",
                    clinicalNote = "The open back of the C-rings lets swallowed food slide down the esophagus behind it.",
                    organId = "trachea",
                    systemId = OrganSystemId.RESPIRATORY
                ),
                LessonStep(
                    title = "2. Mainstem Bronchi — The Fork",
                    identificationTip = "Look where the trachea splits into left and right branches at the upper chest.",
                    functionSummary = "Channels air into each lung and adjusts airflow resistance via smooth muscle.",
                    clinicalNote = "Bronchial smooth muscle constriction is the hallmark of an asthma attack.",
                    organId = "bronchi",
                    systemId = OrganSystemId.RESPIRATORY
                ),
                LessonStep(
                    title = "3. Right vs. Left Lung Asymmetry",
                    identificationTip = "Compare both lungs: the right has 3 lobes, while the left has 2 lobes and curves around the heart.",
                    functionSummary = "Transfers O2 into hemoglobin and expels CO2 to keep blood pH balanced.",
                    clinicalNote = "Fluid or infection filling lung alveoli appears white on chest X-rays (pneumonia).",
                    organId = "right_lung",
                    systemId = OrganSystemId.RESPIRATORY
                )
            )
        ),
        LearningLesson(
            id = "lesson_digest",
            title = "Metabolic Pipeline: Digestion & Filtration",
            subtitle = "Explore how the stomach, liver, pancreas, intestines, and kidneys process nutrients and clear waste.",
            level = "Intermediate",
            durationMinutes = 8,
            systemId = OrganSystemId.DIGESTIVE,
            overview = "Digestion breaks food into molecular building blocks, the liver processes absorbed nutrients, and the kidneys filter metabolic wastes from blood.",
            steps = listOf(
                LessonStep(
                    title = "1. Stomach — Acidic Churning",
                    identificationTip = "Find the J-shaped pouch tucked under the left side of the ribcage.",
                    functionSummary = "Produces acid and pepsin to break down proteins and sterilize ingested food.",
                    clinicalNote = "A thick bicarbonate mucus barrier protects the stomach wall from its own strong acid.",
                    organId = "stomach",
                    systemId = OrganSystemId.DIGESTIVE
                ),
                LessonStep(
                    title = "2. Liver & Gallbladder — Chemical Hub",
                    identificationTip = "Locate the large reddish-brown wedge occupying the upper-right abdomen, with the green gallbladder beneath it.",
                    functionSummary = "Makes bile for fat digestion, stores glycogen, and detoxifies portal blood.",
                    clinicalNote = "Gallstones can block bile flow and cause sharp right-upper-quadrant pain after fatty meals.",
                    organId = "liver",
                    systemId = OrganSystemId.DIGESTIVE
                ),
                LessonStep(
                    title = "3. Pancreas & Small Intestine",
                    identificationTip = "Look centrally behind the stomach for the pancreas and the tightly coiled central small intestine.",
                    functionSummary = "Pancreatic enzymes break down carbs, fats, and proteins while intestinal villi absorb nutrients into blood.",
                    clinicalNote = "The pancreas also regulates blood sugar via insulin and glucagon.",
                    organId = "pancreas",
                    systemId = OrganSystemId.DIGESTIVE
                ),
                LessonStep(
                    title = "4. Kidneys — Blood Purification",
                    identificationTip = "Rotate to the Back view to see the paired bean-shaped kidneys nestled against the lower back.",
                    functionSummary = "Filter 180 liters of blood plasma daily to balance water, salts, and blood pressure.",
                    clinicalNote = "Staying hydrated reduces the risk of mineral crystals forming painful kidney stones.",
                    organId = "left_kidney",
                    systemId = OrganSystemId.URINARY
                )
            )
        )
    )
}
