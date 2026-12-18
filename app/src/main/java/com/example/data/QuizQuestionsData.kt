package com.example.data

import com.example.model.DifficultyLevel
import com.example.model.OrganSystemId
import com.example.model.QuizQuestion

object QuizQuestionsData {
    val allQuestions: List<QuizQuestion> = listOf(
        // ==================== NERVOUS SYSTEM (5) ====================
        QuizQuestion(
            id = "q1",
            system = OrganSystemId.NERVOUS,
            difficulty = DifficultyLevel.BEGINNER,
            question = "Which brain structure is primarily responsible for balance, posture, and fine motor coordination?",
            options = listOf("Cerebellum", "Corpus callosum", "Hippocampus", "Pituitary gland"),
            correctIndex = 0,
            explanation = "The cerebellum sits beneath the occipital lobes and continuously compares intended motor commands with proprioceptive feedback to keep movement smooth and balanced.",
            relatedOrganId = "cerebellum"
        ),
        QuizQuestion(
            id = "q2",
            system = OrganSystemId.NERVOUS,
            difficulty = DifficultyLevel.BEGINNER,
            question = "Which region of the brain controls automatic vital functions such as breathing rhythm and heart rate?",
            options = listOf("Occipital lobe", "Brainstem (medulla & pons)", "Prefrontal cortex", "Amygdala"),
            correctIndex = 1,
            explanation = "The medulla oblongata and pons within the brainstem house the autonomic cardiorespiratory pacemaker centers.",
            relatedOrganId = "brainstem"
        ),
        QuizQuestion(
            id = "q3",
            system = OrganSystemId.NERVOUS,
            difficulty = DifficultyLevel.INTERMEDIATE,
            question = "What thick white-matter commissural tract connects the left and right cerebral hemispheres?",
            options = listOf("Fornix", "Corpus callosum", "Arbor vitae", "Internal capsule"),
            correctIndex = 1,
            explanation = "The corpus callosum contains over 200 million myelinated axons enabling rapid communication between both hemispheres of the cerebrum.",
            relatedOrganId = "cerebrum"
        ),
        QuizQuestion(
            id = "q4",
            system = OrganSystemId.NERVOUS,
            difficulty = DifficultyLevel.ADVANCED,
            question = "Approximately what percentage of resting body oxygen does the human brain consume?",
            options = listOf("2%", "8%", "20%", "45%"),
            correctIndex = 2,
            explanation = "Although it weighs only ~2% of body mass, the brain uses ~20% of resting oxygen and glucose to sustain continuous ion pumping.",
            relatedOrganId = "cerebrum"
        ),
        QuizQuestion(
            id = "q5",
            system = OrganSystemId.NERVOUS,
            difficulty = DifficultyLevel.INTERMEDIATE,
            question = "A lesion in the right cerebellar hemisphere typically produces ataxia on which side of the body?",
            options = listOf("Contralateral (left) side", "Ipsilateral (right) side", "Bilateral facial muscles only", "Lower extremities only"),
            correctIndex = 1,
            explanation = "Because cerebellar pathways cross twice (double decussation), cerebellar lesions manifest on the ipsilateral (same) side.",
            relatedOrganId = "cerebellum"
        ),

        // ==================== CARDIOVASCULAR SYSTEM (6) ====================
        QuizQuestion(
            id = "q6",
            system = OrganSystemId.CARDIOVASCULAR,
            difficulty = DifficultyLevel.BEGINNER,
            question = "Which heart chamber serves as the natural pacemaker site housing the Sinoatrial (SA) node?",
            options = listOf("Right atrium", "Left atrium", "Right ventricle", "Left ventricle"),
            correctIndex = 0,
            explanation = "The SA node is embedded in the superior wall of the right atrium near the superior vena cava entrance.",
            relatedOrganId = "right_atrium"
        ),
        QuizQuestion(
            id = "q7",
            system = OrganSystemId.CARDIOVASCULAR,
            difficulty = DifficultyLevel.BEGINNER,
            question = "Which heart chamber has the thickest muscular myocardium to pump blood through the entire systemic circulation?",
            options = listOf("Right atrium", "Right ventricle", "Left atrium", "Left ventricle"),
            correctIndex = 3,
            explanation = "The left ventricle has walls ~12–15 mm thick (three times thicker than the right ventricle) to generate ~120 mmHg systolic pressure.",
            relatedOrganId = "left_ventricle"
        ),
        QuizQuestion(
            id = "q8",
            system = OrganSystemId.CARDIOVASCULAR,
            difficulty = DifficultyLevel.INTERMEDIATE,
            question = "Which heart chamber directly receives oxygenated blood from the four pulmonary veins?",
            options = listOf("Right atrium", "Left atrium", "Right ventricle", "Left ventricle"),
            correctIndex = 1,
            explanation = "Oxygenated blood returns from the lungs via four pulmonary veins into the posterior left atrium.",
            relatedOrganId = "left_atrium"
        ),
        QuizQuestion(
            id = "q9",
            system = OrganSystemId.CARDIOVASCULAR,
            difficulty = DifficultyLevel.INTERMEDIATE,
            question = "What elastic property of the aorta helps sustain diastolic arterial blood flow between heartbeats?",
            options = listOf("Frank-Starling reflex", "Windkessel elastic recoil", "Bohr shift", "Baroreceptor adaptation"),
            correctIndex = 1,
            explanation = "The Windkessel effect describes how elastin in the aortic wall stretches during systole and recoils during diastole to smooth pulsatile flow.",
            relatedOrganId = "aorta"
        ),
        QuizQuestion(
            id = "q10",
            system = OrganSystemId.CARDIOVASCULAR,
            difficulty = DifficultyLevel.ADVANCED,
            question = "Which anatomical structure is unique to the right ventricle and carries Purkinje conduction fibers to the anterior papillary muscle?",
            options = listOf("Crista terminalis", "Fossa ovalis", "Moderator band", "Ligamentum arteriosum"),
            correctIndex = 2,
            explanation = "The septomarginal trabecula (moderator band) bridges the interventricular septum to the anterior papillary muscle of the right ventricle.",
            relatedOrganId = "right_ventricle"
        ),
        QuizQuestion(
            id = "q11",
            system = OrganSystemId.CARDIOVASCULAR,
            difficulty = DifficultyLevel.ADVANCED,
            question = "Which three major arteries arise directly from the human aortic arch in typical anatomy?",
            options = listOf(
                "Right subclavian, left carotid, celiac trunk",
                "Brachiocephalic trunk, left common carotid, left subclavian",
                "Right coronary, left coronary, internal thoracic",
                "Superior vena cava, pulmonary trunk, left carotid"
            ),
            correctIndex = 1,
            explanation = "From right to left, the aortic arch gives off the brachiocephalic trunk, left common carotid artery, and left subclavian artery.",
            relatedOrganId = "aorta"
        ),

        // ==================== RESPIRATORY SYSTEM (5) ====================
        QuizQuestion(
            id = "q12",
            system = OrganSystemId.RESPIRATORY,
            difficulty = DifficultyLevel.BEGINNER,
            question = "How many anatomical lobes are present in the right lung compared with the left lung?",
            options = listOf("Right: 2, Left: 3", "Right: 3, Left: 2", "Right: 3, Left: 3", "Right: 4, Left: 2"),
            correctIndex = 1,
            explanation = "The right lung has superior, middle, and inferior lobes; the left lung has superior and inferior lobes plus the cardiac notch.",
            relatedOrganId = "right_lung"
        ),
        QuizQuestion(
            id = "q13",
            system = OrganSystemId.RESPIRATORY,
            difficulty = DifficultyLevel.BEGINNER,
            question = "Why are the cartilage rings of the human trachea C-shaped rather than complete circles?",
            options = listOf(
                "To allow the posterior esophagus to expand when swallowing",
                "To allow vocal cord vibration",
                "To anchor the thyroid gland",
                "To increase airway resistance during exercise"
            ),
            correctIndex = 0,
            explanation = "The open posterior aspect of the tracheal C-rings contains flexible trachealis muscle, permitting the adjacent esophagus to bulge anteriorly during swallowing.",
            relatedOrganId = "trachea"
        ),
        QuizQuestion(
            id = "q14",
            system = OrganSystemId.RESPIRATORY,
            difficulty = DifficultyLevel.INTERMEDIATE,
            question = "If a small object is accidentally aspirated, which airway is it most likely to enter?",
            options = listOf("Left main bronchus", "Right main bronchus", "Lingular bronchus", "Superior laryngeal cleft"),
            correctIndex = 1,
            explanation = "The right main bronchus is wider, shorter, and more vertically aligned with the trachea than the left main bronchus.",
            relatedOrganId = "bronchi"
        ),
        QuizQuestion(
            id = "q15",
            system = OrganSystemId.RESPIRATORY,
            difficulty = DifficultyLevel.INTERMEDIATE,
            question = "Which thoracic landmark corresponds to the bifurcation of the trachea at the carina?",
            options = listOf("Cricoid cartilage (C6)", "Sternal angle of Louis (T4–T5)", "Xiphoid process (T9)", "12th thoracic vertebra"),
            correctIndex = 1,
            explanation = "At the sternal angle (T4–T5 vertebral level), the trachea divides at the carina into the right and left mainstem bronchi.",
            relatedOrganId = "trachea"
        ),
        QuizQuestion(
            id = "q16",
            system = OrganSystemId.RESPIRATORY,
            difficulty = DifficultyLevel.ADVANCED,
            question = "Which cells within the lung alveoli secrete pulmonary surfactant to reduce surface tension?",
            options = listOf("Goblet cells", "Type I pneumocytes", "Type II pneumocytes", "Club (Clara) cells"),
            correctIndex = 2,
            explanation = "Type II alveolar epithelial cells synthesize and secrete phospholipid-rich surfactant, preventing alveolar collapse (atelectasis).",
            relatedOrganId = "left_lung"
        ),

        // ==================== DIGESTIVE SYSTEM (6) ====================
        QuizQuestion(
            id = "q17",
            system = OrganSystemId.DIGESTIVE,
            difficulty = DifficultyLevel.BEGINNER,
            question = "Which organ is responsible for producing bile and detoxifying portal venous blood from the gut?",
            options = listOf("Pancreas", "Spleen", "Liver", "Stomach"),
            correctIndex = 2,
            explanation = "Hepatocytes in the liver synthesize bile salts, process nutrients via the hepatic portal vein, and metabolize drugs and toxins.",
            relatedOrganId = "liver"
        ),
        QuizQuestion(
            id = "q18",
            system = OrganSystemId.DIGESTIVE,
            difficulty = DifficultyLevel.BEGINNER,
            question = "Where does the majority (~90%) of nutrient absorption occur in the gastrointestinal tract?",
            options = listOf("Stomach", "Small intestine", "Ascending colon", "Esophagus"),
            correctIndex = 1,
            explanation = "The small intestine's plicae circulares, villi, and microvilli create an enormous absorptive surface area.",
            relatedOrganId = "small_intestine"
        ),
        QuizQuestion(
            id = "q19",
            system = OrganSystemId.DIGESTIVE,
            difficulty = DifficultyLevel.INTERMEDIATE,
            question = "Which gastric factor secreted by parietal cells is essential for Vitamin B12 absorption in the terminal ileum?",
            options = listOf("Pepsinogen", "Intrinsic factor", "Gastrin", "Trypsinogen"),
            correctIndex = 1,
            explanation = "Gastric parietal cells secrete both HCl and intrinsic factor; loss of intrinsic factor causes pernicious anemia.",
            relatedOrganId = "stomach"
        ),
        QuizQuestion(
            id = "q20",
            system = OrganSystemId.DIGESTIVE,
            difficulty = DifficultyLevel.INTERMEDIATE,
            question = "What hormone stimulates the gallbladder to contract and release concentrated bile after a fatty meal?",
            options = listOf("Insulin", "Cholecystokinin (CCK)", "Erythropoietin", "Aldosterone"),
            correctIndex = 1,
            explanation = "Duodenal I-cells release CCK in response to luminal fats and amino acids, triggering gallbladder contraction and sphincter of Oddi relaxation.",
            relatedOrganId = "gallbladder"
        ),
        QuizQuestion(
            id = "q21",
            system = OrganSystemId.DIGESTIVE,
            difficulty = DifficultyLevel.ADVANCED,
            question = "Which characteristic external features distinguish the large intestine from the small intestine?",
            options = listOf("Villi and Peyer's patches", "Haustra, taeniae coli, and epiploic appendages", "Plicae circulares and Brunner's glands", "Rugae and oblique smooth muscle"),
            correctIndex = 1,
            explanation = "Three longitudinal muscle ribbons (taeniae coli) bunch the colon wall into sacculated haustra lined with fat-filled epiploic appendages.",
            relatedOrganId = "large_intestine"
        ),
        QuizQuestion(
            id = "q22",
            system = OrganSystemId.DIGESTIVE,
            difficulty = DifficultyLevel.ADVANCED,
            question = "Which portion of the pancreas sits tucked within the C-shaped curve of the duodenum?",
            options = listOf("Tail", "Body", "Head & uncinate process", "Fundus"),
            correctIndex = 2,
            explanation = "The pancreatic head nestles tightly inside the C-loop of the duodenum while the tail reaches the splenic hilum.",
            relatedOrganId = "pancreas"
        ),

        // ==================== URINARY SYSTEM (4) ====================
        QuizQuestion(
            id = "q23",
            system = OrganSystemId.URINARY,
            difficulty = DifficultyLevel.BEGINNER,
            question = "Why is the right kidney normally positioned slightly lower than the left kidney?",
            options = listOf("Because of the heart's apex", "Because of the large right lobe of the liver", "Because of the spleen", "Because of the sigmoid colon"),
            correctIndex = 1,
            explanation = "The right hepatic lobe occupies substantial subdiaphragmatic space on the right side, displacing the right kidney downward.",
            relatedOrganId = "right_kidney"
        ),
        QuizQuestion(
            id = "q24",
            system = OrganSystemId.URINARY,
            difficulty = DifficultyLevel.INTERMEDIATE,
            question = "What specialized epithelial lining allows the urinary bladder to stretch dramatically without tearing?",
            options = listOf("Stratified squamous keratinized", "Transitional epithelium (urothelium)", "Simple ciliated columnar", "Pseudostratified epithelium"),
            correctIndex = 1,
            explanation = "Urothelium features dome-shaped umbrella cells that flatten and expand as bladder volume rises.",
            relatedOrganId = "urinary_bladder"
        ),
        QuizQuestion(
            id = "q25",
            system = OrganSystemId.URINARY,
            difficulty = DifficultyLevel.INTERMEDIATE,
            question = "Roughly what fraction of total resting cardiac output do both kidneys receive?",
            options = listOf("5%", "20–25%", "50%", "65%"),
            correctIndex = 1,
            explanation = "The kidneys receive ~1.1 L/min (20–25% of cardiac output) to sustain high glomerular filtration rates (~180 L/day).",
            relatedOrganId = "left_kidney"
        ),
        QuizQuestion(
            id = "q26",
            system = OrganSystemId.URINARY,
            difficulty = DifficultyLevel.ADVANCED,
            question = "Which hormone produced by renal peritubular cells stimulates bone marrow red blood cell production?",
            options = listOf("Calcitonin", "Renin", "Erythropoietin (EPO)", "Vasopressin"),
            correctIndex = 2,
            explanation = "In response to hypoxia, renal interstitial cells secrete erythropoietin; chronic kidney failure therefore causes normocytic anemia.",
            relatedOrganId = "right_kidney"
        ),

        // ==================== ENDOCRINE & LYMPHATIC (3) ====================
        QuizQuestion(
            id = "q27",
            system = OrganSystemId.ENDOCRINE,
            difficulty = DifficultyLevel.BEGINNER,
            question = "Which trace element is uniquely required by the thyroid gland to synthesize T3 and T4 hormones?",
            options = listOf("Zinc", "Iodine", "Magnesium", "Selenium"),
            correctIndex = 1,
            explanation = "Thyroid follicular cells actively trap iodide to iodinate thyroglobulin and produce T3 and T4.",
            relatedOrganId = "thyroid_gland"
        ),
        QuizQuestion(
            id = "q28",
            system = OrganSystemId.ENDOCRINE,
            difficulty = DifficultyLevel.INTERMEDIATE,
            question = "Which cells inside the pancreatic Islets of Langerhans secrete insulin when blood glucose rises?",
            options = listOf("Alpha cells", "Beta cells", "Delta cells", "Acinar cells"),
            correctIndex = 1,
            explanation = "Pancreatic beta cells sense elevated glucose and exocytose insulin to promote cellular glucose uptake.",
            relatedOrganId = "pancreas"
        ),
        QuizQuestion(
            id = "q29",
            system = OrganSystemId.CARDIOVASCULAR,
            difficulty = DifficultyLevel.INTERMEDIATE,
            question = "Which left-upper-quadrant organ filters worn-out red blood cells and defends against encapsulated blood-borne bacteria?",
            options = listOf("Gallbladder", "Spleen", "Thyroid gland", "Left adrenal gland"),
            correctIndex = 1,
            explanation = "The spleen's red pulp removes aged erythrocytes while its white pulp mounts adaptive immune responses.",
            relatedOrganId = "spleen"
        ),

        // ==================== SKELETAL & MUSCULAR (3) ====================
        QuizQuestion(
            id = "q30",
            system = OrganSystemId.SKELETAL,
            difficulty = DifficultyLevel.BEGINNER,
            question = "How many pairs of ribs compose the human thoracic ribcage?",
            options = listOf("10 pairs", "12 pairs", "14 pairs", "8 pairs"),
            correctIndex = 1,
            explanation = "Humans have 12 pairs of ribs: 7 true pairs, 3 false pairs, and 2 floating pairs.",
            relatedOrganId = "ribcage"
        ),
        QuizQuestion(
            id = "q31",
            system = OrganSystemId.SKELETAL,
            difficulty = DifficultyLevel.INTERMEDIATE,
            question = "Which three fused bones form each adult hip (coxal) bone of the pelvic girdle?",
            options = listOf("Femur, tibia, fibula", "Ilium, ischium, pubis", "Sacrum, coccyx, sternum", "Clavicle, scapula, manubrium"),
            correctIndex = 1,
            explanation = "The ilium, ischium, and pubis fuse at the acetabulum during adolescence to form the coxal bone.",
            relatedOrganId = "pelvis"
        ),
        QuizQuestion(
            id = "q32",
            system = OrganSystemId.MUSCULAR,
            difficulty = DifficultyLevel.INTERMEDIATE,
            question = "How do contracting skeletal muscles in the lower limbs assist the cardiovascular system?",
            options = listOf(
                "By directly pumping arterial blood",
                "By compressing deep veins to drive venous return toward the heart",
                "By producing hemoglobin inside myofibrils",
                "By lowering systemic vascular oxygen demand"
            ),
            correctIndex = 1,
            explanation = "The skeletal muscle pump squeezes valved deep veins in the legs during contraction, propelling venous blood upward against gravity.",
            relatedOrganId = "musculature_limbs"
        )
    )
}
