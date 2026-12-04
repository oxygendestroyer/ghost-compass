# Ghost Compass

A client-side Fabric mod for Hypixel SkyBlock on Minecraft 26.1.2. In the Dwarven Mines, it finds the nearest live Creeper below Y=100 within the configurable vertical distance from the player (4 blocks by default). It draws a smooth 3D tracer with a constant screen-space width from just in front of the camera to the Ghost. The target check follows the behavior observed in Nofrills 0.4.15's Ghost Vision class.

## Build

Use JDK 25 and run `gradlew.bat build`. The distributable JAR will be in `build/libs/`.

Install the resulting JAR in the instance's `mods` folder. Fabric Loader and Fabric API are required.

## Notes

- The feature is active only when the Hypixel tab list reports `Area: Dwarven Mines`.
- The tracer is rendered in world space and remains visible through blocks.
- Ghost selection uses distance with a view-angle preference, so ghosts in front are usually chosen first; ghosts behind the player remain eligible when they score better.
- Type `/ghostcompass` in chat or click the Mod Menu config button to open the settings screen.
- Change the line color (with a live color swatch), screen-space width (1–8 px), maximum vertical distance (0.5–10 blocks), and view-angle weight (0–6) from the English settings screen. Values apply and save automatically as you type or use the adjustment buttons. A weight of 0 uses distance only. Settings are saved to `config/ghost-compass.properties`.
- The chat commands `/ghostcompass color #40E8FF` and `/ghostcompass color` remain available as quick color controls.
- World-space rendering follows the Dragon Tracer approach observed in NoammAddons 1.3.2.
- The source uses a fresh implementation of the observed target criteria; no Nofrills source code is included.
