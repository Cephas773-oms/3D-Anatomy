package com.example.data

import com.example.model.OrganSystemId
import com.example.model.OrganSystemInfo
import com.example.model.Vec3
import com.example.ui.theme.AccentBrain
import com.example.ui.theme.AccentDigestive
import com.example.ui.theme.AccentEndocrine
import com.example.ui.theme.AccentHeart
import com.example.ui.theme.AccentIntegumentary
import com.example.ui.theme.AccentMuscular
import com.example.ui.theme.AccentReproductive
import com.example.ui.theme.AccentRespiratory
import com.example.ui.theme.AccentSkeletal
import com.example.ui.theme.AccentUrinary

object SystemsData {
    val allSystems: List<OrganSystemInfo> = listOf(
        OrganSystemInfo(
            id = OrganSystemId.SKELETAL,
            name = "Skeletal System",
            shortSummary = "206 bones forming the rigid structural framework, hematopoiesis, and mineral reservoir.",
            detailedDescription = "The human skeletal system comprises the axial skeleton (skull, vertebral column, ribs, sternum) and appendicular skeleton (clavicles, scapulae, humeri, forearms, pelvic girdle, femurs, and lower leg bones). Connected by ligaments and cartilage, it provides mechanical leverage for movement and shields vital internal organs.",
            homeostaticRole = "Maintains systemic calcium and phosphate homeostasis via osteoblast/osteoclast remodeling and houses red bone marrow for continuous blood cell production.",
            keyOrgansText = listOf("Cranium & Mandible", "Clavicles & Scapulae", "Thoracic Ribcage & Sternum", "Vertebral Column", "Humerus, Radius & Ulna", "Pelvis, Femur, Tibia & Fibula"),
            linkedOrganIds = listOf("skull", "clavicle_scapula", "ribcage", "spine", "upper_limb_bones", "pelvis", "lower_limb_bones"),
            clinicalHighlights = "Fractures, osteoporosis (reduced bone mineral density), osteoarthritis, and intervertebral disc herniation.",
            accentColor = AccentSkeletal,
            defaultFocus = Vec3(0f, 0.35f, 0f),
            defaultDistance = 2.65f
        ),
        OrganSystemInfo(
            id = OrganSystemId.MUSCULAR,
            name = "Muscular System",
            shortSummary = "Over 600 skeletal muscles generating posture, locomotion, and thermogenesis.",
            detailedDescription = "Composed of contractile sarcomeres arranged in skeletal muscle fibers, the muscular system translates neural action potentials into mechanical force across joints. Smooth and cardiac muscle layers complement skeletal muscle for involuntary visceral and cardiac propulsion.",
            homeostaticRole = "Generates up to 85% of body heat during shivering and exertion, stabilizes joints, and assists venous return via the skeletal muscle pump.",
            keyOrgansText = listOf("Thoracic & Core Musculature", "Diaphragm", "Pectoralis Major", "Rectus Abdominis", "Appendicular Limb Muscles"),
            linkedOrganIds = listOf("musculature_torso", "musculature_limbs"),
            clinicalHighlights = "Muscle strains, rhabdomyolysis, Duchenne muscular dystrophy, myasthenia gravis, and sarcopenia.",
            accentColor = AccentMuscular,
            defaultFocus = Vec3(0f, 0.2f, 0f),
            defaultDistance = 2.9f
        ),
        OrganSystemInfo(
            id = OrganSystemId.NERVOUS,
            name = "Nervous System",
            shortSummary = "Central and peripheral neural networks coordinating perception, cognition, and motor control.",
            detailedDescription = "Divided into the Central Nervous System (cerebrum, cerebellum, brainstem, spinal cord) and Peripheral Nervous System (cranial nerves, brachial plexus, intercostal nerves, and sciatic/femoral nerves), this system processes sensory inputs at millisecond speeds and orchestrates voluntary and autonomic reflexes.",
            homeostaticRole = "Acts as the body's rapid electrochemical control center, regulating heart rate, respiratory drive, thermoregulation, and neuroendocrine reflexes.",
            keyOrgansText = listOf("Cerebrum", "Cerebellum", "Brainstem", "Spinal Cord & Brachial Plexus", "Intercostal & Sciatic Nerves"),
            linkedOrganIds = listOf("cerebrum", "cerebellum", "brainstem", "peripheral_nerves"),
            clinicalHighlights = "Ischemic/hemorrhagic stroke, epilepsy, brachial plexus neuropathy, sciatica, and multiple sclerosis.",
            accentColor = AccentBrain,
            defaultFocus = Vec3(0f, 0.72f, 0.02f),
            defaultDistance = 1.95f
        ),
        OrganSystemInfo(
            id = OrganSystemId.CARDIOVASCULAR,
            name = "Cardiovascular System",
            shortSummary = "Four-chambered heart, arterial/venous trees, and lymphatic drainage perfusing every tissue.",
            detailedDescription = "A closed-loop pressurized circuit powered by the heart's dual pumps: the right side propels deoxygenated blood through the pulmonary circulation, while the left side ejects oxygenated blood through the aorta, carotids, brachial, and femoral arteries, returning via the venous tree and supported by lymphatic drainage.",
            homeostaticRole = "Maintains arterial blood pressure, distributes heat, transports hormones, and delivers oxygen, glucose, and immune cells while clearing CO2.",
            keyOrgansText = listOf("Right & Left Atria", "Right & Left Ventricles", "Aorta", "Systemic Arterial Tree", "Systemic Venous Tree", "Lymphatic Network"),
            linkedOrganIds = listOf("right_atrium", "left_atrium", "right_ventricle", "left_ventricle", "aorta", "arterial_tree", "venous_tree", "lymphatic_system", "spleen"),
            clinicalHighlights = "Coronary artery disease, myocardial infarction, heart failure, deep vein thrombosis, hypertension, and aortic aneurysm.",
            accentColor = AccentHeart,
            defaultFocus = Vec3(0f, 0.48f, 0.06f),
            defaultDistance = 1.85f
        ),
        OrganSystemInfo(
            id = OrganSystemId.RESPIRATORY,
            name = "Respiratory System",
            shortSummary = "Conducting airways and 300+ million alveoli driving pulmonary gas exchange and pH balance.",
            detailedDescription = "Air enters through the upper airway, descends the cartilaginous trachea and branching bronchial tree, and reaches thin-walled alveolar sacs wrapped in pulmonary capillaries where oxygen diffuses into hemoglobin and carbon dioxide is exhaled.",
            homeostaticRole = "Regulates arterial PaO2 and PaCO2 and serves as a rapid physiological buffer for blood acid-base balance (pH 7.35–7.45).",
            keyOrgansText = listOf("Trachea", "Primary & Secondary Bronchi", "Right Lung (3 Lobes)", "Left Lung (2 Lobes)"),
            linkedOrganIds = listOf("trachea", "bronchi", "right_lung", "left_lung"),
            clinicalHighlights = "Asthma, COPD, pneumonia, pulmonary embolism, pneumothorax, and acute respiratory distress syndrome (ARDS).",
            accentColor = AccentRespiratory,
            defaultFocus = Vec3(0f, 0.62f, 0.02f),
            defaultDistance = 1.45f
        ),
        OrganSystemInfo(
            id = OrganSystemId.DIGESTIVE,
            name = "Digestive System",
            shortSummary = "Gastrointestinal tract and accessory glands transforming macromolecules into absorbable fuel.",
            detailedDescription = "Spanning from salivary glands and oral cavity to rectum, the GI tract combines mechanical churning, gastric acid hydrolysis, pancreatic enzymes, and hepatic bile emulsification to absorb amino acids, monosaccharides, fatty acids, water, and electrolytes.",
            homeostaticRole = "Supplies metabolic substrates, maintains fluid/electrolyte balance, detoxifies xenobiotics via portal circulation, and houses gut-associated lymphoid tissue.",
            keyOrgansText = listOf("Salivary Glands", "Liver", "Gallbladder", "Stomach", "Pancreas", "Small Intestine", "Large Intestine"),
            linkedOrganIds = listOf("parotid_salivary_glands", "liver", "gallbladder", "stomach", "pancreas", "small_intestine", "large_intestine"),
            clinicalHighlights = "GERD, peptic ulcer disease, gallstones (cholelithiasis), pancreatitis, hepatitis, celiac disease, and appendicitis.",
            accentColor = AccentDigestive,
            defaultFocus = Vec3(0f, 0.10f, 0.04f),
            defaultDistance = 1.65f
        ),
        OrganSystemInfo(
            id = OrganSystemId.ENDOCRINE,
            name = "Endocrine System",
            shortSummary = "Ductless glands secreting blood-borne hormones that govern metabolism, growth, and stress.",
            detailedDescription = "Comprises the hypothalamus-pituitary axis, thyroid and parathyroid glands, adrenal glands, pancreatic islets, pineal gland, and gonads. Hormones bind specific cellular receptors to produce sustained physiological adaptations.",
            homeostaticRole = "Orchestrates basal metabolic rate (T3/T4), blood glucose regulation (insulin/glucagon), osmotic balance, and circadian/stress responses.",
            keyOrgansText = listOf("Thyroid Gland", "Pancreatic Islets of Langerhans", "Brainstem/Hypothalamic Relay", "Adrenal & Renal Hormones"),
            linkedOrganIds = listOf("thyroid_gland", "pancreas", "cerebrum"),
            clinicalHighlights = "Hypothyroidism/hyperthyroidism, diabetes mellitus (Type 1 & 2), Cushing's syndrome, and thyroid nodules.",
            accentColor = AccentEndocrine,
            defaultFocus = Vec3(0f, 0.65f, 0.04f),
            defaultDistance = 1.9f
        ),
        OrganSystemInfo(
            id = OrganSystemId.URINARY,
            name = "Urinary System",
            shortSummary = "Renal nephrons filtering ~180 liters of plasma daily to excrete waste and balance blood pressure.",
            detailedDescription = "Paired retroperitoneal kidneys filter blood plasma across glomerular capillaries, selectively reabsorb water and solutes along renal tubules, and route urine down muscular ureters into the distensible urinary bladder.",
            homeostaticRole = "Maintains extracellular fluid volume, plasma osmolarity, electrolyte concentrations (Na+, K+, Ca2+), blood pH, and renin-angiotensin blood pressure control.",
            keyOrgansText = listOf("Right Kidney", "Left Kidney", "Ureters", "Urinary Bladder", "Urethra"),
            linkedOrganIds = listOf("right_kidney", "left_kidney", "urinary_bladder"),
            clinicalHighlights = "Nephrolithiasis (kidney stones), urinary tract infections, acute kidney injury, chronic kidney disease, and cystitis.",
            accentColor = AccentUrinary,
            defaultFocus = Vec3(0f, -0.05f, 0f),
            defaultDistance = 1.75f
        ),
        OrganSystemInfo(
            id = OrganSystemId.REPRODUCTIVE,
            name = "Reproductive System",
            shortSummary = "Pelvic endocrine and gametogenic structures responsible for sex hormone synthesis and reproduction.",
            detailedDescription = "Housed primarily within the true pelvis and perineum, the reproductive system produces haploid gametes (oocytes or spermatozoa), secretes sex steroids (estrogen, progesterone, testosterone) under hypothalamic-pituitary regulation, and supports gestation.",
            homeostaticRole = "Regulates secondary sexual characteristics, bone mineral maintenance via sex steroids, and neuroendocrine feedback loops across the HPG axis.",
            keyOrgansText = listOf("Pelvic Floor & True Pelvis Cavity", "Gonads (Ovaries / Testes)", "Uterine & Ductal Structures", "Urinary-Pelvic Anatomical Neighbors"),
            linkedOrganIds = listOf("pelvis", "urinary_bladder"),
            clinicalHighlights = "Polycystic ovary syndrome (PCOS), endometriosis, benign prostatic hyperplasia (BPH), and pelvic inflammatory disease.",
            accentColor = AccentReproductive,
            defaultFocus = Vec3(0f, -0.35f, 0.04f),
            defaultDistance = 1.45f
        ),
        OrganSystemInfo(
            id = OrganSystemId.INTEGUMENTARY,
            name = "Integumentary System",
            shortSummary = "Largest organ system (~2 m²), providing barrier immunity, sensation, and thermoregulation.",
            detailedDescription = "Encompassing the epidermis, vascularized dermis, hypodermis, sweat/sebaceous glands, hair follicles, and nails, the integumentary envelope forms the primary interface between internal tissues and the external environment.",
            homeostaticRole = "Prevents pathogen entry and desiccation, synthesizes vitamin D3 upon UV exposure, detects touch/pain/temperature, and dissipates heat via eccrine sweating.",
            keyOrgansText = listOf("Epidermal Surface Shell", "Dermal Vascular Plexus", "Subcutaneous Adipose Layer", "Cutaneous Mechanoreceptors"),
            linkedOrganIds = listOf("musculature_torso", "musculature_limbs"),
            clinicalHighlights = "Thermal burns, melanoma and basal cell carcinoma, atopic dermatitis, psoriasis, and pressure ulcers.",
            accentColor = AccentIntegumentary,
            defaultFocus = Vec3(0f, 0.2f, 0f),
            defaultDistance = 3.2f
        )
    )

    fun findById(id: OrganSystemId): OrganSystemInfo? = allSystems.find { it.id == id }
}
