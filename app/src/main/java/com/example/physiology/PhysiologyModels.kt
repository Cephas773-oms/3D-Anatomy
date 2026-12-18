package com.example.physiology

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

enum class PhysiologyProcessId(
    val shortTitle: String,
    val title: String,
    val equation: String,
    val primaryLabel: String,
    val secondaryLabel: String,
    val summary: String,
    val cellularNote: String,
    val focusOrganId: String,
    val accentHex: Long
) {
    CARDIOVASCULAR(
        shortTitle = "Cardio",
        title = "Cardiovascular & Hemodynamics",
        equation = "BP(t) = Windkessel 2-El • CO = HR × SV • SpO₂ = Hill(PaO₂)",
        primaryLabel = "ECG Lead II (mV)",
        secondaryLabel = "Arterial BP (mmHg)",
        summary = "Time-varying ventricular elastance drives lub-dub systole and diastole, propelling oxygenated crimson blood through the aorta and returning deoxygenated venous blood.",
        cellularNote = "SA-node pacemaker depolarization triggers L-type Ca²⁺ influx and actin-myosin cross-bridge cycling across cardiomyocytes; arterial elastic recoil creates the dicrotic notch.",
        focusOrganId = "left_ventricle",
        accentHex = 0xFFEF4444
    ),
    RESPIRATORY(
        shortTitle = "Resp",
        title = "Pulmonary Ventilation & Gas Exchange",
        equation = "MV = RR × VT • V(t) = Compliance · ΔP • Hill O₂ Dissociation",
        primaryLabel = "Lung Volume (L)",
        secondaryLabel = "Airflow (L/s)",
        summary = "Diaphragm contraction and thoracic expansion generate negative pleural pressure to draw air through the trachea and bronchi into alveoli for O₂/CO₂ diffusion.",
        cellularNote = "Type I pneumocytes form a 0.5 µm alveolar-capillary barrier where O₂ binds cooperatively to hemoglobin (Hill n ≈ 2.7), raising oxyhemoglobin saturation (SpO₂).",
        focusOrganId = "right_lung",
        accentHex = 0xFF38BDF8
    ),
    NERVOUS(
        shortTitle = "Nervous",
        title = "Neural Action Potentials",
        equation = "dv/dt = v - v³/3 - w + I_ext • dw/dt = ε(v + a - b·w)",
        primaryLabel = "Membrane Vm (mV)",
        secondaryLabel = "Recovery Gate w",
        summary = "FitzHugh-Nagumo excitable neuron ODEs generate real thresholded action potentials that travel via saltatory conduction from cortex to spinal cord and peripheral nerves.",
        cellularNote = "Voltage-gated Na⁺ channels open rapidly above threshold (~−55 mV), followed by delayed K⁺ efflux and Na⁺/K⁺-ATPase restoration across myelinated Nodes of Ranvier.",
        focusOrganId = "cerebrum",
        accentHex = 0xFFF59E0B
    ),
    DIGESTIVE(
        shortTitle = "Digest",
        title = "GI Peristalsis & Absorption",
        equation = "v_abs = Vmax·[S] / (Km + [S]) • Compartmental pH",
        primaryLabel = "Peristalsis Wave",
        secondaryLabel = "GI Tract pH",
        summary = "Coordinated smooth-muscle peristalsis propels chyme from esophagus through acidic stomach churning into enzymatic intestinal breakdown and portal nutrient absorption.",
        cellularNote = "Parietal H⁺/K⁺-ATPase lowers gastric pH for pepsin activation; pancreatic amylase/lipase and bile salts drive Michaelis-Menten uptake across intestinal microvilli.",
        focusOrganId = "stomach",
        accentHex = 0xFF10B981
    ),
    RENAL(
        shortTitle = "Renal",
        title = "Renal Filtration & Fluid Balance",
        equation = "GFR = Kf · (P_GC − P_BS − π_GC) • Autoregulated RBF",
        primaryLabel = "Ureter Bolus Flow",
        secondaryLabel = "Bladder Fill (%)",
        summary = "Starling hydrostatic and oncotic pressures drive glomerular ultrafiltration with myogenic autoregulation, ADH-coupled water reabsorption, and ureteric urine pulses.",
        cellularNote = "Podocyte filtration slits pass plasma water and solutes while retaining albumin; collecting-duct aquaporin-2 channels modulate final urine concentration based on hydration.",
        focusOrganId = "right_kidney",
        accentHex = 0xFFF97316
    ),
    MUSCULOSKELETAL(
        shortTitle = "Muscle",
        title = "Musculoskeletal Biomechanics",
        equation = "F = a · F_max · f_L(l) · f_V(v) • ATP Coupling",
        primaryLabel = "Muscle Force (N)",
        secondaryLabel = "Joint Flexion (°)",
        summary = "Hill-type force-length and force-velocity muscle activation generates torque across synovial elbow and knee hinges, demonstrating concentric flexion and eccentric release.",
        cellularNote = "Alpha motor neuron ACh release triggers sarcoplasmic Ca²⁺ binding to troponin-C, exposing actin sites for ATP-hydrolyzing myosin power strokes.",
        focusOrganId = "musculature_limbs",
        accentHex = 0xFFF43F5E
    )
}

enum class PhysiologyPreset(
    val label: String,
    val hr: Int,
    val rr: Int,
    val tidalVolMl: Int,
    val resistance: Float,
    val hydrationPct: Int,
    val stimulus: Float,
    val muscleLoadPct: Int,
    val nutrientLoad: Float
) {
    REST("Rest", 72, 14, 500, 1.0f, 75, 0.42f, 28, 0.8f),
    EXERCISE("Exercise", 128, 26, 860, 0.72f, 62, 0.78f, 78, 0.6f),
    DEEP_CALM("Deep Calm", 58, 9, 640, 0.96f, 88, 0.25f, 12, 0.5f),
    DEHYDRATED("Dehydrated", 96, 18, 490, 1.18f, 28, 0.50f, 22, 0.7f)
}

data class PhysiologyParams(
    val presetName: String = PhysiologyPreset.REST.label,
    val hr: Int = 72,
    val rr: Int = 14,
    val tidalVolMl: Int = 500,
    val resistance: Float = 1.0f,
    val hydrationPct: Int = 75,
    val stimulus: Float = 0.42f,
    val muscleLoadPct: Int = 28,
    val nutrientLoad: Float = 0.8f,
    val speedMul: Float = 1.0f
)

data class FitzHughNagumoState(
    var v: Float = -1.0f,
    var w: Float = -0.5f
)

data class PhysiologySnapshot(
    val simTimeSec: Float = 0f,
    val beatPhase: Float = 0f,
    val breathPhase: Float = 0f,
    val elastance: Float = 0f,
    val ecgMv: Float = 0f,
    val bpNorm: Float = 0f,
    val bpCurrentMmHg: Float = 80f,
    val sbp: Int = 120,
    val dbp: Int = 80,
    val map: Int = 93,
    val svMl: Int = 72,
    val coLpm: Float = 5.2f,
    val lungVolNorm: Float = 0f,
    val airflowNorm: Float = 0f,
    val minuteVentLpm: Float = 7.0f,
    val pao2MmHg: Int = 95,
    val spo2Pct: Float = 97.2f,
    val fhnV: Float = -1.0f,
    val fhnW: Float = -0.5f,
    val neuronMv: Float = -70f,
    val firingHz: Int = 42,
    val conductionMs: Int = 90,
    val peristalsisWave: Float = 0f,
    val giTransitProgress: Float = 0f,
    val giPh: Float = 6.8f,
    val absorptionPct: Int = 86,
    val gfrMlMin: Int = 125,
    val rbfMlMin: Int = 1090,
    val urineRateMlHr: Int = 60,
    val bladderPct: Int = 42,
    val ureterPulse: Float = 0f,
    val muscleAct: Float = 0.25f,
    val muscleForceN: Int = 180,
    val elbowDeg: Int = 18,
    val kneeDeg: Int = 12,
    val atpFactor: Float = 1.2f,
    val phaseText: String = "Atrial Systole (P wave)",
    val metricSummary: String = "BP 120/80 · CO 5.2 L/m · SpO₂ 97%",
    val primarySample: Float = 0f,
    val secondarySample: Float = 0f
)

class CoupledPhysiologyEngine {
    var params: PhysiologyParams = PhysiologyParams()
        private set

    private var t = 0f
    private var beatPhase = 0f
    private var breathPhase = 0f
    private var giPhase = 0f
    private var musclePhase = 0f
    private var bladderFillPct = 42f
    private val fhn = FitzHughNagumoState()

    var snapshot: PhysiologySnapshot = PhysiologySnapshot()
        private set

    fun applyPreset(preset: PhysiologyPreset) {
        params = params.copy(
            presetName = preset.label,
            hr = preset.hr,
            rr = preset.rr,
            tidalVolMl = preset.tidalVolMl,
            resistance = preset.resistance,
            hydrationPct = preset.hydrationPct,
            stimulus = preset.stimulus,
            muscleLoadPct = preset.muscleLoadPct,
            nutrientLoad = preset.nutrientLoad
        )
        bladderFillPct = (20f + preset.hydrationPct * 0.45f).coerceIn(12f, 92f)
    }

    fun updateParams(transform: (PhysiologyParams) -> PhysiologyParams) {
        params = transform(params)
    }

    fun reset() {
        t = 0f
        beatPhase = 0f
        breathPhase = 0f
        giPhase = 0f
        musclePhase = 0f
        fhn.v = -1.0f
        fhn.w = -0.5f
        applyPreset(PhysiologyPreset.REST)
        snapshot = step(0.016f, PhysiologyProcessId.CARDIOVASCULAR)
    }

    fun step(rawDt: Float, activeProcess: PhysiologyProcessId): PhysiologySnapshot {
        val dt = rawDt.coerceIn(0f, 0.05f) * params.speedMul
        t += dt

        val hr = params.hr.coerceIn(45, 175).toFloat()
        val rr = params.rr.coerceIn(6, 38).toFloat()
        val vtL = params.tidalVolMl.coerceIn(250, 1200) / 1000f
        val res = params.resistance.coerceIn(0.55f, 1.55f)
        val hyd = params.hydrationPct.coerceIn(10, 100).toFloat()
        val stim = params.stimulus.coerceIn(0.1f, 1.2f)
        val load = params.muscleLoadPct.coerceIn(5, 100).toFloat()
        val nutLoad = params.nutrientLoad.coerceIn(0.2f, 1.8f)

        beatPhase = (beatPhase + dt * (hr / 60f)) % 1f
        breathPhase = (breathPhase + dt * (rr / 60f)) % 1f
        giPhase = (giPhase + dt * 0.085f * (0.75f + 0.35f * nutLoad)) % 1f
        musclePhase = (musclePhase + dt * (0.42f + 0.25f * stim)) % 1f

        // 1. Cardiovascular (Elastance + Windkessel BP + Cardiac Output)
        val elastance = timeVaryingElastance(beatPhase)
        val ecg = ecgVoltage(beatPhase)
        val svFactor = (1.0f + (load - 28f) * 0.0045f + (hyd - 75f) * 0.0028f) /
            (0.92f + 0.08f * hr / 72f)
        val svMl = (72f * svFactor).coerceIn(44f, 122f)
        val coLpm = (hr * svMl) / 1000f
        // Active exercise dilates skeletal muscle vascular beds -> flatter/lower DBP, higher SBP
        val exerciseFactor = ((hr - 72f) / 60f).coerceIn(0f, 1.2f)
        val dbp = (80f * (0.85f + 0.15f * res) - 10f * exerciseFactor + (hyd - 75f) * 0.06f)
            .coerceIn(58f, 108f)
        val pulsePressure = (40f * (svMl / 72f) * (0.82f + 0.18f * res) * (1f + 0.18f * exerciseFactor))
            .coerceIn(26f, 88f)
        val sbp = (dbp + pulsePressure).coerceIn(88f, 195f)
        val map = dbp + (sbp - dbp) / 3f
        val bpWave = windkesselPressure(beatPhase, sbp, dbp)

        // 2. Respiratory (Ventilation + Alveolar Gas Exchange + Hill Dissociation)
        val bk = breathKinematics(breathPhase)
        val mvLpm = rr * vtL
        val metabolicDemand = (coLpm / 5.2f).coerceIn(0.65f, 2.5f)
        val pao2 = (96f + 16f * ((mvLpm / (7.0f * metabolicDemand)) - 1f) + 5f * bk.vol)
            .coerceIn(60f, 118f)
        val spo2 = hillOxygenSaturation(pao2)

        // 3. Nervous (FitzHugh-Nagumo ODE action potential)
        val fhnDrive = 0.30f + stim * 0.85f + 0.05f * sin(t * 1.9f)
        stepFitzHughNagumo(fhn, dt * 11f, fhnDrive)
        val neuronMv = -70f + ((fhn.v + 1.0f) / 2.6f) * 110f
        val firingHz = (14f + stim * 68f).roundToInt().coerceIn(8, 120)
        val conductionMs = (60f + stim * 55f).roundToInt().coerceIn(50, 120)

        // 4. Digestive (Compartmental pH + Michaelis-Menten nutrient absorption)
        val peristalsis = sin((t * 2.2f + giPhase * 12f)) * 0.5f + 0.5f
        val giPh = when {
            giPhase < 0.18f -> 6.8f
            giPhase < 0.42f -> 1.8f + 0.8f * sin(giPhase * 12f)
            giPhase < 0.78f -> 6.6f + 1.0f * ((giPhase - 0.42f) / 0.36f)
            else -> 6.9f - 0.4f * ((giPhase - 0.78f) / 0.22f)
        }
        val km = 0.55f
        val absorptionPct = (((nutLoad / (km + nutLoad)) * 118f) * (0.88f + 0.12f * min(1f, coLpm / 5.2f)))
            .coerceIn(38f, 99f)

        // 5. Renal (Starling GFR with myogenic autoregulation + hydration/ADH control)
        val gfrData = computeStarlingGFR(map, hyd, load)
        val fillDelta = (gfrData.urineRateMlHr / 60f) * dt * 0.9f
        bladderFillPct = (bladderFillPct + fillDelta)
        if (bladderFillPct > 96f) bladderFillPct = 18f
        val ureterPulse = max(0f, sin(t * 2.1f + 0.4f)).pow(4f)

        // 6. Musculoskeletal (Hill-type force + joint flexion/extension kinematics)
        val rawWave = (sin(musclePhase * 2f * PI.toFloat()) * 0.5f + 0.5f)
        val muscleAct = (rawWave.pow(1.4f) * (0.28f + 0.72f * (load / 100f))).coerceIn(0f, 1f)
        val normLen = 1.0f - 0.22f * muscleAct
        val normVel = cos(musclePhase * 2f * PI.toFloat()) * 0.38f
        val forceN = hillMuscleForce(muscleAct, normLen, normVel, 760f)
        val elbowDeg = (6f + muscleAct * 88f).roundToInt()
        val kneeDeg = (4f + muscleAct * 42f).roundToInt()
        val atpFactor = 1.0f + muscleAct * 2.8f * (load / 60f)

        val cardioPhaseText = when {
            beatPhase < 0.12f -> "Atrial Systole (P wave)"
            beatPhase < 0.28f -> "Ventricular Systole • Ejection"
            beatPhase < 0.40f -> "Dicrotic Notch • Valve Closure"
            else -> "Ventricular Diastole • Filling"
        }
        val giPhaseText = when {
            giPhase < 0.18f -> "Esophageal Peristalsis"
            giPhase < 0.42f -> "Gastric Acid Churning"
            giPhase < 0.78f -> "Intestinal Nutrient Uptake"
            else -> "Colonic Water Recovery"
        }
        val nervePhaseText = when {
            fhn.v > 0.7f -> "Depolarization Spike (+40 mV)"
            fhn.v > -0.2f -> "Repolarization (K⁺ Efflux)"
            else -> "Resting Potential (−70 mV)"
        }
        val musclePhaseText = when {
            normVel > 0.08f -> "Concentric Flexion • Shortening"
            normVel < -0.08f -> "Eccentric Release • Extending"
            else -> "Peak Isometric Contraction"
        }

        val (phaseText, metricSummary, primary, secondary) = when (activeProcess) {
            PhysiologyProcessId.CARDIOVASCULAR -> Quad(
                cardioPhaseText,
                "BP ${sbp.roundToInt()}/${dbp.roundToInt()} · MAP ${map.roundToInt()} · CO ${"%.1f".format(coLpm)} L/m",
                ecg,
                bpWave.norm * 2f - 1f
            )
            PhysiologyProcessId.RESPIRATORY -> Quad(
                bk.phase,
                "RR ${rr.roundToInt()}/m · VT ${params.tidalVolMl}mL · MV ${"%.1f".format(mvLpm)} L/m · SpO₂ ${"%.1f".format(spo2)}%",
                bk.vol * 2f - 1f,
                bk.flow
            )
            PhysiologyProcessId.NERVOUS -> Quad(
                nervePhaseText,
                "Vm ${neuronMv.roundToInt()} mV · $firingHz Hz · $conductionMs m/s",
                (fhn.v / 1.85f).coerceIn(-1f, 1f),
                fhn.w.coerceIn(-1f, 1f)
            )
            PhysiologyProcessId.DIGESTIVE -> Quad(
                giPhaseText,
                "pH ${"%.1f".format(giPh)} · Absorption ${absorptionPct.roundToInt()}% · Load ${"%.1f".format(nutLoad)}×",
                peristalsis * 1.6f - 0.8f,
                ((giPh - 4.5f) / 3.5f).coerceIn(-1f, 1f)
            )
            PhysiologyProcessId.RENAL -> Quad(
                "Starling Filtration • Ureter Pulse",
                "GFR ${gfrData.gfr} mL/m · RBF ${gfrData.rbf} · Urine ${gfrData.urineRateMlHr} mL/h",
                ureterPulse * 1.8f - 0.8f,
                ((bladderFillPct / 100f) * 1.8f - 0.9f).coerceIn(-1f, 1f)
            )
            PhysiologyProcessId.MUSCULOSKELETAL -> Quad(
                musclePhaseText,
                "Force $forceN N · Elbow $elbowDeg° · Knee $kneeDeg° · ATP ${"%.1f".format(atpFactor)}×",
                (forceN / 420f - 0.85f).coerceIn(-1f, 1f),
                ((elbowDeg / 94f) * 1.7f - 0.85f).coerceIn(-1f, 1f)
            )
        }

        return PhysiologySnapshot(
            simTimeSec = t,
            beatPhase = beatPhase,
            breathPhase = breathPhase,
            elastance = elastance,
            ecgMv = ecg,
            bpNorm = bpWave.norm,
            bpCurrentMmHg = bpWave.mmHg,
            sbp = sbp.roundToInt(),
            dbp = dbp.roundToInt(),
            map = map.roundToInt(),
            svMl = svMl.roundToInt(),
            coLpm = coLpm,
            lungVolNorm = bk.vol,
            airflowNorm = bk.flow,
            minuteVentLpm = mvLpm,
            pao2MmHg = pao2.roundToInt(),
            spo2Pct = spo2,
            fhnV = fhn.v,
            fhnW = fhn.w,
            neuronMv = neuronMv,
            firingHz = firingHz,
            conductionMs = conductionMs,
            peristalsisWave = peristalsis,
            giTransitProgress = giPhase,
            giPh = giPh,
            absorptionPct = absorptionPct.roundToInt(),
            gfrMlMin = gfrData.gfr,
            rbfMlMin = gfrData.rbf,
            urineRateMlHr = gfrData.urineRateMlHr,
            bladderPct = bladderFillPct.roundToInt(),
            ureterPulse = ureterPulse,
            muscleAct = muscleAct,
            muscleForceN = forceN,
            elbowDeg = elbowDeg,
            kneeDeg = kneeDeg,
            atpFactor = atpFactor,
            phaseText = phaseText,
            metricSummary = metricSummary,
            primarySample = primary,
            secondarySample = secondary
        ).also { snapshot = it }
    }

    private data class Quad(val a: String, val b: String, val c: Float, val d: Float)
    private data class BpWave(val norm: Float, val mmHg: Float)
    private data class BreathKin(val vol: Float, val flow: Float, val phase: String)
    private data class GfrOut(val gfr: Int, val rbf: Int, val urineRateMlHr: Int)

    private fun gauss(x: Float, mu: Float, sigma: Float): Float {
        val d = (x - mu) / sigma
        return exp(-0.5f * d * d)
    }

    private fun hillOxygenSaturation(pao2: Float, p50: Float = 26.6f, n: Float = 2.7f): Float {
        val pN = max(0.01f, pao2).pow(n)
        val p50N = p50.pow(n)
        return ((pN / (pN + p50N)) * 100f).coerceIn(50f, 100f)
    }

    private fun ecgVoltage(p: Float): Float {
        val pWave = 0.14f * gauss(p, 0.10f, 0.028f)
        val qWave = -0.15f * gauss(p, 0.19f, 0.008f)
        val rWave = 0.98f * gauss(p, 0.215f, 0.011f)
        val sWave = -0.26f * gauss(p, 0.242f, 0.010f)
        val tWave = 0.28f * gauss(p, 0.44f, 0.048f)
        return (pWave + qWave + rWave + sWave + tWave).coerceIn(-0.95f, 1.0f)
    }

    private fun windkesselPressure(p: Float, sbp: Float, dbp: Float): BpWave {
        val norm = when {
            p < 0.16f -> {
                val u = p / 0.16f
                0.08f * sin(u * PI.toFloat())
            }
            p < 0.34f -> {
                val u = (p - 0.16f) / 0.18f
                sin(u * PI.toFloat() * 0.5f).pow(0.75f)
            }
            p < 0.42f -> {
                val u = (p - 0.34f) / 0.08f
                1.0f - 0.36f * u
            }
            p < 0.49f -> {
                val u = (p - 0.42f) / 0.07f
                0.64f + 0.10f * sin(u * PI.toFloat())
            }
            else -> {
                val u = (p - 0.49f) / 0.51f
                0.64f * exp(-2.5f * u)
            }
        }.coerceIn(0f, 1f)
        return BpWave(norm, dbp + norm * (sbp - dbp))
    }

    private fun timeVaryingElastance(p: Float): Float {
        return when {
            p < 0.18f -> 0.12f * gauss(p, 0.12f, 0.045f)
            p < 0.44f -> sin(((p - 0.18f) / 0.26f) * PI.toFloat()).pow(1.25f)
            else -> 0.0f
        }.coerceIn(0f, 1f)
    }

    private fun breathKinematics(p: Float): BreathKin {
        val vol: Float
        val flow: Float
        val phase: String
        if (p < 0.42f) {
            val u = p / 0.42f
            vol = 0.5f * (1f - cos(u * PI.toFloat()))
            flow = sin(u * PI.toFloat())
            phase = "Inhalation • Diaphragm Contracting"
        } else {
            val u = (p - 0.42f) / 0.58f
            vol = 0.5f * (1f + cos(u * PI.toFloat()))
            flow = -sin(u * PI.toFloat()) * 0.85f
            phase = "Exhalation • Elastic Recoil"
        }
        return BreathKin(vol, flow, phase)
    }

    private fun stepFitzHughNagumo(state: FitzHughNagumoState, dt: Float, iExt: Float) {
        val a = 0.7f
        val b = 0.8f
        val eps = 0.08f
        val sub = 6
        val h = dt / sub
        repeat(sub) {
            val dv = state.v - (state.v * state.v * state.v) / 3f - state.w + iExt
            val dw = eps * (state.v + a - b * state.w)
            state.v = (state.v + dv * h).coerceIn(-2.2f, 2.2f)
            state.w = (state.w + dw * h).coerceIn(-1.6f, 2.0f)
        }
    }

    private fun computeStarlingGFR(map: Float, hydration: Float, muscleLoad: Float): GfrOut {
        // Renal myogenic/tubuloglomerular autoregulation stabilizes P_GC across 80-160 mmHg MAP
        val autoregPgc = 54f + 0.14f * (map - 93f).coerceIn(-25f, 40f)
        val oncotic = 28f + (100f - hydration) * 0.10f
        val pBowman = 15f
        val sympFactor = (1f - 0.0032f * max(0f, muscleLoad - 25f)).coerceIn(0.65f, 1.05f)
        val netFiltrationPressure = max(4f, autoregPgc - pBowman - oncotic)
        val gfr = (netFiltrationPressure * 11.4f * sympFactor).roundToInt().coerceIn(42, 158)
        val rbf = (gfr * 8.7f * (0.85f + 0.003f * hydration)).roundToInt().coerceIn(520, 1450)
        val adhReabs = (0.985f + (100f - hydration) * 0.00018f).coerceIn(0.975f, 0.9965f)
        val urineMlHr = (gfr * 60f * (1f - adhReabs) * 0.85f).roundToInt().coerceIn(10, 160)
        return GfrOut(gfr, rbf, urineMlHr)
    }

    private fun hillMuscleForce(activation: Float, normLen: Float, normVel: Float, fMax: Float): Int {
        val fl = exp(-((normLen - 1.0f) / 0.34f).pow(2f))
        val fv = if (normVel >= 0f) {
            (1f - normVel) / (1f + 3.2f * normVel)
        } else {
            1.4f - 0.4f * exp(normVel * 4f)
        }.coerceIn(0.12f, 1.4f)
        return (activation * fMax * fl * fv).roundToInt().coerceIn(0, fMax.roundToInt())
    }
}
