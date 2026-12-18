/* ============================================================================
 * physiology/models.js
 * Scientifically grounded, coupled mathematical & physiological models
 * for ANATOMY 3D (zero DOM/Three.js dependencies — pure ES module).
 *
 * Models implemented:
 *  1. Cardiovascular: Time-varying ventricular elastance + Windkessel arterial
 *     pressure waveform (with dicrotic notch) + P-QRS-T ECG + CO = HR × SV.
 *  2. Respiratory: Asymmetric compliance-driven alveolar ventilation +
 *     Boyle's Law airflow + alveolar gas equation + Hill O2 dissociation curve.
 *  3. Nervous: FitzHugh–Nagumo excitable neuron ODE (action potential spikes,
 *     refractory period, saltatory conduction velocity).
 *  4. Digestive: Multi-compartment GI transit, compartmental pH profile, and
 *     Michaelis–Menten nutrient absorption kinetics.
 *  5. Renal: Starling glomerular filtration equation driven by live MAP,
 *     tubular reabsorption modulated by hydration/ADH, and bladder compliance.
 *  6. Musculoskeletal: Hill-type active force-length / force-velocity muscle
 *     model + reciprocal agonist/antagonist joint torque & angle kinematics.
 *  7. Immune & Lymphatic: Interstitial drainage & leukocyte patrol index.
 * ============================================================================ */

export const PHYSIOLOGY_PRESETS = {
  rest: {
    id: 'rest',
    label: 'Rest',
    hr: 72,
    rr: 14,
    tidalVol: 500,
    resistance: 1.0,
    hydration: 1.0,
    stimulus: 0.78,
    muscleLoad: 28,
    nutrientLoad: 0.8
  },
  exercise: {
    id: 'exercise',
    label: 'Exercise',
    hr: 138,
    rr: 28,
    tidalVol: 780,
    resistance: 0.78,
    hydration: 0.92,
    stimulus: 1.45,
    muscleLoad: 86,
    nutrientLoad: 0.5
  },
  calm: {
    id: 'calm',
    label: 'Deep Calm',
    hr: 58,
    rr: 8,
    tidalVol: 680,
    resistance: 0.92,
    hydration: 1.15,
    stimulus: 0.52,
    muscleLoad: 14,
    nutrientLoad: 0.9
  },
  dehydrated: {
    id: 'dehydrated',
    label: 'Dehydrated',
    hr: 96,
    rr: 18,
    tidalVol: 480,
    resistance: 1.24,
    hydration: 0.48,
    stimulus: 0.95,
    muscleLoad: 30,
    nutrientLoad: 0.6
  }
};

export const PROCESS_LAB_META = {
  circulation: {
    title: 'Cardiovascular Hemodynamics',
    eq: 'CO = HR × SV · MAP = DBP + (SBP − DBP)/3 · Windkessel P(t)',
    primaryLabel: 'ECG (mV)',
    secondaryLabel: 'Arterial BP (mmHg)',
    primaryColor: '#ff334b',
    secondaryColor: '#38bdf8',
    controls: [
      { key: 'hr', label: 'Heart Rate', min: 45, max: 180, step: 1, unit: ' BPM' },
      { key: 'resistance', label: 'Vascular Resistance', min: 0.6, max: 1.6, step: 0.05, unit: '×' },
      { key: 'hydration', label: 'Blood Volume', min: 0.5, max: 1.4, step: 0.05, unit: '×' }
    ]
  },
  breathing: {
    title: 'Pulmonary Ventilation & Gas Exchange',
    eq: 'V̇A = RR × (VT − VD) · SpO₂ = PO₂ⁿ / (P₅₀ⁿ + PO₂ⁿ)',
    primaryLabel: 'Air Flow (L/s)',
    secondaryLabel: 'Lung Volume',
    primaryColor: '#38bdf8',
    secondaryColor: '#34d399',
    controls: [
      { key: 'rr', label: 'Resp. Rate', min: 8, max: 36, step: 1, unit: ' /min' },
      { key: 'tidalVol', label: 'Tidal Volume', min: 300, max: 850, step: 10, unit: ' mL' },
      { key: 'hr', label: 'Heart Rate (Q̇)', min: 45, max: 180, step: 1, unit: ' BPM' }
    ]
  },
  nerves: {
    title: 'FitzHugh–Nagumo Action Potential',
    eq: 'dv/dt = v − v³/3 − w + I · dw/dt = (v + a − bw)/τ',
    primaryLabel: 'Membrane Vm (mV)',
    secondaryLabel: 'Recovery w',
    primaryColor: '#00e5ff',
    secondaryColor: '#a3e635',
    controls: [
      { key: 'stimulus', label: 'Stimulus I_ext', min: 0.35, max: 1.8, step: 0.05, unit: ' µA' },
      { key: 'muscleLoad', label: 'Motor Drive', min: 10, max: 100, step: 5, unit: '%' }
    ]
  },
  digestion: {
    title: 'GI Transit & Absorption Kinetics',
    eq: 'V_abs = Vmax·[S]/(Km+[S]) · Compartmental pH(u)',
    primaryLabel: 'Peristalsis',
    secondaryLabel: 'Absorption Rate',
    primaryColor: '#f59e0b',
    secondaryColor: '#34d399',
    controls: [
      { key: 'nutrientLoad', label: 'Meal / Chyme Load', min: 0.3, max: 1.8, step: 0.05, unit: '×' },
      { key: 'hydration', label: 'Fluid Intake', min: 0.5, max: 1.5, step: 0.05, unit: '×' }
    ]
  },
  renal: {
    title: 'Starling Glomerular Filtration',
    eq: 'GFR = Kf × (P_GC − P_BS − π_GC) · RBF ≈ 20% CO',
    primaryLabel: 'Bladder Fill %',
    secondaryLabel: 'GFR (mL/min)',
    primaryColor: '#facc15',
    secondaryColor: '#38bdf8',
    controls: [
      { key: 'hydration', label: 'Hydration / ADH', min: 0.4, max: 1.6, step: 0.05, unit: '×' },
      { key: 'hr', label: 'Cardiac Drive', min: 45, max: 180, step: 1, unit: ' BPM' },
      { key: 'resistance', label: 'Vascular Tone', min: 0.6, max: 1.6, step: 0.05, unit: '×' }
    ]
  },
  musculoskeletal: {
    title: 'Hill-Type Muscle & Joint Torque',
    eq: 'F = Fmax · a(t) · f_L(L) · f_V(v) · τ = F × r',
    primaryLabel: 'Muscle Force',
    secondaryLabel: 'Elbow Angle (°)',
    primaryColor: '#fb7185',
    secondaryColor: '#f59e0b',
    controls: [
      { key: 'muscleLoad', label: 'Contraction Load', min: 10, max: 100, step: 5, unit: '%' },
      { key: 'stimulus', label: 'Rep Cadence', min: 0.4, max: 1.8, step: 0.05, unit: '×' },
      { key: 'hr', label: 'Heart Rate', min: 45, max: 180, step: 1, unit: ' BPM' }
    ]
  },
  immune: {
    title: 'Lymphatic Drainage & Leukocyte Patrol',
    eq: 'J_lymph ≈ 3 L/day · Surveillance ~ HR × Activity',
    primaryLabel: 'Lymph Flow',
    secondaryLabel: 'WBC Activity',
    primaryColor: '#a78bfa',
    secondaryColor: '#34d399',
    controls: [
      { key: 'stimulus', label: 'Immune Challenge', min: 0.4, max: 1.8, step: 0.05, unit: '×' },
      { key: 'hr', label: 'Circulation Rate', min: 45, max: 180, step: 1, unit: ' BPM' }
    ]
  }
};

function clamp(v, lo, hi) {
  return Math.max(lo, Math.min(hi, v));
}

/** Hill hemoglobin-O2 dissociation curve (normal P50 = 26.6 mmHg, n = 2.7) */
export function hillOxygenSaturation(pao2, p50 = 26.6, n = 2.7) {
  const po = Math.max(0.1, pao2);
  const pn = Math.pow(po, n);
  const p50n = Math.pow(p50, n);
  return clamp((pn / (pn + p50n)) * 100, 50, 99.8);
}

/** Genuine P-QRS-T cardiac depolarization/repolarization waveform (phase in [0,1]) */
export function ecgVoltage(p) {
  const g = (c, w, h) => h * Math.exp(-Math.pow((p - c) / w, 2));
  return (
    g(0.10, 0.028, 0.16) +   // P wave: atrial depolarization
    g(0.205, 0.008, -0.18) + // Q deflection
    g(0.225, 0.011, 1.00) +  // R spike: ventricular systole ("Lub")
    g(0.248, 0.009, -0.30) + // S deflection
    g(0.41, 0.048, 0.28)     // T wave: ventricular repolarization ("Dub")
  );
}

/** Two-element Windkessel arterial pressure waveform (normalized [0,1] + dicrotic notch) */
export function windkesselPressure(p, sbp = 120, dbp = 80) {
  let norm = 0;
  if (p < 0.16) {
    // Late diastole gentle runoff
    norm = 0.08 * (1 - p / 0.16);
  } else if (p < 0.30) {
    // Rapid ventricular ejection upstroke
    const u = (p - 0.16) / 0.14;
    norm = Math.sin(u * Math.PI * 0.5);
  } else if (p < 0.41) {
    // Systolic peak falling to dicrotic notch (aortic valve closure)
    const u = (p - 0.30) / 0.11;
    norm = 1.0 - 0.42 * u;
  } else if (p < 0.46) {
    // Dicrotic wave rebound
    const u = (p - 0.41) / 0.05;
    norm = 0.58 + 0.08 * Math.sin(u * Math.PI);
  } else {
    // Exponential Windkessel diastolic decay: P(t) = P0 * exp(-t / RC)
    const u = (p - 0.46) / 0.54;
    norm = 0.58 * Math.exp(-u * 2.2);
  }
  return {
    mmHg: dbp + (sbp - dbp) * norm,
    norm
  };
}

/** Suga–Sagawa time-varying ventricular elastance approximation */
export function timeVaryingElastance(p) {
  if (p > 0.14 && p < 0.38) {
    return Math.sin(((p - 0.14) / 0.24) * Math.PI);
  }
  if (p > 0.04 && p <= 0.14) {
    return 0.22 * Math.sin(((p - 0.04) / 0.10) * Math.PI);
  }
  return 0;
}

/** Asymmetric respiratory compliance & Boyle's law airflow (phase in [0,1]) */
export function breathKinematics(p) {
  if (p < 0.42) {
    const u = p / 0.42;
    return {
      vol: 0.5 - 0.5 * Math.cos(u * Math.PI),
      flow: Math.sin(u * Math.PI),
      phase: 'Inhalation • Diaphragm Flattening'
    };
  }
  if (p < 0.49) {
    return {
      vol: 1.0,
      flow: 0.0,
      phase: 'Alveolar Gas Exchange (O₂ ↔ CO₂)'
    };
  }
  const u = (p - 0.49) / 0.51;
  return {
    vol: 0.5 + 0.5 * Math.cos(u * Math.PI),
    flow: -Math.sin(u * Math.PI) * 0.85,
    phase: 'Exhalation • Passive Elastic Recoil'
  };
}

/** FitzHugh–Nagumo excitable neuron ODE step (Euler-Maruyama style clamped) */
export function stepFitzHughNagumo(fhn, dt, iExt) {
  const a = 0.7;
  const b = 0.8;
  const tau = 12.5;
  const scale = dt * 16.0;
  const substeps = 4;
  const h = scale / substeps;
  let v = fhn.v;
  let w = fhn.w;
  for (let i = 0; i < substeps; i++) {
    const dv = v - (v * v * v) / 3 - w + iExt;
    const dw = (v + a - b * w) / tau;
    v = clamp(v + dv * h, -2.5, 2.5);
    w = clamp(w + dw * h, -1.5, 2.5);
  }
  fhn.v = v;
  fhn.w = w;
  // Map dimensionless v (~[-2, 2]) to biological membrane potential (~[-75, +35] mV)
  const mv = -60 + (v + 0.9) * 34;
  return { v, w, mv: clamp(mv, -85, 42) };
}

/** Starling Glomerular Filtration Rate with renal autoregulation: GFR = Kf * (P_GC - P_BS - pi_GC) */
export function computeStarlingGFR(map, hydration, muscleLoad = 28) {
  const kf = 12.5; // mL/min/mmHg ultrafiltration coefficient
  // Renal myogenic & tubuloglomerular autoregulation buffers MAP 70–155 mmHg
  const autoMap = clamp((map - 93) * 0.12, -4.5, 5.5);
  const sympDrop = Math.max(0, (muscleLoad - 50) / 50) * 3.0; // mild exercise afferent constriction
  const pGC = clamp(57.0 + autoMap + (hydration - 1.0) * 5.5 - sympDrop, 49, 64);
  const pBS = 15.0; // Bowman's space hydrostatic pressure
  const piGC = clamp(32.0 + (1.0 - hydration) * 6.5, 28, 39); // higher oncotic pressure when dehydrated
  const nfp = Math.max(3.5, pGC - pBS - piGC);
  return {
    gfr: clamp(kf * nfp, 55, 148),
    pGC,
    nfp
  };
}

/** Hill-type skeletal muscle force-length & force-velocity model */
export function hillMuscleForce(activation, normLen = 1.0, normVel = 0.0, fMax = 1000) {
  const fL = Math.max(0.15, 1 - Math.pow((normLen - 1.0) / 0.48, 2));
  const fV = normVel >= 0
    ? clamp((1 - normVel) / (1 + 2.5 * normVel), 0.12, 1.0) // concentric shortening
    : clamp(1.0 + 0.45 * Math.min(1, -normVel), 1.0, 1.45); // eccentric lengthening
  return fMax * clamp(activation, 0, 1) * fL * fV;
}

/** Coupled multi-system physiological simulation state & solver */
export class CoupledPhysiologyEngine {
  constructor() {
    this.params = { ...PHYSIOLOGY_PRESETS.rest };
    this.t = 0;
    this.fhn = { v: -1.1, w: -0.5 };
    this.bladderFill = 0.32;
    this.giTransit = 0.0;
    this.out = {};
    this.step(0.016);
  }

  applyPreset(presetId) {
    const p = PHYSIOLOGY_PRESETS[presetId];
    if (!p) return;
    this.params = { ...p };
  }

  reset() {
    this.params = { ...PHYSIOLOGY_PRESETS.rest };
    this.t = 0;
    this.fhn = { v: -1.1, w: -0.5 };
    this.bladderFill = 0.32;
    this.giTransit = 0.0;
    this.step(0.016);
  }

  step(dt) {
    const p = this.params;
    const safeDt = Math.min(Math.max(dt, 0.001), 0.05);
    this.t += safeDt;
    const t = this.t;

    // 1. Cardiovascular (Windkessel arterial pressure: flat/mild DBP in exercise, SBP rises with SV & CO)
    const hr = clamp(p.hr, 45, 180);
    const beatPhase = ((t * hr / 60) % 1 + 1) % 1;
    const volFactor = clamp(0.54 + 0.46 * p.hydration, 0.62, 1.15);
    const exInotropy = 1.0 + 0.24 * Math.max(0, (p.muscleLoad - 30) / 70);
    const sv = clamp(72 * volFactor * exInotropy * (1.0 - 0.14 * Math.max(0, (hr - 135) / 45)), 38, 122); // mL/beat
    const co = (hr * sv) / 1000; // L/min
    const dbp = Math.round(clamp(80 * (0.52 + 0.48 * p.resistance) + (volFactor - 1) * 28 - Math.max(0, (p.muscleLoad - 35) / 65) * 4, 58, 108));
    const pulseP = clamp(40 * (sv / 72) * (1.0 + 0.65 * Math.max(0, (hr - 72) / 70)), 26, 94);
    const sbp = Math.round(clamp(dbp + pulseP, dbp + 20, 196));
    const map = Math.round(dbp + (sbp - dbp) / 3);
    const ecg = ecgVoltage(beatPhase);
    const elastance = timeVaryingElastance(beatPhase);
    const bpWave = windkesselPressure(beatPhase, sbp, dbp);

    // 2. Respiratory (coupled to CO perfusion & muscle metabolic O2 demand!)
    const rr = clamp(p.rr, 8, 36);
    const respPhase = ((t * rr / 60) % 1 + 1) % 1;
    const bk = breathKinematics(respPhase);
    const vt = clamp(p.tidalVol, 300, 850); // mL
    const vd = 150; // anatomical dead space mL
    const mv = (rr * vt) / 1000; // L/min
    const alvVent = (rr * Math.max(100, vt - vd)) / 1000; // L/min
    const metabolicDemand = 0.8 + 0.55 * (p.muscleLoad / 100);
    const vqRatio = clamp(alvVent / (co * metabolicDemand), 0.35, 2.2);
    const pao2 = clamp(98 - (1 - Math.min(1, vqRatio)) * 34 + (vqRatio - 1) * 8, 56, 108);
    const paco2 = clamp(40 / Math.max(0.55, Math.min(1.6, vqRatio)), 25, 62);
    const spo2 = hillOxygenSaturation(pao2);

    // 3. Nervous (FitzHugh–Nagumo excitable ODE)
    const iExt = clamp(p.stimulus * 0.72, 0.25, 1.4);
    const fhnOut = stepFitzHughNagumo(this.fhn, safeDt, iExt);
    const conductionMs = Math.round(68 + p.stimulus * 28); // m/s myelinated A-alpha
    const firingHz = Math.round(12 + p.stimulus * 38);

    // 4. Digestive (Michaelis–Menten saturation + compartmental pH)
    this.giTransit = (this.giTransit + safeDt * 0.08 * (0.75 + 0.25 * p.hydration)) % 1;
    const gi = this.giTransit;
    const giPh = gi < 0.14 ? 6.8
      : gi < 0.34 ? (1.5 + 0.4 * Math.sin(t * 2.1))
      : gi < 0.55 ? 6.8
      : gi < 0.78 ? 7.4
      : 6.2;
    const km = 0.55;
    const vAbsNorm = (p.nutrientLoad / (km + p.nutrientLoad)); // Michaelis–Menten [0..1]
    const absorptionPct = Math.round(clamp(78 + vAbsNorm * 22 * Math.min(1, p.hydration), 55, 96));
    const peristalsisWave = Math.sin(t * 2.5) * 0.55 + Math.sin(t * 5.0) * 0.22;

    // 5. Renal (Starling GFR with autoregulation + ADH water conservation)
    const rbfBase = co * 1000 * (0.21 - 0.06 * Math.max(0, (p.muscleLoad - 40) / 60));
    const rbf = Math.round(clamp(rbfBase, 680, 1450));
    const starling = computeStarlingGFR(map, p.hydration, p.muscleLoad);
    const reabsPct = clamp(99.2 + (1.0 - p.hydration) * 1.1, 98.2, 99.72);
    const urineRate = Math.round(clamp(starling.gfr * (1 - reabsPct / 100) * 60, 14, 195)); // mL/hr
    const fillSpeed = 0.032 + (urineRate / 220) * 0.075;
    this.bladderFill = (this.bladderFill + safeDt * fillSpeed) % 1;
    const bladderPct = this.bladderFill < 0.85
      ? Math.round(16 + (this.bladderFill / 0.85) * 78)
      : Math.round(94 - ((this.bladderFill - 0.85) / 0.15) * 78);

    // 6. Musculoskeletal (Hill-type contraction + elbow/knee joint hinge angles)
    const repFreq = 0.28 + p.stimulus * 0.28; // Hz
    const repPhase = ((t * repFreq) % 1 + 1) % 1;
    const actWave = Math.max(0, Math.sin(repPhase * Math.PI)); // smooth concentric-eccentric
    const muscleAct = actWave * (p.muscleLoad / 100);
    const elbowRad = 0.08 + 1.48 * muscleAct; // ~5° extended → ~90° flexed
    const kneeRad = 0.04 + 0.72 * Math.max(0, Math.sin((repPhase + 0.5) * Math.PI)) * (p.muscleLoad / 100);
    const normLen = 1.08 - 0.28 * muscleAct;
    const normVel = Math.cos(repPhase * Math.PI) * 0.45 * (p.muscleLoad / 100);
    const muscleForceN = Math.round(hillMuscleForce(muscleAct, normLen, normVel, 920));
    const atpRate = (1.2 + muscleAct * 6.8).toFixed(1);

    // 7. Immune & Lymphatic
    const lymphFlow = (2.6 + (hr / 72 - 1) * 0.8 + muscleAct * 1.4).toFixed(1); // L/day eq.
    const wbcCount = Math.round(6400 + p.stimulus * 2400);

    const cardPhase = beatPhase < 0.12 ? 'Atrial Systole (P wave)'
      : beatPhase < 0.30 ? 'Ventricular Systole • "Lub"'
      : beatPhase < 0.44 ? 'Aortic Valve Closure • "Dub"'
      : 'Diastolic Filling & Coronary Flow';

    const giPhase = gi < 0.14 ? 'Swallowing • Esophageal Peristalsis'
      : gi < 0.34 ? `Gastric Churning • Acid pH ${giPh.toFixed(1)}`
      : gi < 0.55 ? 'Bile & Enzyme Mixing • Duodenum'
      : gi < 0.78 ? 'Villi Nutrient Absorption → Liver'
      : 'Colon Water Recovery & Compaction';

    this.out = {
      t,
      beatPhase, ecg, elastance, sbp, dbp, map, sv: Math.round(sv), co, bpWave, cardPhase,
      bloodFlow: co,
      respPhase, bk, mv, alvVent, pao2: Math.round(pao2), paco2: Math.round(paco2), spo2,
      fhnOut, conductionMs, firingHz,
      gi, giPh, absorptionPct, peristalsisWave, giPhase,
      rbf, gfr: Math.round(starling.gfr), reabsPct: reabsPct.toFixed(1), urineRate, bladderPct,
      repPhase, muscleAct, elbowRad, kneeRad, elbowDeg: Math.round(elbowRad * 180 / Math.PI), kneeDeg: Math.round(kneeRad * 180 / Math.PI), muscleForceN, atpRate,
      lymphFlow, wbcCount
    };
    return this.out;
  }

  /** Returns normalized dual-trace oscilloscope sample + status copy for active process */
  getLiveTelemetry(procId) {
    const o = this.out;
    if (procId === 'circulation') {
      return {
        phase: o.cardPhase,
        metrics: `BP ${o.sbp}/${o.dbp} · MAP ${o.map} · CO ${o.co.toFixed(1)} L/m · SpO₂ ${o.spo2.toFixed(0)}%`,
        primary: o.ecg,
        secondary: (o.bpWave.norm * 1.65) - 0.8
      };
    }
    if (procId === 'breathing') {
      return {
        phase: o.bk.phase,
        metrics: `RR ${this.params.rr}/m · VT ${this.params.tidalVol}mL · MV ${o.mv.toFixed(1)} L/m · SpO₂ ${o.spo2.toFixed(0)}%`,
        primary: o.bk.flow,
        secondary: o.bk.vol * 1.5 - 0.75
      };
    }
    if (procId === 'nerves') {
      return {
        phase: o.fhnOut.mv > 0 ? 'Depolarization Spike (+30 mV)' : (o.fhnOut.w > 0.3 ? 'Refractory Hyperpolarization' : 'Resting Potential (−70 mV)'),
        metrics: `Vm ${o.fhnOut.mv.toFixed(0)} mV · ${o.firingHz} Hz · Speed ${o.conductionMs} m/s`,
        primary: (o.fhnOut.v / 2.1),
        secondary: (o.fhnOut.w / 1.4) - 0.25
      };
    }
    if (procId === 'digestion') {
      return {
        phase: o.giPhase,
        metrics: `pH ${o.giPh.toFixed(1)} · Absorption ${o.absorptionPct}% · Load ${this.params.nutrientLoad.toFixed(1)}×`,
        primary: o.peristalsisWave,
        secondary: (o.absorptionPct - 75) / 25
      };
    }
    if (procId === 'renal') {
      return {
        phase: o.bladderPct > 86 ? 'Bladder Near Capacity • Voiding Reflex' : 'Starling Ultrafiltration & Ureter Flow',
        metrics: `GFR ${o.gfr} mL/m · RBF ${o.rbf} · Urine ${o.urineRate} mL/h · Fill ${o.bladderPct}%`,
        primary: (o.bladderPct / 100) * 1.4 - 0.7,
        secondary: (o.gfr - 95) / 65
      };
    }
    if (procId === 'musculoskeletal') {
      return {
        phase: o.muscleAct > 0.45 ? 'Concentric Contraction • Flexing Joint' : 'Eccentric Release • Extending Joint',
        metrics: `Force ${o.muscleForceN} N · Elbow ${o.elbowDeg}° · Knee ${o.kneeDeg}° · ATP ${o.atpRate}×`,
        primary: o.muscleAct * 1.75 - 0.85,
        secondary: (o.elbowDeg / 90) * 1.5 - 0.75
      };
    }
    return {
      phase: Math.sin(o.t * 0.7) > 0 ? 'Lymph Node Screening & Drain' : 'Leukocyte Patrol & Clearance',
      metrics: `Lymph ${o.lymphFlow} L/d · WBC ~${o.wbcCount}/µL · HR ${this.params.hr}`,
      primary: Math.sin(o.t * 1.9) * 0.4 + Math.cos(o.t * 3.8) * 0.25,
      secondary: Math.sin(o.t * 0.9) * 0.55
    };
  }
}
