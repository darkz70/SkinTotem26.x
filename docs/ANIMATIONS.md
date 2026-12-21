# Blockbench animations (Minecraft 26.4)

SkinTotem can play Blockbench keyframe animations on custom `.bbmodel` dolls. Animation data and its context mapping are supplied by the active resource packs.

## Resource-pack files

For a model at `assets/<namespace>/dolls/<name>.bbmodel`, add a sidecar config at `assets/<namespace>/dolls/animated/<name>.json`. Nested model paths are preserved. Put animation files under `assets/<namespace>/dolls/animations/`.

Example `dolls/animated/my_doll.json`:

```json
{
  "standard_animation": "idle/wave",
  "definition": {
    "GUI": { "animation": "idle/spin" },
    "PREVIEW": { "animation": "" }
  }
}
```

Animation references use `<file>/<animation-name>`. The file is resolved relative to `dolls/animations/`; `.json` is appended when no extension is specified. A namespace can be explicit, for example `otherpack:humanoid/walk`.

Example `dolls/animations/idle.json`:

```json
{
  "animations": {
    "wave": {
      "loop": true,
      "animation_length": 1.0,
      "bones": {
        "right_arm": {
          "rotation": {
            "0.0": { "vector": [0, 0, 0], "easing": "linear" },
            "0.5": { "vector": [0, 0, -55], "easing": "easeInOutSine" },
            "1.0": { "vector": [0, 0, 0] }
          }
        }
      }
    }
  }
}
```

Bone names must match Blockbench group names in the model. Keyframe timestamps are seconds, as in Blockbench. Supported channels are `position`, `rotation`, and `scale`; supported easing names include `linear` and the `easeIn*`, `easeOut*`, and `easeInOut*` families for sine, quad, cubic, quart, quint, expo, circ, back, elastic, and bounce.

The optional `definition` object is keyed by render context (`GUI`, `PREVIEW`, `TOOLTIP`, `FIRST_PERSON_LEFT_HAND`, `THIRD_PERSON_RIGHT_HAND`, and the other `DollRenderContext` names without the `D_` prefix). A context entry overrides `standard_animation`; setting its `animation` to an empty string disables animation for that context. Missing entries inherit the standard animation.

Animations are re-read on resource reload (F3+T). Their clocks are isolated by source and render context, pause/restart after visibility gaps, and stale state is discarded automatically.
