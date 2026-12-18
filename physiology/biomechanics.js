/* ============================================================================
 * physiology/biomechanics.js
 * Pure Three.js anatomical cutaway profiles, pivot-anchored organ deformation,
 * and true joint-hinge limb kinematics (elbow & knee flexion/extension).
 * ============================================================================ */

import * as THREE from 'three';

export const PROCESS_CUTAWAYS = {
  circulation: {
    forceShow: new Set([
      'heart', 'aorta', 'coronary_arteries', 'pulmonary_vessels',
      'vena_cava_superior', 'vena_cava_inferior', 'carotid_l', 'carotid_r',
      'arteries_thorax', 'veins_thorax', 'arteries_abdomen', 'veins_abdomen',
      'arteries_arm_l', 'arteries_arm_r', 'arteries_leg_l', 'arteries_leg_r',
      'veins_arm_l', 'veins_arm_r', 'veins_leg_l', 'veins_leg_r'
    ]),
    fade: {
      ribs_l: 0.12, ribs_r: 0.12, sternum: 0.10, clavicle_l: 0.22, clavicle_r: 0.22,
      lung_l: 0.17, lung_r: 0.17, thymus: 0.12, liver: 0.32, stomach: 0.22,
      small_intestine: 0.18, colon: 0.18
    }
  },
  breathing: {
    forceShow: new Set(['diaphragm', 'trachea', 'bronchi', 'larynx', 'pharynx', 'lung_l', 'lung_r', 'pulmonary_vessels']),
    fade: {
      ribs_l: 0.22, ribs_r: 0.22, sternum: 0.18, clavicle_l: 0.25, clavicle_r: 0.25,
      heart: 0.38, pulmonary_vessels: 0.55, liver: 0.26, stomach: 0.20,
      small_intestine: 0.15, colon: 0.15
    }
  },
  digestion: {
    forceShow: new Set(['pharynx', 'esophagus', 'stomach', 'liver', 'gallbladder', 'pancreas', 'small_intestine', 'colon', 'appendix']),
    fade: {
      ribs_l: 0.13, ribs_r: 0.13, sternum: 0.10, lung_l: 0.16, lung_r: 0.16,
      heart: 0.22, liver: 0.36, stomach: 0.44, small_intestine: 0.44, colon: 0.50
    }
  },
  nerves: {
    forceShow: new Set(['brain', 'cerebellum', 'brainstem', 'spinal_cord', 'cranial_nerves']),
    fade: {
      skull: 0.22, mandible: 0.24, spine_cervical: 0.28, spine_thoracic: 0.28, spine_lumbar: 0.28,
      ribs_l: 0.14, ribs_r: 0.14, sternum: 0.12, pelvis: 0.20,
      lung_l: 0.18, lung_r: 0.18, heart: 0.24, liver: 0.22, stomach: 0.18, small_intestine: 0.16, colon: 0.16
    }
  },
  renal: {
    forceShow: new Set(['kidney_l', 'kidney_r', 'ureter_l', 'ureter_r', 'bladder', 'aorta', 'vena_cava_inferior', 'adrenal_l', 'adrenal_r']),
    fade: {
      ribs_l: 0.14, ribs_r: 0.14, sternum: 0.10, pelvis: 0.22,
      small_intestine: 0.12, colon: 0.12, stomach: 0.16, liver: 0.24,
      lung_l: 0.16, lung_r: 0.16, bladder: 0.48, kidney_l: 0.72, kidney_r: 0.72
    }
  },
  musculoskeletal: {
    forceShow: new Set([
      'upper_arm_muscles_l', 'upper_arm_muscles_r', 'forearm_muscles_l', 'forearm_muscles_r',
      'quadriceps_l', 'quadriceps_r', 'hamstrings_l', 'hamstrings_r', 'calf_l', 'calf_r',
      'humerus_l', 'humerus_r', 'forearm_l', 'forearm_r', 'hand_l', 'hand_r',
      'femur_l', 'femur_r', 'lower_leg_l', 'lower_leg_r', 'foot_l', 'foot_r',
      'pelvis', 'ribs_l', 'ribs_r', 'clavicle_l', 'clavicle_r', 'shoulder_muscles_l', 'shoulder_muscles_r'
    ]),
    fade: {
      heart: 0.20, lung_l: 0.16, lung_r: 0.16, liver: 0.18, stomach: 0.16,
      small_intestine: 0.14, colon: 0.14, ribs_l: 0.42, ribs_r: 0.42,
      upper_arm_muscles_l: 0.88, upper_arm_muscles_r: 0.88,
      quadriceps_l: 0.88, quadriceps_r: 0.88
    }
  },
  immune: {
    forceShow: new Set(['thymus', 'spleen', 'heart', 'aorta', 'vena_cava_superior', 'vena_cava_inferior']),
    fade: {
      ribs_l: 0.16, ribs_r: 0.16, sternum: 0.14, pelvis: 0.20,
      lung_l: 0.20, lung_r: 0.20, liver: 0.30, stomach: 0.20, small_intestine: 0.22, colon: 0.22
    }
  }
};

const _tmpVec = new THREE.Vector3();
const _tmpQuat = new THREE.Quaternion();
const _xAxis = new THREE.Vector3(1, 0, 0);

/** Scale a mesh smoothly around its true anatomical bounding-box center/anchor */
export function applyPivotTransform(mesh, sx, sy, sz, dx = 0, dy = 0, dz = 0, anchorY = 0.5) {
  const bp = mesh.userData.basePos;
  const bs = mesh.userData.baseScale;
  const lb = mesh.userData.localBox;
  const lc = mesh.userData.localCenter;
  if (!bp || !bs || !lb || !lc) return;
  const py = lb.min.y + (lb.max.y - lb.min.y) * anchorY;
  mesh.scale.set(bs.x * sx, bs.y * sy, bs.z * sz);
  mesh.position.set(
    bp.x + lc.x * (1 - sx) * bs.x + dx,
    bp.y + py * (1 - sy) * bs.y + dy,
    bp.z + lc.z * (1 - sz) * bs.z + dz
  );
}

/** Rotate a limb mesh cleanly around an anatomical joint pivot (in parent/local space) */
export function applyJointHinge(mesh, pivotWorld, angleRad) {
  const bp = mesh.userData.basePos;
  const bq = mesh.userData.baseQuat;
  if (!bp || !bq || !pivotWorld) return;
  _tmpQuat.setFromAxisAngle(_xAxis, angleRad);
  // Rotate base position around pivotWorld
  _tmpVec.copy(bp).sub(pivotWorld).applyQuaternion(_tmpQuat).add(pivotWorld);
  mesh.position.copy(_tmpVec);
  mesh.quaternion.copy(_tmpQuat).multiply(bq);
}

export function resetMeshTransform(mesh) {
  if (mesh.userData.basePos) mesh.position.copy(mesh.userData.basePos);
  if (mesh.userData.baseScale) mesh.scale.copy(mesh.userData.baseScale);
  if (mesh.userData.baseQuat) mesh.quaternion.copy(mesh.userData.baseQuat);
}

/** Apply synchronized organ deformations & highlights from CoupledPhysiologyEngine output */
export function applyPhysiologyBiomechanics(loaded, activeProc, out, selectedKey, hoveredKey) {
  const mm = loaded.meshMap;
  const lm = loaded.landmarks;
  const notFocused = (k) => selectedKey !== k && hoveredKey !== k;

  // 1. Heartbeat (Time-varying elastance lub-dub contraction)
  const heartMs = mm['heart'];
  if (heartMs) {
    const hs = activeProc === 'circulation' ? 1.0 : 0.62;
    const sc = 1.0 - 0.088 * out.elastance * hs;
    const sy = 1.0 - 0.058 * out.elastance * hs;
    heartMs.forEach(m => {
      applyPivotTransform(m, sc, sy, sc, 0, -0.002 * out.elastance * hs, 0.002 * out.elastance * hs, 0.62);
      if (notFocused('heart')) {
        const g = 0.34 * out.elastance * (activeProc === 'circulation' ? 1.3 : 0.7);
        m.material.emissive.setRGB(g * 1.15, g * 0.07, g * 0.09);
        m.material.emissiveIntensity = 1;
      }
    });
  }

  // 2. Aorta Windkessel pressure dilation
  const aortaMs = mm['aorta'];
  if (aortaMs) {
    const ap = 1.0 + 0.048 * out.bpWave.norm * (activeProc === 'circulation' ? 1.0 : 0.35);
    aortaMs.forEach(m => {
      applyPivotTransform(m, ap, 1.0, ap, 0, 0, 0, 0.75);
      if (notFocused('aorta')) {
        const g = 0.24 * out.bpWave.norm * (activeProc === 'circulation' ? 1.25 : 0.5);
        m.material.emissive.setRGB(g, g * 0.04, g * 0.05);
        m.material.emissiveIntensity = 1;
      }
    });
  }

  const corMs = mm['coronary_arteries'];
  if (corMs && activeProc === 'circulation') {
    const g = 0.34 * (out.beatPhase > 0.42 ? 1.0 : 0.32);
    corMs.forEach(m => {
      if (notFocused('coronary_arteries')) {
        m.material.emissive.setRGB(g, g * 0.05, g * 0.06);
        m.material.emissiveIntensity = 1;
      }
    });
  }

  // 3. Respiratory lungs, diaphragm flattening & ribcage bucket-handle flare
  const breathAmp = activeProc === 'breathing' ? 1.0 : 0.25;
  const vol = out.bk.vol;
  for (const lk of ['lung_l', 'lung_r']) {
    const ms = mm[lk];
    if (!ms) continue;
    ms.forEach(m => {
      applyPivotTransform(m, 1.0 + 0.088 * vol * breathAmp, 1.0 + 0.068 * vol * breathAmp, 1.0 + 0.095 * vol * breathAmp, 0, 0, 0, 0.84);
      if (notFocused(lk)) {
        const oxy = vol * (activeProc === 'breathing' ? 0.28 : 0.05);
        m.material.emissive.setRGB(oxy * 0.55, oxy * 0.85, oxy * 1.05);
        m.material.emissiveIntensity = 1;
      }
    });
  }
  const diaMs = mm['diaphragm'];
  if (diaMs && activeProc === 'breathing') {
    diaMs.forEach(m => {
      applyPivotTransform(m, 1.0 + 0.032 * vol, 1.0 - 0.24 * vol, 1.0 + 0.035 * vol, 0, -0.026 * vol, 0, 0.35);
      if (notFocused('diaphragm')) {
        const dg = 0.24 * Math.max(0, out.bk.flow);
        m.material.emissive.setRGB(dg * 1.2, dg * 0.28, dg * 0.24);
        m.material.emissiveIntensity = 1;
      }
    });
  }
  if (activeProc === 'breathing') {
    for (const rk of ['ribs_l', 'ribs_r', 'sternum']) {
      const rm = mm[rk];
      if (!rm) continue;
      rm.forEach(m => applyPivotTransform(m, 1.0 + 0.035 * vol, 1.0, 1.0 + 0.044 * vol, 0, 0.011 * vol, 0.008 * vol, 0.65));
    }
  }

  // 4. Digestive peristalsis
  if (activeProc === 'digestion') {
    const stMs = mm['stomach'];
    if (stMs) {
      const ch = Math.sin(out.t * 2.1);
      stMs.forEach(m => applyPivotTransform(m, 1.0 + 0.042 * ch, 1.0 - 0.028 * ch, 1.0 + 0.036 * Math.cos(out.t * 2.1), 0, 0, 0, 0.55));
    }
    const siMs = mm['small_intestine'];
    if (siMs) {
      const sg = Math.sin(out.t * 2.8);
      siMs.forEach(m => applyPivotTransform(m, 1.0 + 0.018 * sg, 1.0 + 0.014 * Math.cos(out.t * 2.8), 1.0 + 0.018 * sg, 0, 0, 0, 0.5));
    }
  }

  // 5. Renal bladder filling compliance
  if (activeProc === 'renal') {
    const fp = out.bladderPct / 100;
    const blMs = mm['bladder'];
    if (blMs) {
      const s = 0.90 + 0.26 * fp;
      blMs.forEach(m => applyPivotTransform(m, s, 0.88 + 0.28 * fp, s, 0, 0, 0, 0.22));
    }
  }

  // 6. Musculoskeletal: Hill-type biceps/quadriceps contraction + real elbow/knee joint hinges!
  if (activeProc === 'musculoskeletal') {
    const act = out.muscleAct;
    // Bulge biceps/upper arm muscles and glow with contraction force
    for (const mk of ['upper_arm_muscles_l', 'upper_arm_muscles_r']) {
      const ms = mm[mk];
      if (!ms) continue;
      ms.forEach(m => {
        applyPivotTransform(m, 1.0 + 0.14 * act, 1.0 - 0.05 * act, 1.0 + 0.18 * act, 0, 0.012 * act, 0, 0.72);
        if (notFocused(mk)) {
          m.material.emissive.setRGB(0.36 * act, 0.07 * act, 0.08 * act);
          m.material.emissiveIntensity = 1;
        }
      });
    }
    for (const qk of ['quadriceps_l', 'quadriceps_r']) {
      const ms = mm[qk];
      if (!ms) continue;
      ms.forEach(m => {
        applyPivotTransform(m, 1.0 + 0.09 * act, 1.0 - 0.03 * act, 1.0 + 0.12 * act, 0, 0, 0, 0.65);
        if (notFocused(qk)) {
          m.material.emissive.setRGB(0.30 * act, 0.08 * act, 0.06 * act);
          m.material.emissiveIntensity = 1;
        }
      });
    }
    // Flex real forearm + hand + forearm muscles around true elbow joint centers!
    const elbowL = lm && lm['elbow_l'] ? lm['elbow_l'].center : (lm && lm['forearm_l'] ? new THREE.Vector3(lm['forearm_l'].center.x, lm['forearm_l'].max.y, lm['forearm_l'].center.z) : null);
    const elbowR = lm && lm['elbow_r'] ? lm['elbow_r'].center : (lm && lm['forearm_r'] ? new THREE.Vector3(lm['forearm_r'].center.x, lm['forearm_r'].max.y, lm['forearm_r'].center.z) : null);
    if (elbowL) {
      for (const fk of ['forearm_l', 'hand_l', 'forearm_muscles_l', 'hand_muscles_l']) {
        if (mm[fk]) mm[fk].forEach(m => applyJointHinge(m, elbowL, -out.elbowRad * 0.72));
      }
    }
    if (elbowR) {
      for (const fk of ['forearm_r', 'hand_r', 'forearm_muscles_r', 'hand_muscles_r']) {
        if (mm[fk]) mm[fk].forEach(m => applyJointHinge(m, elbowR, -out.elbowRad * 0.72));
      }
    }
    // Gentle knee flexion around real knee joint centers!
    const kneeL = lm && lm['knee_l'] ? lm['knee_l'].center : null;
    const kneeR = lm && lm['knee_r'] ? lm['knee_r'].center : null;
    if (kneeL) {
      for (const lk of ['lower_leg_l', 'foot_l', 'calf_l', 'shin_muscles_l']) {
        if (mm[lk]) mm[lk].forEach(m => applyJointHinge(m, kneeL, out.kneeRad * 0.55));
      }
    }
    if (kneeR) {
      for (const lk of ['lower_leg_r', 'foot_r', 'calf_r', 'shin_muscles_r']) {
        if (mm[lk]) mm[lk].forEach(m => applyJointHinge(m, kneeR, out.kneeRad * 0.55));
      }
    }
  }

  // 7. Nervous cortical synapse pulse synced to FitzHugh–Nagumo spikes!
  if (activeProc === 'nerves') {
    const brainMs = mm['brain'];
    if (brainMs) {
      const spk = Math.max(0, (out.fhnOut.v + 0.5) / 2.2);
      brainMs.forEach(m => {
        if (notFocused('brain')) {
          m.material.emissive.setRGB(0.18 * spk, 0.44 * spk, 0.58 * spk);
          m.material.emissiveIntensity = 1;
        }
      });
    }
  }

  // 8. Immune thymus & spleen pulse
  if (activeProc === 'immune') {
    for (const ik of ['thymus', 'spleen']) {
      const im = mm[ik];
      if (!im) continue;
      const p = 0.14 + 0.18 * (0.5 + 0.5 * Math.sin(out.t * 2.2 + (ik === 'spleen' ? 1.5 : 0)));
      im.forEach(m => {
        if (notFocused(ik)) {
          m.material.emissive.setRGB(p * 0.65, p * 0.48, p * 1.15);
          m.material.emissiveIntensity = 1;
        }
      });
    }
  }
}
