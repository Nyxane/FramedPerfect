# Rocket Plume

A **NeoForge 1.21.1** mod that adds a **Rocket Engine** block which emits a mesh‑driven rocket
engine plume. The plume renderer is adapted from the *visual approach* of KSP's
[Waterfall](https://github.com/KSPModStewards/Waterfall) framework.

> **Note on "based on Waterfall":** Waterfall is a C#/Unity framework for Kerbal Space Program.
> Its source cannot be literally ported into Minecraft (different engine, language and renderer).
> What this mod ports is Waterfall's **technique** — a layered, mesh‑driven, additive, throttle‑driven,
> noise‑animated plume with shock‑diamond banding and flicker — reimplemented in Minecraft's Java
> `BlockEntityRenderer` pipeline.

---

## What it does

* Adds a `Rocket Engine` block (creative tab: *Rocket Plume*).
* The nozzle fires **away from the surface it is placed against** (place it on the floor → fires up,
  on the ceiling → fires down, on a wall → fires sideways).
* **Redstone drives the throttle:** unpowered = off; powered = plume, scaling with signal strength
  (weak signal = small idle flame, strength 15 = full plume). It also spools up/down smoothly.
* When powered the block emits full light and puffs smoke/flame particles.

## How the plume maps to Waterfall's ideas

| Waterfall concept                     | This mod's implementation (`client/PlumeRenderer.java`)                      |
|---------------------------------------|------------------------------------------------------------------------------|
| Mesh‑driven plume (stacked meshes)    | Procedural ring‑stack tube built as quads every frame                        |
| Layered core + glow                   | A bright inner **core** tube inside a wider, softer **sheath** tube           |
| Additive glow / fresnel edge build‑up | Custom additive `RenderType`; overlap of core+sheath brightens the centre     |
| Throttle controllers                  | `intensity` (0..1) scales length, radius, brightness and alpha               |
| Scrolling noise / turbulence          | Vertically‑tiling noise texture, UV‑scrolled along the plume over time       |
| Shock (Mach) diamonds                 | Periodic blue‑white brightness banding near the nozzle, stronger at throttle  |
| Flicker / animation                   | Value‑noise flicker on brightness + lateral sway that grows toward the tip    |
| Spool‑up / spool‑down                 | Asymmetric smoothing of the throttle in `PlumeBlockEntity.clientTick`         |

## Building

Requirements: **JDK 21**. The Gradle wrapper is included.

    ./gradlew build          # produces build/libs/rocketplume-1.0.0.jar

The first build downloads NeoForge and Minecraft artifacts from the NeoForged Maven, so it needs
internet access. Drop the resulting jar into your mods/ folder (NeoForge 1.21.1) alongside a
matching NeoForge install.

To launch the dev client directly:

    ./gradlew runClient

Open in IntelliJ IDEA: File → Open the project folder and let Gradle sync; run configurations
(runClient, runServer, runData) are generated automatically.

## Project layout

    src/main/java/com/rocketry/rocketplume/
    ├── RocketPlume.java            # @Mod entry; registers block, item, block entity, creative tab
    ├── block/
    │   ├── RocketEngineBlock.java  # directional, redstone-powered, EntityBlock
    │   └── PlumeBlockEntity.java   # smoothed client-side throttle (spool up/down)
    └── client/
        ├── ClientEvents.java       # registers the BlockEntityRenderer (client only)
        ├── PlumeRenderType.java    # additive, fullbright, no-cull RenderType
        └── PlumeRenderer.java      # builds the layered plume mesh each frame

    src/main/resources/assets/rocketplume/
    ├── blockstates/  models/  lang/
    └── textures/
        ├── block/rocket_engine.png
        └── effect/plume_noise.png  effect/plume_glow.png

## Tuning

Most of the look lives in `PlumeRenderer.java`:

* `STOP_T` / `STOP_C` — the colour gradient from nozzle (blue‑white) to tip (deep red).
* `length` / `rBase` — plume size vs throttle.
* `SHOCK_FREQ` and the shock‑diamond block — banding frequency/strength.
* `flicker`, `wobbleAmp`, `scrollV` — animation liveliness.
* `RINGS` / `SEGMENTS` — mesh resolution.

## License

MIT — see LICENSE.

Waterfall is © its authors (KSP Mod Stewards) and is referenced only as design inspiration; no
Waterfall code or assets are included in this mod.
