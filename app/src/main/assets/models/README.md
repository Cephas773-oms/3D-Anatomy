# ANATOMY 3D — Modular 3D Model Assets Directory

This directory manages `.glb` and `.gltf` 3D anatomical models organized by physiological category.

## Folder Structure

```
assets/models/
├── brain/          # cerebrum.glb, cerebellum.glb, brainstem.glb
├── heart/          # right_atrium.glb, left_atrium.glb, right_ventricle.glb, left_ventricle.glb, aorta.glb
├── respiratory/    # right_lung.glb, left_lung.glb, trachea.glb, bronchi.glb
├── digestive/      # liver.glb, stomach.glb, pancreas.glb, small_intestine.glb, large_intestine.glb
├── urinary/        # right_kidney.glb, left_kidney.glb, urinary_bladder.glb
├── skeletal/       # skull.glb, ribcage.glb, spine.glb, pelvis.glb
├── muscular/       # musculature.glb
├── other/          # spleen.glb, thyroid_gland.glb, gallbladder.glb
└── custom/         # User-supplied or lecturer replacement models
```

## Model Loading & Hot-Swap Behavior

1. **Asset Discovery (`ModelRepository`)**: On startup, the 3D engine checks `assets/models/<category>/<organ_id>.glb` (or `.gltf`).
2. **Runtime Replacement Without Rebuilding**: Users or lecturers can also tap **Import GLB/GLTF** inside the app's **3D Model Manager** (using Android's Storage Access Framework document picker, requiring zero storage permissions) to bind a `.glb` file to any anatomical organ slot or preview it directly in the 3D viewport.
3. **Graceful Procedural Fallback**: When an external `.glb` file is not bundled for an organ slot, ANATOMY 3D automatically generates a clearly labelled multi-part parametric anatomical representation (`ProceduralMeshBuilder`) with full lighting, pulsing physiological animations, and ray-picking support.
4. **Supported Spec**: GLTF 2.0 binary (`.glb`) and JSON (`.gltf` with embedded base64 buffer) meshes with `POSITION`, optional `NORMAL`, and scalar `INDICES` (UNSIGNED_SHORT / UNSIGNED_INT).
