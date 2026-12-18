package com.example.data

import com.example.model.BodyRegion
import com.example.model.OrganCategory
import com.example.model.OrganInfo
import com.example.model.OrganSystemId
import com.example.model.Vec3

object OrgansData {
    val allOrgans: List<OrganInfo> = listOf(
        // ==================== BRAIN ====================
        OrganInfo(
            id = "cerebrum",
            name = "Cerebrum",
            latinName = "Telencephalon",
            category = OrganCategory.BRAIN,
            region = BodyRegion.HEAD_NECK,
            systems = listOf(OrganSystemId.NERVOUS, OrganSystemId.ENDOCRINE),
            description = "The largest and uppermost region of the human brain, divided into left and right cerebral hemispheres connected by the corpus callosum. Its deeply folded outer gray matter (cerebral cortex) forms gyri and sulci that dramatically expand cortical surface area.",
            location = "Superior cranial cavity, resting above the tentorium cerebelli and brainstem.",
            mainFunctions = listOf(
                "Executive cognition, reasoning, language comprehension, and working memory",
                "Voluntary motor initiation via the primary motor cortex (precentral gyrus)",
                "Conscious processing of somatosensory, visual, auditory, and olfactory signals",
                "Emotional regulation and memory consolidation across limbic circuits"
            ),
            importantStructures = listOf(
                "Frontal, Parietal, Temporal & Occipital Lobes",
                "Corpus Callosum (interhemispheric commissure)",
                "Basal Ganglia & Hippocampus",
                "Primary Motor & Somatosensory Cortices"
            ),
            clinicalRelevance = "Middle cerebral artery (MCA) stroke causes contralateral hemiparesis and aphasia (dominant hemisphere); degeneration of cortical and hippocampal neurons leads to Alzheimer's disease.",
            interestingFacts = listOf(
                "Accounts for ~85% of total brain mass (~1,200 g) and consumes ~20% of resting body oxygen.",
                "Contains roughly 16 billion cortical neurons forming trillions of synaptic connections."
            ),
            colorRgb = Triple(0.92f, 0.72f, 0.62f),
            glossiness = 0.55f,
            focusTarget = Vec3(0f, 1.44f, 0.02f),
            focusDistance = 0.85f,
            assetRelativePath = "models/brain/cerebrum.glb"
        ),
        OrganInfo(
            id = "cerebellum",
            name = "Cerebellum",
            latinName = "Cerebellum ('Little Brain')",
            category = OrganCategory.BRAIN,
            region = BodyRegion.HEAD_NECK,
            systems = listOf(OrganSystemId.NERVOUS),
            description = "A densely foliated, two-hemisphere structure tucked beneath the occipital lobes. Despite comprising only ~10% of brain volume, its tightly packed Purkinje and granule cells contain over half of all neurons in the central nervous system.",
            location = "Posterior cranial fossa, dorsal to the pons and medulla, inferior to the occipital lobe.",
            mainFunctions = listOf(
                "Fine-tuning motor coordination, timing, and smooth muscle synergy",
                "Maintaining posture, equilibrium, and vestibulo-ocular balance",
                "Motor learning and procedural skill adaptation (e.g., playing instruments or sports)"
            ),
            importantStructures = listOf(
                "Cerebellar Vermis (midline coordination)",
                "Lateral Cerebellar Hemispheres",
                "Arbor Vitae (white matter branching tree)",
                "Superior, Middle & Inferior Cerebellar Peduncles"
            ),
            clinicalRelevance = "Cerebellar lesions produce ipsilateral ataxia, intention tremor, dysmetria (overshooting targets), and nystagmus; highly sensitive to acute alcohol toxicity.",
            interestingFacts = listOf(
                "Holds ~69 billion neurons—more than the rest of the brain combined.",
                "Unlike the cerebrum, each cerebellar hemisphere controls the ipsilateral (same) side of the body."
            ),
            colorRgb = Triple(0.84f, 0.60f, 0.50f),
            glossiness = 0.45f,
            focusTarget = Vec3(0f, 1.32f, -0.10f),
            focusDistance = 0.75f,
            assetRelativePath = "models/brain/cerebellum.glb"
        ),
        OrganInfo(
            id = "brainstem",
            name = "Brainstem",
            latinName = "Truncus Encephali",
            category = OrganCategory.BRAIN,
            region = BodyRegion.HEAD_NECK,
            systems = listOf(OrganSystemId.NERVOUS, OrganSystemId.RESPIRATORY, OrganSystemId.CARDIOVASCULAR),
            description = "The vital stalk-like conduit connecting the cerebral hemispheres and diencephalon to the spinal cord. Composed of the midbrain, pons, and medulla oblongata, it houses cranial nerve nuclei and autonomic life-support centers.",
            location = "Ventral posterior cranial fossa, passing through the foramen magnum into the cervical spine.",
            mainFunctions = listOf(
                "Autonomic pacemaker control of breathing rhythm, heart rate, and blood pressure",
                "Origin and relay of cranial nerves III through XII for facial, ocular, and swallowing control",
                "Conduit for all ascending sensory and descending corticospinal motor tracts",
                "Regulation of sleep-wake arousal via the Reticular Activating System (RAS)"
            ),
            importantStructures = listOf(
                "Midbrain (Mesencephalon — tectum & cerebral peduncles)",
                "Pons (pneumotaxic center & pontine nuclei)",
                "Medulla Oblongata (cardiorespiratory centers & pyramids)"
            ),
            clinicalRelevance = "Even small brainstem strokes or uncal herniation compressing the medulla can be rapidly fatal due to respiratory arrest; clinically evaluated using cranial nerve reflexes.",
            interestingFacts = listOf(
                "The medullary pyramids are where ~90% of voluntary motor fibers decussate (cross sides).",
                "Evolutionarily the oldest part of the human brain, regulating vital functions without conscious thought."
            ),
            colorRgb = Triple(0.92f, 0.84f, 0.62f),
            glossiness = 0.45f,
            focusTarget = Vec3(0f, 1.28f, -0.02f),
            focusDistance = 0.75f,
            assetRelativePath = "models/brain/brainstem.glb"
        ),

        // ==================== HEART ====================
        OrganInfo(
            id = "right_atrium",
            name = "Right Atrium",
            latinName = "Atrium Dextrum",
            category = OrganCategory.HEART,
            region = BodyRegion.THORAX,
            systems = listOf(OrganSystemId.CARDIOVASCULAR),
            description = "The upper-right receiving chamber of the heart with thin muscular walls (~2 mm). It collects systemic venous blood low in oxygen and delivers it across the tricuspid valve into the right ventricle.",
            location = "Right superior aspect of the heart within the middle mediastinum, posterior to the sternum.",
            mainFunctions = listOf(
                "Receives deoxygenated venous return from the Superior Vena Cava, Inferior Vena Cava, and Coronary Sinus",
                "Houses the Sinoatrial (SA) node—the heart's natural electrical pacemaker",
                "Contracts during late diastole ('atrial kick') to top off right ventricular filling"
            ),
            importantStructures = listOf(
                "Sinoatrial (SA) Node & Atrioventricular (AV) Node",
                "Pectinate Muscles & Crista Terminalis",
                "Fossa Ovalis (remnant of fetal foramen ovale)",
                "Tricuspid Valve Orifice"
            ),
            clinicalRelevance = "Atrial fibrillation or SA node dysfunction originates here, causing irregular heart rhythms and risking thrombus formation in the atrial appendages.",
            interestingFacts = listOf(
                "Generates electrical impulses ~60–100 times per minute at rest without external nerve input.",
                "Secretes Atrial Natriuretic Peptide (ANP) when stretched by high blood volume to promote sodium excretion."
            ),
            colorRgb = Triple(0.72f, 0.30f, 0.34f),
            glossiness = 0.72f,
            focusTarget = Vec3(-0.07f, 0.62f, 0.08f),
            focusDistance = 0.80f,
            assetRelativePath = "models/heart/right_atrium.glb"
        ),
        OrganInfo(
            id = "left_atrium",
            name = "Left Atrium",
            latinName = "Atrium Sinistrum",
            category = OrganCategory.HEART,
            region = BodyRegion.THORAX,
            systems = listOf(OrganSystemId.CARDIOVASCULAR),
            description = "The posterior-superior receiving chamber of the heart that collects freshly oxygenated blood returning from both lungs via four pulmonary veins and directs it through the mitral (bicuspid) valve.",
            location = "Most posterior chamber of the heart, lying directly anterior to the esophagus and tracheal bifurcation.",
            mainFunctions = listOf(
                "Receives oxygenated blood from four pulmonary veins (two left, two right)",
                "Acts as a low-pressure reservoir and conduit into the left ventricle during diastole",
                "Provides ~20% of final left ventricular preload via atrial contraction"
            ),
            importantStructures = listOf(
                "Four Pulmonary Vein Ostia",
                "Left Atrial Appendage (Auricle)",
                "Interatrial Septum",
                "Mitral (Bicuspid) Valve Ring"
            ),
            clinicalRelevance = "Left atrial enlargement from mitral stenosis can compress the adjacent esophagus (dysphagia); the left atrial appendage is the most common site for clots in atrial fibrillation.",
            interestingFacts = listOf(
                "Has slightly thicker walls (~3 mm) than the right atrium to handle higher left-sided pressures.",
                "Normally receives ~5 liters of oxygenated blood every minute at rest."
            ),
            colorRgb = Triple(0.84f, 0.32f, 0.34f),
            glossiness = 0.72f,
            focusTarget = Vec3(0.06f, 0.62f, 0.04f),
            focusDistance = 0.80f,
            assetRelativePath = "models/heart/left_atrium.glb"
        ),
        OrganInfo(
            id = "right_ventricle",
            name = "Right Ventricle",
            latinName = "Ventriculus Dexter",
            category = OrganCategory.HEART,
            region = BodyRegion.THORAX,
            systems = listOf(OrganSystemId.CARDIOVASCULAR),
            description = "A crescent-shaped, thin-walled (~4–5 mm) anterior pumping chamber tailored for the low-resistance pulmonary circuit. It propels deoxygenated blood upward through the pulmonary valve into the pulmonary trunk.",
            location = "Anterior-inferior right aspect of the heart, forming most of the heart's sternocostal surface.",
            mainFunctions = listOf(
                "Pumps deoxygenated blood into the pulmonary arteries for alveolar oxygenation",
                "Operates at low systolic pressures (~25 mmHg) to protect delicate pulmonary capillaries",
                "Coordinates contraction via the right bundle branch and Purkinje network"
            ),
            importantStructures = listOf(
                "Trabeculae Carneae & Moderator Band (Septomarginal Trabecula)",
                "Tricuspid Valve Papillary Muscles & Chordae Tendineae",
                "Conus Arteriosus (Infundibulum) & Pulmonary Semilunar Valve"
            ),
            clinicalRelevance = "Chronic lung disease (COPD) or pulmonary embolism raises pulmonary pressure, leading to right ventricular hypertrophy and right-sided heart failure (cor pulmonale).",
            interestingFacts = listOf(
                "Because pulmonary resistance is ~1/6th of systemic resistance, its wall is only one-third as thick as the left ventricle.",
                "Contains the unique moderator band that carries conduction fibers directly to the anterior papillary muscle."
            ),
            colorRgb = Triple(0.76f, 0.28f, 0.30f),
            glossiness = 0.74f,
            focusTarget = Vec3(-0.04f, 0.50f, 0.11f),
            focusDistance = 0.80f,
            assetRelativePath = "models/heart/right_ventricle.glb"
        ),
        OrganInfo(
            id = "left_ventricle",
            name = "Left Ventricle",
            latinName = "Ventriculus Sinister",
            category = OrganCategory.HEART,
            region = BodyRegion.THORAX,
            systems = listOf(OrganSystemId.CARDIOVASCULAR),
            description = "The conical, thick-walled (~12–15 mm) powerhouse chamber forming the cardiac apex. Its spirally arranged myocardium generates high systemic pressure (~120 mmHg) to perfuse the entire body.",
            location = "Inferior-left region of the heart, pointing toward the 5th left intercostal space at the midclavicular line.",
            mainFunctions = listOf(
                "Ejects oxygenated blood across the aortic valve into the ascending aorta",
                "Maintains systemic arterial pressure to perfuse brain, kidneys, and skeletal muscles",
                "Delivers ~70 mL stroke volume per beat at rest (ejection fraction 55–70%)"
            ),
            importantStructures = listOf(
                "Thick Circular Myocardium & Interventricular Septum",
                "Anterior & Posterior Papillary Muscles",
                "Aortic Semilunar Valve & Left Ventricular Outflow Tract"
            ),
            clinicalRelevance = "Most frequent site of life-threatening myocardial infarction (LAD occlusion) and hypertensive remodeling; left ventricular failure causes pulmonary edema.",
            interestingFacts = listOf(
                "Generates enough pressure to lift a column of blood roughly 1.5 meters high.",
                "Contracts with a wringing, torsional motion—like wringing out a wet towel—to maximize ejection efficiency."
            ),
            colorRgb = Triple(0.82f, 0.24f, 0.26f),
            glossiness = 0.75f,
            focusTarget = Vec3(0.05f, 0.49f, 0.09f),
            focusDistance = 0.80f,
            assetRelativePath = "models/heart/left_ventricle.glb"
        ),
        OrganInfo(
            id = "aorta",
            name = "Aorta",
            latinName = "Aorta",
            category = OrganCategory.HEART,
            region = BodyRegion.THORAX,
            systems = listOf(OrganSystemId.CARDIOVASCULAR),
            description = "The largest elastic artery in the human body (~2.5–3 cm diameter). Originating at the left ventricle, it curves superiorly and posteriorly as the aortic arch before descending through the thorax and abdomen.",
            location = "Originates at the base of the heart, arches over the left pulmonary artery, and descends anterior to the vertebral column.",
            mainFunctions = listOf(
                "Conducts high-pressure oxygenated blood from the left ventricle to every systemic branch",
                "Elastic recoil (Windkessel effect) sustains diastolic blood flow and coronary perfusion",
                "Gives rise to coronary, carotid, subclavian, celiac, mesenteric, and renal arteries"
            ),
            importantStructures = listOf(
                "Ascending Aorta & Coronary Ostia",
                "Aortic Arch (Brachiocephalic, Left Common Carotid & Left Subclavian trunks)",
                "Descending Thoracic & Abdominal Aorta"
            ),
            clinicalRelevance = "Hypertension or connective tissue disorders (Marfan syndrome) predispose the aorta to aortic dissection—a surgical emergency—or abdominal aortic aneurysm (AAA).",
            interestingFacts = listOf(
                "Contains dense elastin lamellae in its tunica media that expand by ~10% with every heartbeat.",
                "Blood leaves the aortic root at peak velocities exceeding 1 meter per second."
            ),
            colorRgb = Triple(0.88f, 0.14f, 0.18f),
            glossiness = 0.68f,
            focusTarget = Vec3(0.01f, 0.69f, 0.06f),
            focusDistance = 0.90f,
            assetRelativePath = "models/heart/aorta.glb"
        ),

        // ==================== VASCULAR, NERVES & LYMPHATICS ====================
        OrganInfo(
            id = "arterial_tree",
            name = "Systemic Arterial Network",
            latinName = "Systema Arteriale",
            category = OrganCategory.VASCULAR,
            region = BodyRegion.THORAX,
            systems = listOf(OrganSystemId.CARDIOVASCULAR),
            description = "The high-pressure oxygenated arterial tree branching from the aortic arch into the carotid arteries (head & neck), subclavian/axillary/brachial/radial/ulnar arteries (upper limbs), and iliac/femoral arteries (pelvis & lower limbs).",
            location = "Distributes throughout the neck, upper extremities, thorax, abdomen, and lower extremities.",
            mainFunctions = listOf(
                "Delivers oxygen-rich blood under pulsatile pressure (~120/80 mmHg) to all tissues",
                "Regulates regional organ perfusion via arteriolar smooth muscle tone",
                "Supplies cerebral circulation through internal carotid and vertebral arteries"
            ),
            importantStructures = listOf(
                "Common & Internal Carotid Arteries",
                "Subclavian, Axillary & Brachial Arteries",
                "Radial & Ulnar Arteries (forearm & palmar arch)",
                "Common Iliac & Femoral Arteries"
            ),
            clinicalRelevance = "Atherosclerosis narrows carotid or coronary lumens causing stroke or ischemia; radial and brachial arteries are primary clinical pulse and blood-pressure measurement sites.",
            interestingFacts = listOf(
                "If laid end to end, all arteries, veins, and capillaries in an adult span nearly 100,000 kilometers.",
                "Arterial walls contain thick elastic and smooth muscle layers to withstand systolic pressure surges."
            ),
            colorRgb = Triple(0.90f, 0.10f, 0.15f),
            glossiness = 0.65f,
            focusTarget = Vec3(0f, 0.52f, 0.04f),
            focusDistance = 2.0f,
            assetRelativePath = "models/vascular/arterial_tree.glb"
        ),
        OrganInfo(
            id = "venous_tree",
            name = "Systemic Venous Network",
            latinName = "Systema Venosum",
            category = OrganCategory.VASCULAR,
            region = BodyRegion.THORAX,
            systems = listOf(OrganSystemId.CARDIOVASCULAR),
            description = "The low-pressure capacitance vascular return network draining deoxygenated blood from the brain (internal jugular veins), arms (subclavian, cephalic, basilic, brachial veins), and lower body (femoral, iliac, and inferior vena cava) back into the right atrium.",
            location = "Courses alongside major arteries throughout the neck, limbs, thorax, and retroperitoneum.",
            mainFunctions = listOf(
                "Returns venous blood to the right atrium against gravity using one-way venous valves",
                "Acts as the body's primary blood volume reservoir (~64% of total blood volume)",
                "Channels nutrient-rich GI blood through the hepatic portal system to the liver"
            ),
            importantStructures = listOf(
                "Superior & Inferior Vena Cava (SVC / IVC)",
                "Internal Jugular & Brachiocephalic Veins",
                "Subclavian, Cephalic, Basilic & Brachial Veins",
                "Common Iliac & Femoral Veins"
            ),
            clinicalRelevance = "Venous stasis in deep leg veins can cause Deep Vein Thrombosis (DVT), risking life-threatening pulmonary embolism; antecubital veins are standard sites for venipuncture.",
            interestingFacts = listOf(
                "Deep limb veins rely on rhythmic squeezing by surrounding skeletal muscles during walking to push blood upward.",
                "At rest, veins hold nearly two-thirds of your entire circulating blood volume."
            ),
            colorRgb = Triple(0.14f, 0.36f, 0.85f),
            glossiness = 0.60f,
            focusTarget = Vec3(0f, 0.52f, 0.02f),
            focusDistance = 2.0f,
            assetRelativePath = "models/vascular/venous_tree.glb"
        ),
        OrganInfo(
            id = "peripheral_nerves",
            name = "Spinal Cord & Peripheral Nerves",
            latinName = "Systema Nervosum Periphericum",
            category = OrganCategory.BRAIN,
            region = BodyRegion.UPPER_LIMBS,
            systems = listOf(OrganSystemId.NERVOUS),
            description = "The branching somatic and autonomic nerve cables emerging from the spinal cord: cervical and brachial plexuses innervating the shoulders and arms (radial, median, ulnar nerves), thoracic intercostal nerves, and lumbosacral/sciatic nerves descending into the legs.",
            location = "Emerges from the intervertebral foramina of the cervical, thoracic, and lumbar spine into the trunk and limbs.",
            mainFunctions = listOf(
                "Transmits motor action potentials to skeletal muscle fibers at up to 120 m/s",
                "Carries cutaneous touch, temperature, pain, and joint proprioception back to the spinal cord",
                "Mediates rapid spinal reflex arcs before conscious cortical awareness"
            ),
            importantStructures = listOf(
                "Cervical & Brachial Plexus (C5–T1)",
                "Median, Ulnar & Radial Nerves of the Upper Limb",
                "Thoracic Intercostal Nerves",
                "Femoral & Sciatic Nerves of the Lower Limb"
            ),
            clinicalRelevance = "Median nerve entrapment at the wrist causes carpal tunnel syndrome; brachial plexus traction injuries cause Erb's palsy; L4–S1 root compression produces sciatica.",
            interestingFacts = listOf(
                "The sciatic nerve is the longest and widest single nerve in the body, nearly the thickness of a thumb at its origin.",
                "Myelin sheaths formed by Schwann cells enable saltatory conduction, accelerating signals over 50-fold."
            ),
            colorRgb = Triple(0.76f, 0.92f, 0.25f),
            glossiness = 0.50f,
            focusTarget = Vec3(0f, 0.55f, 0.0f),
            focusDistance = 2.1f,
            assetRelativePath = "models/brain/peripheral_nerves.glb"
        ),
        OrganInfo(
            id = "lymphatic_system",
            name = "Lymphatic Vessels & Nodes",
            latinName = "Systema Lymphaticum",
            category = OrganCategory.VASCULAR,
            region = BodyRegion.THORAX,
            systems = listOf(OrganSystemId.CARDIOVASCULAR),
            description = "A delicate network of valved lymphatic capillaries, collecting vessels, lymph nodes (cervical, axillary, mediastinal, inguinal), and the thoracic duct that drains interstitial fluid and orchestrates immune surveillance.",
            location = "Distributed along the neck, axillae, mediastinum, thoracic duct anterior to the spine, and groin.",
            mainFunctions = listOf(
                "Recovers ~3–4 liters/day of leaked capillary plasma proteins back into venous blood",
                "Filters pathogens and malignant cells through lymphocyte-rich lymph nodes",
                "Absorbs dietary long-chain triglycerides via intestinal lacteals into the thoracic duct"
            ),
            importantStructures = listOf(
                "Thoracic Duct & Cisterna Chyli",
                "Cervical & Supraclavicular Lymph Nodes",
                "Axillary & Mediastinal Lymph Node Chains"
            ),
            clinicalRelevance = "Infection or metastasis causes palpable lymphadenopathy; surgical removal of axillary nodes can impair drainage resulting in lymphedema.",
            interestingFacts = listOf(
                "The thoracic duct empties nearly all body lymph into the left venous angle (junction of left internal jugular and subclavian veins).",
                "Unlike blood circulation, lymph has no central heart pump and moves via smooth-muscle peristalsis and breathing pressure."
            ),
            colorRgb = Triple(0.24f, 0.85f, 0.36f),
            glossiness = 0.55f,
            focusTarget = Vec3(0f, 0.68f, 0.02f),
            focusDistance = 1.65f,
            assetRelativePath = "models/vascular/lymphatic_system.glb"
        ),

        // ==================== RESPIRATORY ====================
        OrganInfo(
            id = "right_lung",
            name = "Right Lung",
            latinName = "Pulmo Dexter",
            category = OrganCategory.RESPIRATORY,
            region = BodyRegion.THORAX,
            systems = listOf(OrganSystemId.RESPIRATORY),
            description = "The larger, broader, and heavier of the two spongy pleural organs, divided by horizontal and oblique fissures into three distinct lobes (superior, middle, and inferior).",
            location = "Right hemithorax, enclosed by the ribcage and resting above the right dome of the diaphragm and liver.",
            mainFunctions = listOf(
                "Facilitates diffusive exchange of inhaled O2 into pulmonary capillary hemoglobin",
                "Eliminates metabolic CO2 to regulate arterial blood pH",
                "Produces pulmonary surfactant via Type II pneumocytes to prevent alveolar collapse",
                "Converts angiotensin I to angiotensin II via pulmonary endothelial ACE"
            ),
            importantStructures = listOf(
                "Superior, Middle & Inferior Lobes",
                "Oblique & Horizontal Fissures",
                "Pulmonary Hilum (bronchus, pulmonary artery & veins)",
                "Visceral Pleura & Alveolar-Capillary Membrane"
            ),
            clinicalRelevance = "Because the right main bronchus is wider and more vertical, aspirated foreign bodies most commonly lodge in the right lower or middle lobe.",
            interestingFacts = listOf(
                "Slightly shorter than the left lung because the liver pushes the right hemidiaphragm upward.",
                "Combined surface area of both lungs' alveoli is ~70 m²—roughly half a tennis court."
            ),
            colorRgb = Triple(0.86f, 0.50f, 0.56f),
            glossiness = 0.42f,
            focusTarget = Vec3(-0.18f, 0.62f, 0.02f),
            focusDistance = 1.15f,
            assetRelativePath = "models/respiratory/right_lung.glb"
        ),
        OrganInfo(
            id = "left_lung",
            name = "Left Lung",
            latinName = "Pulmo Sinister",
            category = OrganCategory.RESPIRATORY,
            region = BodyRegion.THORAX,
            systems = listOf(OrganSystemId.RESPIRATORY),
            description = "Slightly narrower than the right lung to accommodate the heart's apex, the left lung consists of two lobes (superior and inferior) separated by the oblique fissure and features a distinctive cardiac notch.",
            location = "Left hemithorax, lateral to the pericardial sac and superior to the left hemidiaphragm.",
            mainFunctions = listOf(
                "Oxygenates venous blood arriving from the left pulmonary artery",
                "Clears carbon dioxide during passive and active expiration",
                "Filters micro-emboli and hosts alveolar macrophages for innate airway defense"
            ),
            importantStructures = listOf(
                "Superior & Inferior Lobes",
                "Oblique Fissure & Lingula (tongue-like projection)",
                "Cardiac Notch",
                "Bronchopulmonary Segments (8–10 functional units)"
            ),
            clinicalRelevance = "Tall, thin young adults can develop spontaneous pneumothorax from apical bleb rupture; left lower lobe pneumonia can mimic pericardial or upper abdominal pain.",
            interestingFacts = listOf(
                "Healthy lungs are the only human organs capable of floating in water due to residual alveolar air.",
                "You take roughly 20,000 breaths per day, moving ~10,000 liters of air."
            ),
            colorRgb = Triple(0.88f, 0.52f, 0.58f),
            glossiness = 0.42f,
            focusTarget = Vec3(0.18f, 0.62f, 0.02f),
            focusDistance = 1.15f,
            assetRelativePath = "models/respiratory/left_lung.glb"
        ),
        OrganInfo(
            id = "trachea",
            name = "Trachea",
            latinName = "Trachea (Windpipe)",
            category = OrganCategory.RESPIRATORY,
            region = BodyRegion.HEAD_NECK,
            systems = listOf(OrganSystemId.RESPIRATORY),
            description = "A flexible, 10–12 cm fibrocartilaginous tube reinforced by 16–20 C-shaped hyaline cartilage rings that prevent airway collapse during negative-pressure inspiration.",
            location = "Midline anterior neck and superior mediastinum, descending from the cricoid cartilage (C6) to the carina (T4–T5), anterior to the esophagus.",
            mainFunctions = listOf(
                "Conducts warmed, humidified air between the larynx and mainstem bronchi",
                "Mucociliary escalator traps inhaled dust and pathogens and sweeps mucus upward",
                "Trachealis smooth muscle modulates airway diameter during coughing"
            ),
            importantStructures = listOf(
                "C-shaped Hyaline Cartilage Rings",
                "Posterior Fibromuscular Membrane (Trachealis Muscle)",
                "Pseudostratified Ciliated Columnar Epithelium",
                "Carina (sensitive ridge at bifurcation)"
            ),
            clinicalRelevance = "Emergency cricothyrotomy or tracheostomy establishes an airway below vocal cord obstruction; the carina triggers a violent cough reflex upon foreign-body contact.",
            interestingFacts = listOf(
                "The C-rings are open posteriorly so the adjacent esophagus can expand freely while swallowing food.",
                "Cilia beat ~1,000 times per minute to clear mucus at ~1–2 cm/min."
            ),
            colorRgb = Triple(0.80f, 0.84f, 0.88f),
            glossiness = 0.35f,
            focusTarget = Vec3(0f, 0.86f, 0.03f),
            focusDistance = 0.95f,
            assetRelativePath = "models/respiratory/trachea.glb"
        ),
        OrganInfo(
            id = "bronchi",
            name = "Bronchi",
            latinName = "Bronchi Principales",
            category = OrganCategory.RESPIRATORY,
            region = BodyRegion.THORAX,
            systems = listOf(OrganSystemId.RESPIRATORY),
            description = "The dichotomous branching airway tree beginning at the tracheal carina. Primary (main) bronchi enter each lung hilum and divide into lobar, segmental, and subsegmental bronchi.",
            location = "Bifurcates at thoracic vertebra T4–T5 into the right and left lung hila.",
            mainFunctions = listOf(
                "Distributes inspired air evenly across all bronchopulmonary segments",
                "Smooth muscle bands regulate regional airflow resistance (bronchodilation vs. bronchoconstriction)",
                "Continues mucociliary clearance and immunological IgA secretion"
            ),
            importantStructures = listOf(
                "Right Main Bronchus (wider, shorter, more vertical)",
                "Left Main Bronchus (longer, more horizontal under aortic arch)",
                "Lobar (Secondary) & Segmental (Tertiary) Bronchi"
            ),
            clinicalRelevance = "Bronchial smooth muscle hyperreactivity and mucosal edema cause asthma; chronic inflammation and excess mucus define chronic bronchitis.",
            interestingFacts = listOf(
                "The airway tree branches roughly 23 generations from trachea to alveolar sacs.",
                "Bronchodilator inhalers target beta-2 adrenergic receptors directly on bronchial smooth muscle."
            ),
            colorRgb = Triple(0.76f, 0.80f, 0.85f),
            glossiness = 0.35f,
            focusTarget = Vec3(0f, 0.68f, 0.02f),
            focusDistance = 1.0f,
            assetRelativePath = "models/respiratory/bronchi.glb"
        ),

        // ==================== DIGESTIVE ====================
        OrganInfo(
            id = "parotid_salivary_glands",
            name = "Salivary Glands",
            latinName = "Glandulae Salivariae",
            category = OrganCategory.DIGESTIVE,
            region = BodyRegion.HEAD_NECK,
            systems = listOf(OrganSystemId.DIGESTIVE),
            description = "Paired exocrine glands (parotid, submandibular, and sublingual) situated around the mandible and upper neck that initiate chemical digestion and oral lubrication.",
            location = "Anterior-inferior to the ear (parotid) and beneath the floor of the mandible (submandibular/sublingual).",
            mainFunctions = listOf(
                "Secretes salivary amylase (ptyalin) to begin starch breakdown in the mouth",
                "Produces mucin and bicarbonate to lubricate food boluses and buffer oral pH",
                "Releases lysozyme and secretory IgA for mucosal antimicrobial protection"
            ),
            importantStructures = listOf(
                "Right & Left Parotid Glands (Stensen's Duct)",
                "Submandibular Glands (Wharton's Duct)",
                "Sublingual Glands"
            ),
            clinicalRelevance = "Viral parotitis (mumps) causes painful cheek swelling; calculi (sialolithiasis) frequently obstruct the submandibular duct.",
            interestingFacts = listOf(
                "Human salivary glands produce ~1 to 1.5 liters of saliva every single day.",
                "The facial nerve (CN VII) courses directly through the parotid gland without innervating it."
            ),
            colorRgb = Triple(0.90f, 0.44f, 0.50f),
            glossiness = 0.55f,
            focusTarget = Vec3(0f, 1.18f, 0.06f),
            focusDistance = 0.85f,
            assetRelativePath = "models/digestive/salivary_glands.glb"
        ),
        OrganInfo(
            id = "liver",
            name = "Liver",
            latinName = "Hepar",
            category = OrganCategory.DIGESTIVE,
            region = BodyRegion.ABDOMEN,
            systems = listOf(OrganSystemId.DIGESTIVE, OrganSystemId.ENDOCRINE),
            description = "The body's largest internal solid organ and metabolic gland (~1.4–1.6 kg). Divided anatomically into a large right lobe and smaller left lobe by the falciform ligament, its hexagonal hepatic lobules receive dual blood supply from the hepatic artery and portal vein.",
            location = "Right upper quadrant (RUQ) of the abdomen, immediately beneath the diaphragm and partially shielded by the lower right ribs.",
            mainFunctions = listOf(
                "Produces bile salts to emulsify dietary lipids in the duodenum",
                "Regulates blood glucose via glycogenesis, glycogenolysis, and gluconeogenesis",
                "Synthesizes plasma proteins (albumin, clotting factors, lipoproteins)",
                "Detoxifies drugs, alcohol, and ammonia (urea cycle) via hepatocyte enzymes"
            ),
            importantStructures = listOf(
                "Right, Left, Caudate & Quadrate Lobes",
                "Falciform Ligament & Porta Hepatis",
                "Hepatic Lobules & Portal Triads (artery, portal vein, bile duct)"
            ),
            clinicalRelevance = "Chronic alcohol use, viral hepatitis, or metabolic dysfunction causes steatosis and cirrhosis (portal hypertension); evaluated via AST/ALT/bilirubin panels.",
            interestingFacts = listOf(
                "The only visceral human organ capable of complete functional regeneration from as little as 25–30% of its original tissue.",
                "Performs over 500 distinct biochemical functions simultaneously."
            ),
            colorRgb = Triple(0.56f, 0.14f, 0.15f),
            glossiness = 0.86f,
            focusTarget = Vec3(-0.12f, 0.28f, 0.07f),
            focusDistance = 1.05f,
            assetRelativePath = "models/digestive/liver.glb"
        ),
        OrganInfo(
            id = "stomach",
            name = "Stomach",
            latinName = "Gaster / Ventriculus",
            category = OrganCategory.DIGESTIVE,
            region = BodyRegion.ABDOMEN,
            systems = listOf(OrganSystemId.DIGESTIVE),
            description = "A J-shaped, muscular, expandable dilation of the gastrointestinal tract with three smooth muscle layers (longitudinal, circular, oblique) and deep mucosal folds (rugae) that flatten as the organ distends.",
            location = "Left upper quadrant (epigastric and left hypochondriac regions), between the esophagus and duodenum.",
            mainFunctions = listOf(
                "Mechanically churns ingested food into semi-liquid chyme",
                "Secretes hydrochloric acid (pH ~1.5–2.0) to denature proteins and kill pathogens",
                "Releases pepsinogen (protein digestion) and intrinsic factor (essential for Vitamin B12 absorption)"
            ),
            importantStructures = listOf(
                "Cardia, Fundus, Body & Pyloric Antrum",
                "Greater & Lesser Curvatures",
                "Gastric Rugae & Pyloric Sphincter"
            ),
            clinicalRelevance = "Helicobacter pylori infection or NSAID overuse erodes the mucosal barrier causing peptic ulcers; hiatal hernia occurs when the fundus protrudes through the diaphragm.",
            interestingFacts = listOf(
                "Can expand from ~50 mL when empty to hold 1.5–2 liters after a large meal.",
                "Replaces its surface mucous epithelial cells every 3–5 days to prevent digesting itself."
            ),
            colorRgb = Triple(0.86f, 0.48f, 0.46f),
            glossiness = 0.65f,
            focusTarget = Vec3(0.14f, 0.24f, 0.07f),
            focusDistance = 0.95f,
            assetRelativePath = "models/digestive/stomach.glb"
        ),
        OrganInfo(
            id = "pancreas",
            name = "Pancreas",
            latinName = "Pancreas",
            category = OrganCategory.DIGESTIVE,
            region = BodyRegion.ABDOMEN,
            systems = listOf(OrganSystemId.DIGESTIVE, OrganSystemId.ENDOCRINE),
            description = "A dual-function retroperitoneal organ (~15 cm long) nestled inside the C-loop of the duodenum and extending horizontally toward the splenic hilum. Combines exocrine acinar glands (98%) with endocrine Islets of Langerhans (2%).",
            location = "Posterior to the stomach in the upper retroperitoneum at L1–L2, spanning from duodenum to spleen.",
            mainFunctions = listOf(
                "Exocrine: secretes bicarbonate-rich juice containing amylase, lipase, and trypsinogen into the duodenum",
                "Endocrine: beta cells release insulin (lowers blood glucose) and alpha cells release glucagon (raises blood glucose)",
                "Neutralizes acidic gastric chyme to protect the duodenal mucosa"
            ),
            importantStructures = listOf(
                "Head, Uncinate Process, Neck, Body & Tail",
                "Main Pancreatic Duct (Wirsung) & Hepatopancreatic Ampulla",
                "Acinar Cells & Islets of Langerhans"
            ),
            clinicalRelevance = "Autoimmune beta-cell destruction causes Type 1 diabetes; gallstones or alcohol trigger acute pancreatitis (autodigestion); pancreatic head tumors often cause painless obstructive jaundice.",
            interestingFacts = listOf(
                "Produces ~1.5 liters of enzyme-rich pancreatic juice every day.",
                "Inactive zymogens (like trypsinogen) only activate inside the intestine so the pancreas doesn't digest itself."
            ),
            colorRgb = Triple(0.92f, 0.76f, 0.42f),
            glossiness = 0.50f,
            focusTarget = Vec3(0.03f, 0.14f, 0.01f),
            focusDistance = 0.90f,
            assetRelativePath = "models/digestive/pancreas.glb"
        ),
        OrganInfo(
            id = "small_intestine",
            name = "Small Intestine",
            latinName = "Intestinum Tenue",
            category = OrganCategory.DIGESTIVE,
            region = BodyRegion.ABDOMEN,
            systems = listOf(OrganSystemId.DIGESTIVE),
            description = "A coiled, ~6-meter tubular organ specialized for enzymatic digestion and nutrient absorption. Its inner mucosa is amplified ~600-fold by circular folds (plicae circulares), finger-like villi, and microscopic brush-border microvilli.",
            location = "Central and lower abdominal cavity, framed peripherally by the large intestine and suspended by the mesentery.",
            mainFunctions = listOf(
                "Completes chemical digestion of carbohydrates, proteins, and fats",
                "Absorbs ~90% of all dietary nutrients, vitamins, iron, and ~7 liters of daily fluid",
                "Secretes incretin hormones (GLP-1, CCK, secretin) to coordinate digestion"
            ),
            importantStructures = listOf(
                "Duodenum (C-shaped chemical mixing zone)",
                "Jejunum (primary nutrient absorption site)",
                "Ileum (Vitamin B12 & bile salt reabsorption; Peyer's patches)",
                "Intestinal Villi & Lacteals"
            ),
            clinicalRelevance = "Gluten triggers villous atrophy in celiac disease; Crohn's disease commonly targets the terminal ileum; adhesions can cause small bowel obstruction.",
            interestingFacts = listOf(
                "Unfolded, its microvilli-lined absorptive surface area exceeds ~30–200 m².",
                "Takes roughly 3–5 hours for chyme to traverse its full length via peristalsis and segmentation."
            ),
            colorRgb = Triple(0.88f, 0.55f, 0.58f),
            glossiness = 0.72f,
            focusTarget = Vec3(0f, -0.06f, 0.07f),
            focusDistance = 1.1f,
            assetRelativePath = "models/digestive/small_intestine.glb"
        ),
        OrganInfo(
            id = "large_intestine",
            name = "Large Intestine",
            latinName = "Intestinum Crassum",
            category = OrganCategory.DIGESTIVE,
            region = BodyRegion.ABDOMEN,
            systems = listOf(OrganSystemId.DIGESTIVE),
            description = "A wider (~6 cm diameter, ~1.5 m long) segmented frame bordering the small intestine. Characterized externally by longitudinal muscle bands (taeniae coli), sacculations (haustra), and fat tags (epiploic appendages).",
            location = "Curves from the right iliac fossa (cecum) upward, across the upper abdomen, downward on the left, and into the pelvic sigmoid/rectum.",
            mainFunctions = listOf(
                "Reabsorbs remaining water and electrolytes (~1.5 L/day) to form solid stool",
                "Hosts trillions of mutualistic gut microbiota synthesizing Vitamin K and B-vitamins",
                "Ferments indigestible dietary fiber into short-chain fatty acids (butyrate)",
                "Stores and expels fecal matter via controlled defecation reflexes"
            ),
            importantStructures = listOf(
                "Cecum & Vermiform Appendix",
                "Ascending, Transverse, Descending & Sigmoid Colon",
                "Haustra, Taeniae Coli & Rectum"
            ),
            clinicalRelevance = "Acute appendicitis presents with periumbilical pain migrating to McBurney's point; screening colonoscopy detects precancerous polyps early.",
            interestingFacts = listOf(
                "Houses roughly 38 trillion microbial cells—comparable to the total number of human cells in the body.",
                "The appendix is now recognized as a 'safe house' reservoir for beneficial gut bacteria."
            ),
            colorRgb = Triple(0.80f, 0.45f, 0.48f),
            glossiness = 0.68f,
            focusTarget = Vec3(0f, -0.04f, 0.06f),
            focusDistance = 1.2f,
            assetRelativePath = "models/digestive/large_intestine.glb"
        ),

        // ==================== URINARY ====================
        OrganInfo(
            id = "right_kidney",
            name = "Right Kidney",
            latinName = "Ren Dexter",
            category = OrganCategory.URINARY,
            region = BodyRegion.ABDOMEN,
            systems = listOf(OrganSystemId.URINARY, OrganSystemId.ENDOCRINE),
            description = "A bean-shaped retroperitoneal filtration organ (~11 cm long) containing ~1 million microscopic nephrons. Slightly lower than the left kidney due to the large overlying right lobe of the liver.",
            location = "Right posterior abdominal wall (retroperitoneum) at vertebral levels T12–L3, inferior to the liver.",
            mainFunctions = listOf(
                "Filters ~180 L/day of blood plasma across glomerular capillaries to excrete urea and creatinine",
                "Regulates extracellular fluid volume, Na+/K+ balance, and systemic acid-base pH",
                "Secretes renin (blood pressure control) and erythropoietin (stimulates RBC production)",
                "Activates Vitamin D (calcitriol) for calcium absorption"
            ),
            importantStructures = listOf(
                "Renal Cortex & Medullary Pyramids",
                "Nephrons (Glomerulus, Loop of Henle, Collecting Duct)",
                "Renal Pelvis, Major/Minor Calyces & Hilum"
            ),
            clinicalRelevance = "Kidney stones (nephrolithiasis) cause severe flank pain radiating to the groin; diabetic nephropathy and hypertension are leading causes of chronic kidney disease.",
            interestingFacts = listOf(
                "Both kidneys combined receive ~20–25% of total cardiac output (~1.1 L/min) despite representing <1% of body mass.",
                "Reabsorbs over 99% of filtered water, excreting only ~1.5 L/day as urine."
            ),
            colorRgb = Triple(0.68f, 0.24f, 0.20f),
            glossiness = 0.72f,
            focusTarget = Vec3(-0.14f, 0.08f, -0.08f),
            focusDistance = 0.90f,
            assetRelativePath = "models/urinary/right_kidney.glb"
        ),
        OrganInfo(
            id = "left_kidney",
            name = "Left Kidney",
            latinName = "Ren Sinister",
            category = OrganCategory.URINARY,
            region = BodyRegion.ABDOMEN,
            systems = listOf(OrganSystemId.URINARY, OrganSystemId.ENDOCRINE),
            description = "Paired bean-shaped retroperitoneal organ positioned slightly higher (T11–L3) and slightly longer than the right kidney. Its longer left renal vein crosses anterior to the aorta to drain into the IVC.",
            location = "Left retroperitoneal space, posterior to the spleen, stomach, and pancreatic tail.",
            mainFunctions = listOf(
                "Removes nitrogenous metabolic wastes and water-soluble toxins from blood",
                "Maintains osmolarity via countercurrent multiplication in the Loop of Henle",
                "Produces erythropoietin (EPO) in response to systemic hypoxia"
            ),
            importantStructures = listOf(
                "Fibrous Renal Capsule & Cortex",
                "Renal Columns & Medullary Pyramids",
                "Left Renal Artery, Longer Left Renal Vein & Ureter"
            ),
            clinicalRelevance = "Because of its longer renal vein and anatomical position, the left kidney is frequently preferred for living-donor kidney transplantation; Nutcracker syndrome involves compression of the left renal vein.",
            interestingFacts = listOf(
                "A single healthy kidney can compensate for a lost partner by undergoing hypertrophy to handle 75–80% of normal total filtration.",
                "Each nephron is ~3–5 cm long—meaning your kidneys contain nearly 80 km of microscopic tubules."
            ),
            colorRgb = Triple(0.70f, 0.26f, 0.22f),
            glossiness = 0.72f,
            focusTarget = Vec3(0.14f, 0.11f, -0.08f),
            focusDistance = 0.90f,
            assetRelativePath = "models/urinary/left_kidney.glb"
        ),
        OrganInfo(
            id = "urinary_bladder",
            name = "Urinary Bladder",
            latinName = "Vesica Urinaria",
            category = OrganCategory.URINARY,
            region = BodyRegion.PELVIS,
            systems = listOf(OrganSystemId.URINARY, OrganSystemId.REPRODUCTIVE),
            description = "A hollow, collapsible muscular sac lined by specialized stretchy transitional epithelium (urothelium) and powered by the smooth detrusor muscle.",
            location = "Anterior true pelvis, immediately posterior to the pubic symphysis.",
            mainFunctions = listOf(
                "Temporarily stores urine delivered continuously by both ureters via peristalsis",
                "Prevents vesicoureteral reflux via oblique ureteral entry through the detrusor wall",
                "Contracts coordinately with urethral sphincter relaxation during micturition"
            ),
            importantStructures = listOf(
                "Detrusor Smooth Muscle & Urothelium",
                "Trigone (smooth triangular base between ureteric and urethral orifices)",
                "Internal (involuntary) & External (voluntary) Urethral Sphincters"
            ),
            clinicalRelevance = "Stretch receptors trigger urgency around 250–400 mL; urinary tract infections (cystitis) and bladder outlet obstruction (e.g., from BPH) are common clinical presentations.",
            interestingFacts = listOf(
                "Transitional epithelium cells slide over one another like accordion pleats as the bladder expands to hold 500+ mL.",
                "Urine normally remains sterile until it reaches the distal urethra."
            ),
            colorRgb = Triple(0.88f, 0.60f, 0.34f),
            glossiness = 0.55f,
            focusTarget = Vec3(0f, -0.34f, 0.07f),
            focusDistance = 0.85f,
            assetRelativePath = "models/urinary/urinary_bladder.glb"
        ),

        // ==================== OTHER ORGANS ====================
        OrganInfo(
            id = "spleen",
            name = "Spleen",
            latinName = "Splen / Lien",
            category = OrganCategory.OTHER,
            region = BodyRegion.ABDOMEN,
            systems = listOf(OrganSystemId.CARDIOVASCULAR),
            description = "The largest secondary lymphoid organ (~12 cm long, ~150 g), composed of vascular red pulp (blood filtration) and immunological white pulp (lymphocyte activation).",
            location = "Left upper quadrant (left hypochondrium), tucked deep beneath ribs 9–11 lateral to the stomach and superior to the left kidney.",
            mainFunctions = listOf(
                "Filters senescent or misshapen red blood cells and recycles iron via macrophages",
                "Mounts rapid humoral and cell-mediated immune responses against encapsulated blood-borne bacteria",
                "Stores a reserve pool of platelets (~30% of total body platelets)"
            ),
            importantStructures = listOf(
                "Red Pulp (Sinusoids & Billroth Cords)",
                "White Pulp (Periarteriolar Lymphoid Sheaths & Follicles)",
                "Splenic Hilum & Fibrous Capsule"
            ),
            clinicalRelevance = "Blunt trauma to the left lower ribs (ribs 9–11) can lacerate the fragile splenic capsule causing life-threatening hemoperitoneum; splenomegaly occurs in mononucleosis and portal hypertension.",
            interestingFacts = listOf(
                "Patients without a functioning spleen (asplenia) require specific vaccines against encapsulated bacteria like Streptococcus pneumoniae.",
                "In early fetal life, the spleen serves as a major site of red blood cell production."
            ),
            colorRgb = Triple(0.55f, 0.18f, 0.36f),
            glossiness = 0.72f,
            focusTarget = Vec3(0.24f, 0.25f, -0.04f),
            focusDistance = 0.85f,
            assetRelativePath = "models/other/spleen.glb"
        ),
        OrganInfo(
            id = "thyroid_gland",
            name = "Thyroid Gland",
            latinName = "Glandula Thyroidea",
            category = OrganCategory.OTHER,
            region = BodyRegion.HEAD_NECK,
            systems = listOf(OrganSystemId.ENDOCRINE),
            description = "A butterfly-shaped, highly vascular endocrine gland consisting of left and right lateral lobes joined across the midline by a narrow isthmus.",
            location = "Anterior lower neck, wrapping anterolaterally around the upper trachea (rings 2–4) just below the larynx.",
            mainFunctions = listOf(
                "Synthesizes and secretes Thyroxine (T4) and Triiodothyronine (T3) to set whole-body basal metabolic rate",
                "Regulates heart rate, thermogenesis, protein synthesis, and fetal neurodevelopment",
                "Parafollicular C-cells secrete calcitonin to help lower elevated serum calcium"
            ),
            importantStructures = listOf(
                "Right & Left Lateral Lobes",
                "Thyroid Isthmus",
                "Thyroid Follicles (Colloid-filled spheres)",
                "Embedded Posterior Parathyroid Glands (4)"
            ),
            clinicalRelevance = "Iodine deficiency or autoimmune disease causes hypothyroidism (Hashimoto's) or hyperthyroidism (Graves' disease) and visible enlargement known as a goiter.",
            interestingFacts = listOf(
                "The only human tissue capable of absorbing and concentrating dietary iodine.",
                "Despite weighing only ~20–25 grams, it has one of the highest blood flow rates per gram of any organ."
            ),
            colorRgb = Triple(0.84f, 0.34f, 0.48f),
            glossiness = 0.58f,
            focusTarget = Vec3(0f, 0.94f, 0.06f),
            focusDistance = 0.75f,
            assetRelativePath = "models/other/thyroid_gland.glb"
        ),
        OrganInfo(
            id = "gallbladder",
            name = "Gallbladder",
            latinName = "Vesica Biliaris",
            category = OrganCategory.OTHER,
            region = BodyRegion.ABDOMEN,
            systems = listOf(OrganSystemId.DIGESTIVE),
            description = "A pear-shaped, thin-walled fibromuscular sac (~8 cm long) tucked into a shallow fossa on the visceral underside of the right hepatic lobe.",
            location = "Inferior surface of the right liver lobe, with its rounded fundus projecting slightly below the inferior costal margin.",
            mainFunctions = listOf(
                "Stores and concentrates hepatic bile 5- to 10-fold by actively absorbing water and electrolytes",
                "Contracts forcefully in response to Cholecystokinin (CCK) when dietary fats enter the duodenum",
                "Delivers concentrated bile down the cystic and common bile ducts to aid micelle fat digestion"
            ),
            importantStructures = listOf(
                "Fundus, Body & Neck",
                "Cystic Duct & Spiral Valves of Heister",
                "Common Bile Duct Junction"
            ),
            clinicalRelevance = "Supersaturated cholesterol or bilirubin forms gallstones (cholelithiasis), causing biliary colic or acute cholecystitis (positive Murphy's sign on RUQ palpation).",
            interestingFacts = listOf(
                "Holds ~30–50 mL of concentrated emerald-green bile.",
                "Humans can live a normal life after cholecystectomy because bile flows directly from the liver to the duodenum."
            ),
            colorRgb = Triple(0.16f, 0.68f, 0.36f),
            glossiness = 0.75f,
            focusTarget = Vec3(-0.14f, 0.17f, 0.10f),
            focusDistance = 0.75f,
            assetRelativePath = "models/other/gallbladder.glb"
        ),

        // ==================== FULL SKELETAL SYSTEM ====================
        OrganInfo(
            id = "skull",
            name = "Cranium & Mandible",
            latinName = "Cranium",
            category = OrganCategory.SKELETAL,
            region = BodyRegion.HEAD_NECK,
            systems = listOf(OrganSystemId.SKELETAL, OrganSystemId.NERVOUS),
            description = "A rigid bony vault composed of 22 fused and articulated bones (8 cranial, 14 facial) forming a protective helmet around the brain, orbits, nasal cavity, and mandible.",
            location = "Superior apex of the axial skeleton.",
            mainFunctions = listOf(
                "Shields the cerebrum, cerebellum, brainstem, and cranial nerves from impact",
                "Houses orbital, nasal, and auditory sensory capsules",
                "Articulates via the temporomandibular joint (TMJ) for mastication and speech"
            ),
            importantStructures = listOf(
                "Frontal, Parietal, Temporal & Occipital Bones",
                "Zygomatic Arches & Orbital Rims",
                "Maxilla & Mandible"
            ),
            clinicalRelevance = "Basilar skull fractures can cause CSF rhinorrhea; pterion trauma risks lacerating the middle meningeal artery (epidural hematoma).",
            interestingFacts = listOf(
                "Newborn skulls have flexible fontanelles ('soft spots') allowing brain volume to triple during infancy.",
                "The mandible is the only freely movable bone of the skull."
            ),
            colorRgb = Triple(0.90f, 0.87f, 0.78f),
            glossiness = 0.25f,
            focusTarget = Vec3(0f, 1.38f, 0.02f),
            focusDistance = 1.0f,
            assetRelativePath = "models/skeletal/skull.glb",
            isBodyOverlay = true
        ),
        OrganInfo(
            id = "clavicle_scapula",
            name = "Clavicles & Scapulae",
            latinName = "Cingulum Pectorale",
            category = OrganCategory.SKELETAL,
            region = BodyRegion.THORAX,
            systems = listOf(OrganSystemId.SKELETAL),
            description = "The pectoral (shoulder) girdle uniting the upper limbs to the axial sternum. S-shaped clavicles act as horizontal struts while triangular scapulae glide across the posterior ribcage to form the glenoid socket.",
            location = "Superior anterior and posterior thorax bridging the sternal manubrium to the humeral heads.",
            mainFunctions = listOf(
                "Suspends the upper extremities away from the ribcage for 360-degree shoulder mobility",
                "Transmits impact forces from the arm to the axial sternum",
                "Shields the underlying subclavian vessels and brachial plexus cords"
            ),
            importantStructures = listOf(
                "Right & Left S-shaped Clavicles",
                "Scapular Spine, Acromion & Coracoid Process",
                "Glenoid Cavity (shoulder joint socket)"
            ),
            clinicalRelevance = "The clavicle is the most frequently fractured bone in the human body; mid-shaft fractures risk injuring the subclavian artery or brachial plexus.",
            interestingFacts = listOf(
                "The clavicle is the first bone to begin ossifying in the fetus (week 5) and the last to finish fusing (around age 25).",
                "The sternoclavicular joint is the sole bony attachment connecting the entire arm skeleton to the trunk."
            ),
            colorRgb = Triple(0.91f, 0.88f, 0.80f),
            glossiness = 0.25f,
            focusTarget = Vec3(0f, 0.88f, 0.02f),
            focusDistance = 1.25f,
            assetRelativePath = "models/skeletal/clavicle_scapula.glb",
            isBodyOverlay = true
        ),
        OrganInfo(
            id = "ribcage",
            name = "Thoracic Ribcage & Sternum",
            latinName = "Cavea Thoracis",
            category = OrganCategory.SKELETAL,
            region = BodyRegion.THORAX,
            systems = listOf(OrganSystemId.SKELETAL, OrganSystemId.RESPIRATORY),
            description = "An osteocartilaginous cage made of 12 pairs of curved ribs, hyaline costal cartilages, and the midline sternum (manubrium, body, xiphoid process) protecting the heart, lungs, and upper liver.",
            location = "Thoracic trunk, wrapping around the heart, lungs, and superior abdominal viscera.",
            mainFunctions = listOf(
                "Protects the heart, great vessels, lungs, liver, and spleen",
                "Expands upward and outward ('bucket-handle' and 'pump-handle' motion) during inhalation",
                "Provides attachment sites for intercostal and pectoral muscles"
            ),
            importantStructures = listOf(
                "True Ribs (1–7), False Ribs (8–10) & Floating Ribs (11–12)",
                "Manubrium, Sternal Angle of Louis & Body of Sternum",
                "Costal Cartilage Bridges"
            ),
            clinicalRelevance = "Multiple adjacent rib fractures cause flail chest (paradoxical breathing); sternal bone marrow aspiration is sometimes used in hematology.",
            interestingFacts = listOf(
                "The sternal angle (T4–T5 level) is the key surface landmark marking the tracheal carina and aortic arch.",
                "Ribs remain slightly flexible throughout life thanks to hyaline costal cartilage."
            ),
            colorRgb = Triple(0.89f, 0.86f, 0.77f),
            glossiness = 0.26f,
            focusTarget = Vec3(0f, 0.58f, 0.02f),
            focusDistance = 1.50f,
            assetRelativePath = "models/skeletal/ribcage.glb",
            isBodyOverlay = true
        ),
        OrganInfo(
            id = "spine",
            name = "Vertebral Column",
            latinName = "Columna Vertebralis",
            category = OrganCategory.SKELETAL,
            region = BodyRegion.THORAX,
            systems = listOf(OrganSystemId.SKELETAL, OrganSystemId.NERVOUS),
            description = "A flexible, S-curved axial pillar of 33 vertebrae (7 cervical, 12 thoracic, 5 lumbar, 5 fused sacral, 4 fused coccygeal) cushioned by fibrocartilaginous intervertebral discs.",
            location = "Posterior midline axis running from the skull base to the pelvis.",
            mainFunctions = listOf(
                "Transmits upper-body weight to the pelvic girdle and lower limbs",
                "Encloses and shields the spinal cord and exiting nerve roots inside the vertebral canal",
                "Permits flexion, extension, lateral bending, and axial rotation"
            ),
            importantStructures = listOf(
                "Cervical, Thoracic & Lumbar Vertebrae",
                "Intervertebral Discs (Nucleus Pulposus & Annulus Fibrosus)",
                "Spinous & Transverse Processes"
            ),
            clinicalRelevance = "Disc herniation (commonly L4–L5 or L5–S1) compresses spinal nerve roots causing sciatica; abnormal lateral curvature is scoliosis.",
            interestingFacts = listOf(
                "Intervertebral discs compress slightly under gravity during the day, making you ~1–2 cm taller in the morning.",
                "The first two cervical vertebrae (Atlas & Axis) uniquely allow nodding and head shaking."
            ),
            colorRgb = Triple(0.87f, 0.84f, 0.75f),
            glossiness = 0.25f,
            focusTarget = Vec3(0f, 0.35f, -0.10f),
            focusDistance = 1.85f,
            assetRelativePath = "models/skeletal/spine.glb",
            isBodyOverlay = true
        ),
        OrganInfo(
            id = "upper_limb_bones",
            name = "Upper Limb Bones",
            latinName = "Ossa Membri Superioris",
            category = OrganCategory.SKELETAL,
            region = BodyRegion.UPPER_LIMBS,
            systems = listOf(OrganSystemId.SKELETAL),
            description = "The paired appendicular bones of the arms and hands: each humerus articulates proximally with the scapular glenoid and distally with the parallel radius and ulna, terminating in the carpals, metacarpals, and phalanges.",
            location = "Bilateral upper extremities extending from the shoulder joint to the fingertips.",
            mainFunctions = listOf(
                "Provides multi-axis lever arms for reaching, lifting, and pronation/supination",
                "Protects adjacent brachial, radial, and ulnar neurovascular bundles",
                "Houses yellow and proximal red marrow"
            ),
            importantStructures = listOf(
                "Humerus (Head, Surgical Neck, Shaft & Condyles)",
                "Radius (lateral forearm) & Ulna (medial forearm / olecranon)",
                "Carpals, Metacarpals & Phalanges"
            ),
            clinicalRelevance = "Fall onto an outstretched hand (FOOSH) classically causes distal radius (Colles') or scaphoid fractures; surgical neck humeral fractures endanger the axillary nerve.",
            interestingFacts = listOf(
                "The radius rotates across the ulna during forearm pronation (turning palm down).",
                "Each hand contains 27 distinct bones enabling fine precision grip."
            ),
            colorRgb = Triple(0.90f, 0.87f, 0.79f),
            glossiness = 0.25f,
            focusTarget = Vec3(0f, 0.35f, 0f),
            focusDistance = 2.15f,
            assetRelativePath = "models/skeletal/upper_limb_bones.glb",
            isBodyOverlay = true
        ),
        OrganInfo(
            id = "pelvis",
            name = "Pelvic Girdle",
            latinName = "Cingulum Pelvicum",
            category = OrganCategory.SKELETAL,
            region = BodyRegion.PELVIS,
            systems = listOf(OrganSystemId.SKELETAL, OrganSystemId.REPRODUCTIVE, OrganSystemId.URINARY),
            description = "A sturdy basin-shaped ring formed by the right and left hip (coxal) bones—each a fusion of ilium, ischium, and pubis—joined posteriorly to the sacrum and anteriorly at the pubic symphysis.",
            location = "Inferior base of the trunk, linking the vertebral column to both femurs.",
            mainFunctions = listOf(
                "Transfers axial body weight onto the lower extremities during standing and walking",
                "Cradles and protects the urinary bladder, distal colon, and internal reproductive organs",
                "Provides high-leverage attachment for gluteal, abdominal, and thigh musculature"
            ),
            importantStructures = listOf(
                "Iliac Crests, Ischial Tuberosities & Pubic Symphysis",
                "Acetabulum (hip socket)",
                "Sacroiliac Joints & Pelvic Inlet"
            ),
            clinicalRelevance = "Pelvic ring fractures carry high risk of internal hemorrhage; sex-specific pelvic inlet geometry is adapted for childbirth in females.",
            interestingFacts = listOf(
                "The acetabulum is one of the deepest ball-and-socket joints in the body for maximal weight-bearing stability.",
                "Iliac crest bone marrow is a prime site for diagnostic bone marrow biopsies."
            ),
            colorRgb = Triple(0.89f, 0.86f, 0.78f),
            glossiness = 0.25f,
            focusTarget = Vec3(0f, -0.34f, 0f),
            focusDistance = 1.35f,
            assetRelativePath = "models/skeletal/pelvis.glb",
            isBodyOverlay = true
        ),
        OrganInfo(
            id = "lower_limb_bones",
            name = "Lower Limb Bones",
            latinName = "Ossa Membri Inferioris",
            category = OrganCategory.SKELETAL,
            region = BodyRegion.LOWER_LIMBS,
            systems = listOf(OrganSystemId.SKELETAL),
            description = "Heavy weight-bearing bones of the legs: the femur (longest and strongest human bone), patella, load-bearing tibia, slender lateral fibula, and tarsal/metatarsal foot arches.",
            location = "Bilateral lower extremities extending from the hip acetabulum to the plantar arches.",
            mainFunctions = listOf(
                "Supports full upright body weight against gravity during standing, walking, and running",
                "Acts as primary long-bone reservoir for adult marrow and mineral exchange",
                "Forms stable hinge and ball-and-socket joints at the hip, knee, and ankle"
            ),
            importantStructures = listOf(
                "Femur (Head, Neck, Greater Trochanter & Condyles)",
                "Patella (Kneecap sesamoid bone)",
                "Tibia (Shinbone) & Fibula",
                "Tarsals, Metatarsals & Foot Phalanges"
            ),
            clinicalRelevance = "Femoral neck fractures in osteoporotic elderly patients carry risk of avascular necrosis of the femoral head; tibial shaft fractures are the most common long-bone fracture.",
            interestingFacts = listOf(
                "A cubic inch of cortical femoral bone can withstand compression loads exceeding 8,000 kg.",
                "The patella increases quadriceps tendon leverage across the knee joint by ~30%."
            ),
            colorRgb = Triple(0.90f, 0.87f, 0.79f),
            glossiness = 0.25f,
            focusTarget = Vec3(0f, -0.85f, 0f),
            focusDistance = 2.15f,
            assetRelativePath = "models/skeletal/lower_limb_bones.glb",
            isBodyOverlay = true
        ),

        // ==================== MUSCULAR LANDMARKS ====================
        OrganInfo(
            id = "musculature_torso",
            name = "Thoracic & Core Musculature",
            latinName = "Musculi Thoracis et Abdominis",
            category = OrganCategory.MUSCULAR,
            region = BodyRegion.THORAX,
            systems = listOf(OrganSystemId.MUSCULAR, OrganSystemId.INTEGUMENTARY),
            description = "Layered skeletal muscle sheets including the pectoralis major, intercostals, rectus abdominis, obliques, and latissimus dorsi that drive arm adduction, forced respiration, and core stabilization.",
            location = "Surrounds the thoracic ribcage and anterolateral abdominal wall.",
            mainFunctions = listOf(
                "Stabilizes the spine and maintains intra-abdominal pressure",
                "Powers shoulder flexion/adduction and upper-body posture",
                "Protects abdominal viscera lacking a bony ribcage"
            ),
            importantStructures = listOf(
                "Pectoralis Major & Serratus Anterior",
                "Rectus Abdominis & Linea Alba",
                "External/Internal Obliques & Transversus Abdominis"
            ),
            clinicalRelevance = "Weakness along the linea alba or inguinal canal predisposes to abdominal hernias; pectoral tears occur during heavy eccentric bench pressing.",
            interestingFacts = listOf(
                "Tendinous intersections crossing the rectus abdominis create the characteristic 'six-pack' segmentation.",
                "Skeletal muscle fibers contain thousands of nuclei per cell."
            ),
            colorRgb = Triple(0.76f, 0.22f, 0.24f),
            glossiness = 0.38f,
            focusTarget = Vec3(0f, 0.42f, 0.05f),
            focusDistance = 1.9f,
            assetRelativePath = "models/muscular/torso_muscles.glb",
            isBodyOverlay = true
        ),
        OrganInfo(
            id = "musculature_limbs",
            name = "Appendicular Limb Musculature",
            latinName = "Musculi Membrorum",
            category = OrganCategory.MUSCULAR,
            region = BodyRegion.LOWER_LIMBS,
            systems = listOf(OrganSystemId.MUSCULAR, OrganSystemId.INTEGUMENTARY),
            description = "Antagonistic flexor and extensor muscle compartments across the upper and lower limbs—including deltoids, biceps/triceps, quadriceps femoris, hamstrings, and gastrocnemius.",
            location = "Covers the humerus, radius/ulna, femur, and tibia/fibula.",
            mainFunctions = listOf(
                "Generates precision manipulation in the upper limb and bipedal locomotion in the lower limb",
                "Compresses deep veins during walking to pump venous blood back to the heart",
                "Absorbs mechanical shock across shoulder, knee, and ankle joints"
            ),
            importantStructures = listOf(
                "Deltoid, Biceps Brachii & Triceps Brachii",
                "Quadriceps Femoris & Hamstring Group",
                "Gastrocnemius & Achilles Tendon"
            ),
            clinicalRelevance = "Compartment syndrome after limb trauma requires urgent fasciotomy to prevent ischemic muscle necrosis.",
            interestingFacts = listOf(
                "The quadriceps femoris is the heaviest single muscle group in the human body.",
                "The Achilles tendon can withstand tensile loads exceeding 10 times body weight during sprinting."
            ),
            colorRgb = Triple(0.72f, 0.20f, 0.22f),
            glossiness = 0.38f,
            focusTarget = Vec3(0f, -0.35f, 0f),
            focusDistance = 2.6f,
            assetRelativePath = "models/muscular/limb_muscles.glb",
            isBodyOverlay = true
        )
    )

    val coreOrgans: List<OrganInfo> = allOrgans.filter { !it.isBodyOverlay }

    fun findById(id: String): OrganInfo? = allOrgans.find { it.id == id }
}
