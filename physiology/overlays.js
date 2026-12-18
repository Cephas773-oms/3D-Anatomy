/* ============================================================================
 * physiology/overlays.js
 * Reusable Three.js procedural geometries, soft volumetric glow textures, and
 * landmark-locked anatomical flow definitions for all 7 physiological systems.
 * ============================================================================ */

import * as THREE from 'three';

export function makeSoftGlowTexture(stops) {
  const cv = document.createElement('canvas');
  cv.width = 64; cv.height = 64;
  const ctx = cv.getContext('2d');
  const g = ctx.createRadialGradient(32, 32, 0, 32, 32, 32);
  stops.forEach(([off, col]) => g.addColorStop(off, col));
  ctx.fillStyle = g;
  ctx.fillRect(0, 0, 64, 64);
  const tex = new THREE.CanvasTexture(cv);
  tex.needsUpdate = true;
  return tex;
}

/** Authentic biconcave discoid human Red Blood Cell (Erythrocyte) LatheGeometry */
export function makeErythrocyteGeometry() {
  const pts = [];
  const rMax = 0.0082;
  for (let i = 0; i <= 14; i++) {
    const a = (i / 14) * Math.PI;
    const sinA = Math.sin(a);
    const cosA = Math.cos(a);
    const r = rMax * sinA;
    const h = 0.0031 * cosA * (0.28 + 0.92 * sinA * sinA);
    pts.push(new THREE.Vector2(Math.max(0.0002, r), h));
  }
  const geo = new THREE.LatheGeometry(pts, 14);
  geo.rotateX(Math.PI / 2);
  return geo;
}

function lmCenter(lm, key, fx, fy, fz, s) {
  if (lm && lm[key]) return lm[key].center.clone();
  return new THREE.Vector3(fx, fy * s, fz);
}

function lmPoint(lm, key, tx, ty, tz, fx, fy, fz, s) {
  if (lm && lm[key]) {
    const b = lm[key];
    return new THREE.Vector3(
      b.min.x + b.size.x * tx,
      b.min.y + b.size.y * ty,
      b.min.z + b.size.z * tz
    );
  }
  return new THREE.Vector3(fx, fy * s, fz);
}

export function buildRealisticProcessConfig(processId, lm, sex) {
  const s = sex === 'female' ? 0.925 : 1.0;
  const C = (k, x, y, z) => lmCenter(lm, k, x, y, z, s);
  const P = (k, tx, ty, tz, x, y, z) => lmPoint(lm, k, tx, ty, tz, x, y, z, s);

  const heart = C('heart', 0.015, 1.25, 0.03);
  const aortaTop = P('aorta', 0.5, 0.92, 0.55, 0.01, 1.35, 0.02);
  const aortaMid = P('aorta', 0.5, 0.45, 0.4, 0.0, 1.15, -0.02);
  const aortaBot = P('aorta', 0.5, 0.08, 0.5, 0.0, 0.92, -0.01);
  const svcTop = P('vena_cava_superior', 0.5, 0.85, 0.5, -0.02, 1.38, 0.02);
  const ivcBot = P('vena_cava_inferior', 0.5, 0.12, 0.5, -0.02, 0.92, 0.0);
  const lungL = C('lung_l', 0.085, 1.27, 0.01);
  const lungR = C('lung_r', -0.085, 1.27, 0.01);
  const brain = C('brain', 0.0, 1.59, 0.01);
  const brainstem = C('brainstem', 0.0, 1.48, -0.01);
  const tracheaTop = P('trachea', 0.5, 0.92, 0.55, 0.0, 1.45, 0.03);
  const tracheaCarina = P('trachea', 0.5, 0.08, 0.5, 0.0, 1.34, 0.02);
  const mouth = P('pharynx', 0.5, 0.65, 0.95, 0.0, 1.52, 0.09);
  const handL = C('hand_l', 0.28, 0.88, 0.02);
  const handR = C('hand_r', -0.28, 0.88, 0.02);
  const elbowL = C('elbow_l', 0.22, 1.13, 0.0);
  const elbowR = C('elbow_r', -0.22, 1.13, 0.0);
  const shoulderL = C('shoulder_l', 0.17, 1.39, 0.0);
  const shoulderR = C('shoulder_r', -0.17, 1.39, 0.0);
  const footL = C('foot_l', 0.09, 0.07, 0.02);
  const footR = C('foot_r', -0.09, 0.07, 0.02);
  const kneeL = C('knee_l', 0.09, 0.48, 0.01);
  const kneeR = C('knee_r', -0.09, 0.48, 0.01);
  const hipL = C('hip_l', 0.09, 0.88, 0.0);
  const hipR = C('hip_r', -0.09, 0.88, 0.0);

  const streams = [];
  const clouds = [];
  let bladder = null;

  if (processId === 'circulation') {
    const lvOut = heart.clone().add(new THREE.Vector3(0.018, 0.015, 0.01));
    const raIn = heart.clone().add(new THREE.Vector3(-0.022, 0.01, 0.015));
    const rvOut = heart.clone().add(new THREE.Vector3(0.0, 0.025, 0.025));

    streams.push(
      { kind: 'rbc', color: 0xcf142b, count: 10, speed: 0.34, size: 1.0, pts: [lvOut, aortaTop, C('carotid_l', 0.03, 1.47, 0.015), P('brain', 0.65, 0.45, 0.5, 0.035, 1.59, 0.01)] },
      { kind: 'rbc', color: 0xcf142b, count: 10, speed: 0.34, size: 1.0, pts: [lvOut, aortaTop, C('carotid_r', -0.03, 1.47, 0.015), P('brain', 0.35, 0.45, 0.5, -0.035, 1.59, 0.01)] },
      { kind: 'rbc', color: 0xcf142b, count: 18, speed: 0.28, size: 1.05, pts: [lvOut, aortaTop, aortaMid, aortaBot, hipL, kneeL, footL] },
      { kind: 'rbc', color: 0xcf142b, count: 18, speed: 0.28, size: 1.05, pts: [lvOut, aortaTop, aortaMid, aortaBot, hipR, kneeR, footR] },
      { kind: 'rbc', color: 0xcf142b, count: 11, speed: 0.30, size: 0.95, pts: [lvOut, aortaTop, shoulderL, elbowL, handL] },
      { kind: 'rbc', color: 0xcf142b, count: 11, speed: 0.30, size: 0.95, pts: [lvOut, aortaTop, shoulderR, elbowR, handR] },
      { kind: 'rbc', color: 0x2b55a8, count: 15, speed: 0.24, size: 0.98, pts: [footL.clone().add(new THREE.Vector3(0.012, 0, -0.01)), kneeL.clone().add(new THREE.Vector3(0.012, 0, -0.01)), hipL.clone().add(new THREE.Vector3(0.01, 0, -0.008)), ivcBot, raIn] },
      { kind: 'rbc', color: 0x2b55a8, count: 15, speed: 0.24, size: 0.98, pts: [footR.clone().add(new THREE.Vector3(-0.012, 0, -0.01)), kneeR.clone().add(new THREE.Vector3(-0.012, 0, -0.01)), hipR.clone().add(new THREE.Vector3(-0.01, 0, -0.008)), ivcBot, raIn] },
      { kind: 'rbc', color: 0x2b55a8, count: 9, speed: 0.26, size: 0.92, pts: [P('brain', 0.3, 0.35, 0.45, -0.04, 1.57, 0.0), svcTop, raIn] },
      { kind: 'rbc', color: 0x3b66c4, endColor: 0xe61c34, count: 9, speed: 0.36, size: 0.98, pts: [rvOut, lungL.clone().add(new THREE.Vector3(-0.02, 0.02, 0.01)), lungL, lvOut] },
      { kind: 'rbc', color: 0x3b66c4, endColor: 0xe61c34, count: 9, speed: 0.36, size: 0.98, pts: [rvOut, lungR.clone().add(new THREE.Vector3(0.02, 0.02, 0.01)), lungR, lvOut] }
    );
    clouds.push(
      { kind: 'alveoli', center: lungL, spread: new THREE.Vector3(0.055, 0.11, 0.065), count: 18, color: 0xff4d6d, size: 0.022 },
      { kind: 'alveoli', center: lungR, spread: new THREE.Vector3(0.055, 0.11, 0.065), count: 18, color: 0xff4d6d, size: 0.022 }
    );
  } else if (processId === 'breathing') {
    const lApex = P('lung_l', 0.45, 0.72, 0.55, 0.075, 1.31, 0.015);
    const lMid = P('lung_l', 0.55, 0.42, 0.55, 0.095, 1.24, 0.02);
    const lBase = P('lung_l', 0.60, 0.16, 0.55, 0.105, 1.17, 0.015);
    const rApex = P('lung_r', 0.55, 0.72, 0.55, -0.075, 1.31, 0.015);
    const rMid = P('lung_r', 0.45, 0.42, 0.55, -0.095, 1.24, 0.02);
    const rBase = P('lung_r', 0.40, 0.16, 0.55, -0.105, 1.17, 0.015);
    const nostril = mouth.clone().add(new THREE.Vector3(0, 0.025, 0.03));

    streams.push(
      { kind: 'air', count: 14, size: 0.032, pts: [nostril, mouth, tracheaTop, tracheaCarina, lApex, lMid] },
      { kind: 'air', count: 14, size: 0.032, pts: [nostril, mouth, tracheaTop, tracheaCarina, lMid, lBase] },
      { kind: 'air', count: 14, size: 0.032, pts: [nostril, mouth, tracheaTop, tracheaCarina, rApex, rMid] },
      { kind: 'air', count: 14, size: 0.032, pts: [nostril, mouth, tracheaTop, tracheaCarina, rMid, rBase] }
    );
    clouds.push(
      { kind: 'alveoli', center: lungL, spread: new THREE.Vector3(0.068, 0.125, 0.072), count: 38, color: 0x38bdf8, altColor: 0xf9a8d4, size: 0.028 },
      { kind: 'alveoli', center: lungR, spread: new THREE.Vector3(0.068, 0.125, 0.072), count: 38, color: 0x38bdf8, altColor: 0xf9a8d4, size: 0.028 }
    );
  } else if (processId === 'digestion') {
    const esoTop = P('esophagus', 0.5, 0.92, 0.5, 0.0, 1.41, 0.0);
    const esoMid = C('esophagus', 0.0, 1.29, -0.005);
    const stTop = P('stomach', 0.35, 0.88, 0.55, 0.025, 1.14, 0.03);
    const stMid = C('stomach', 0.055, 1.09, 0.04);
    const stBot = P('stomach', 0.72, 0.14, 0.55, 0.02, 1.04, 0.03);
    const duo = P('small_intestine', 0.35, 0.88, 0.55, -0.025, 1.04, 0.035);
    const si = lm && lm['small_intestine'];
    const co = lm && lm['colon'];
    const siPt = (tx, ty, tz) => si ? P('small_intestine', tx, ty, tz, 0, 0.96, 0.04) : new THREE.Vector3((tx - 0.5) * 0.14, (0.90 + ty * 0.13) * s, 0.045);
    const coPt = (tx, ty, tz) => co ? P('colon', tx, ty, tz, 0, 0.98, 0.035) : new THREE.Vector3((tx - 0.5) * 0.18, (0.88 + ty * 0.19) * s, 0.04);

    streams.push(
      { kind: 'chyme', count: 36, speed: 0.11, size: 0.026, pts: [
        mouth, esoTop, esoMid, stTop, stMid, stBot, duo,
        siPt(0.75, 0.72, 0.6), siPt(0.22, 0.56, 0.6), siPt(0.76, 0.38, 0.6), siPt(0.28, 0.20, 0.58), siPt(0.68, 0.15, 0.55),
        coPt(0.14, 0.20, 0.5), coPt(0.14, 0.82, 0.55), coPt(0.50, 0.88, 0.65), coPt(0.86, 0.82, 0.55),
        coPt(0.86, 0.22, 0.5), coPt(0.52, 0.08, 0.42)
      ] },
      { kind: 'droplet', color: 0x34d399, count: 10, speed: 0.26, size: 0.017, pts: [C('gallbladder', -0.055, 1.09, 0.04), P('liver', 0.38, 0.18, 0.55, -0.045, 1.07, 0.04), duo] },
      { kind: 'droplet', color: 0xbef264, count: 9, speed: 0.28, size: 0.016, pts: [C('pancreas', 0.015, 1.06, 0.01), duo] },
      { kind: 'droplet', color: 0xfde047, count: 16, speed: 0.22, size: 0.014, pts: [siPt(0.5, 0.55, 0.55), siPt(0.38, 0.80, 0.5), P('liver', 0.45, 0.35, 0.55, -0.05, 1.12, 0.03)] }
    );
    clouds.push(
      { kind: 'chymeSwirl', center: stMid, spread: new THREE.Vector3(0.035, 0.042, 0.030), count: 22, color: 0xf59e0b, altColor: 0xfde047, size: 0.022 }
    );
  } else if (processId === 'nerves') {
    const cordMid = P('spinal_cord', 0.5, 0.52, 0.5, 0.0, 1.22, -0.035);
    const cordBot = P('spinal_cord', 0.5, 0.08, 0.5, 0.0, 0.94, -0.035);
    streams.push(
      { kind: 'spark', color: 0xe0f2fe, tail: 0x00e5ff, count: 9, speed: 0.58, size: 0.028, pts: [brain, brainstem, cordMid, shoulderL, elbowL, handL] },
      { kind: 'spark', color: 0xe0f2fe, tail: 0x00e5ff, count: 9, speed: 0.58, size: 0.028, pts: [brain, brainstem, cordMid, shoulderR, elbowR, handR] },
      { kind: 'spark', color: 0xfef9c3, tail: 0x84cc16, count: 11, speed: 0.52, size: 0.028, pts: [brain, brainstem, cordMid, cordBot, hipL, kneeL, footL] },
      { kind: 'spark', color: 0xfef9c3, tail: 0x84cc16, count: 11, speed: 0.52, size: 0.028, pts: [brain, brainstem, cordMid, cordBot, hipR, kneeR, footR] },
      { kind: 'spark', color: 0xffffff, tail: 0x38bdf8, count: 8, speed: 0.62, size: 0.025, pts: [handL, shoulderL, brainstem, brain.clone().add(new THREE.Vector3(0.02, 0.02, 0.01))] },
      { kind: 'spark', color: 0xffffff, tail: 0x38bdf8, count: 9, speed: 0.56, size: 0.025, pts: [footR, kneeR, hipR, cordBot, cordMid, brainstem, brain.clone().add(new THREE.Vector3(-0.02, 0.02, 0.01))] }
    );
    clouds.push(
      { kind: 'synapse', center: brain, spread: new THREE.Vector3(0.068, 0.055, 0.072), count: 34, color: 0x00e5ff, altColor: 0xffffff, size: 0.024 }
    );
  } else if (processId === 'renal') {
    const kidL = C('kidney_l', 0.062, 1.07, -0.02);
    const kidR = C('kidney_r', -0.062, 1.08, -0.02);
    const uMidL = C('ureter_l', 0.045, 0.94, 0.005);
    const uMidR = C('ureter_r', -0.045, 0.94, 0.005);
    const bl = C('bladder', 0.0, 0.84, 0.045);

    streams.push(
      { kind: 'rbc', color: 0xd91a34, count: 8, speed: 0.36, size: 0.92, pts: [aortaTop, aortaMid, kidL] },
      { kind: 'rbc', color: 0xd91a34, count: 8, speed: 0.36, size: 0.92, pts: [aortaTop, aortaMid, kidR] },
      { kind: 'droplet', color: 0xfacc15, count: 9, speed: 0.24, size: 0.018, pts: [kidL.clone().add(new THREE.Vector3(-0.01, -0.015, 0.01)), uMidL, bl] },
      { kind: 'droplet', color: 0xfacc15, count: 9, speed: 0.24, size: 0.018, pts: [kidR.clone().add(new THREE.Vector3(0.01, -0.015, 0.01)), uMidR, bl] }
    );
    clouds.push(
      { kind: 'alveoli', center: kidL, spread: new THREE.Vector3(0.026, 0.042, 0.024), count: 20, color: 0x38bdf8, altColor: 0xfacc15, size: 0.018 },
      { kind: 'alveoli', center: kidR, spread: new THREE.Vector3(0.026, 0.042, 0.024), count: 20, color: 0x38bdf8, altColor: 0xfacc15, size: 0.018 }
    );
    bladder = { center: bl, maxR: lm && lm['bladder'] ? Math.min(0.036, Math.max(0.022, lm['bladder'].size.x * 0.38)) : 0.028 };
  } else if (processId === 'musculoskeletal') {
    const cordMid = P('spinal_cord', 0.5, 0.52, 0.5, 0.0, 1.22, -0.035);
    const armML = C('upper_arm_muscles_l', 0.19, 1.25, 0.01);
    const armMR = C('upper_arm_muscles_r', -0.19, 1.25, 0.01);
    const quadL = C('quadriceps_l', 0.09, 0.68, 0.03);
    const quadR = C('quadriceps_r', -0.09, 0.68, 0.03);
    streams.push(
      // Motor command sparks from CNS -> contracting biceps & quadriceps
      { kind: 'spark', color: 0xfef08a, tail: 0xfb7185, count: 7, speed: 0.56, size: 0.026, pts: [brain, brainstem, cordMid, shoulderL, armML] },
      { kind: 'spark', color: 0xfef08a, tail: 0xfb7185, count: 7, speed: 0.56, size: 0.026, pts: [brain, brainstem, cordMid, shoulderR, armMR] },
      { kind: 'spark', color: 0xfef08a, tail: 0xf59e0b, count: 8, speed: 0.48, size: 0.025, pts: [cordMid, hipL, quadL] },
      { kind: 'spark', color: 0xfef08a, tail: 0xf59e0b, count: 8, speed: 0.48, size: 0.025, pts: [cordMid, hipR, quadR] }
    );
    clouds.push(
      { kind: 'nodes', center: elbowL, spread: new THREE.Vector3(0.02, 0.02, 0.02), count: 6, color: 0xf59e0b, size: 0.032 },
      { kind: 'nodes', center: elbowR, spread: new THREE.Vector3(0.02, 0.02, 0.02), count: 6, color: 0xf59e0b, size: 0.032 },
      { kind: 'nodes', center: kneeL, spread: new THREE.Vector3(0.022, 0.022, 0.022), count: 6, color: 0xfb7185, size: 0.034 },
      { kind: 'nodes', center: kneeR, spread: new THREE.Vector3(0.022, 0.022, 0.022), count: 6, color: 0xfb7185, size: 0.034 }
    );
  } else if (processId === 'immune') {
    const thymus = C('thymus', 0.0, 1.33, 0.04);
    const spleen = C('spleen', 0.092, 1.11, -0.01);
    const neckL = new THREE.Vector3(0.035, 1.44 * s, 0.02);
    const neckR = new THREE.Vector3(-0.035, 1.44 * s, 0.02);

    streams.push(
      { kind: 'droplet', color: 0xa7f3d0, count: 14, speed: 0.16, size: 0.018, pts: [footL, kneeL, hipL, aortaBot, spleen, thymus] },
      { kind: 'droplet', color: 0xa7f3d0, count: 14, speed: 0.16, size: 0.018, pts: [footR, kneeR, hipR, aortaBot, thymus] },
      { kind: 'wbc', color: 0xe0e7ff, count: 8, speed: 0.22, size: 0.017, pts: [thymus, shoulderL, handL, shoulderL, neckL, neckR, shoulderR, thymus] },
      { kind: 'wbc', color: 0xc4b5fd, count: 9, speed: 0.20, size: 0.017, pts: [spleen, hipL, kneeL, hipR, aortaBot, thymus, spleen] }
    );
    clouds.push(
      { kind: 'nodes', center: thymus, spread: new THREE.Vector3(0.025, 0.025, 0.025), count: 8, color: 0x38bdf8, altColor: 0xa78bfa, size: 0.034 },
      { kind: 'nodes', center: spleen, spread: new THREE.Vector3(0.030, 0.032, 0.028), count: 10, color: 0xa78bfa, altColor: 0x34d399, size: 0.032 },
      { kind: 'nodes', center: neckL, spread: new THREE.Vector3(0.012, 0.03, 0.012), count: 5, color: 0x67e8f9, altColor: 0xc4b5fd, size: 0.026 },
      { kind: 'nodes', center: neckR, spread: new THREE.Vector3(0.012, 0.03, 0.012), count: 5, color: 0x67e8f9, altColor: 0xc4b5fd, size: 0.026 },
      { kind: 'nodes', center: hipL, spread: new THREE.Vector3(0.025, 0.02, 0.02), count: 5, color: 0x6ee7b7, altColor: 0xa78bfa, size: 0.026 },
      { kind: 'nodes', center: hipR, spread: new THREE.Vector3(0.025, 0.02, 0.02), count: 5, color: 0x6ee7b7, altColor: 0xa78bfa, size: 0.026 }
    );
  }
  return { streams, clouds, bladder };
}
