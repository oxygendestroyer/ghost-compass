# Ghost Tracer

A client-side Fabric mod for Hypixel SkyBlock on Minecraft 26.1.2. In the Dwarven Mines, it finds up to three live Creepers below Y=100 within the configurable vertical distance from the player (4 blocks by default). It draws a smooth 3D tracer with a constant screen-space width from just in front of the camera to each Ghost. The nearest Ghost uses the darkest color, and farther Ghosts use progressively brighter colors.

## Build

Use JDK 25 and run `gradlew.bat build`. The distributable JAR will be in `build/libs/`.

Install the resulting JAR in the instance's `mods` folder. Fabric Loader and Fabric API are required.

## Notes

- The feature is active only when the Hypixel tab list reports `Area: Dwarven Mines`.
- The tracer is rendered in world space and remains visible through blocks.
- Ghost selection ranks eligible Ghosts by distance with a configurable view-angle preference, so ghosts in front are usually chosen first; ghosts behind the player remain eligible. Up to three ranked Ghosts are traced at once.
- Type `/ghosttracer` in chat or click the Mod Menu config button to open the settings screen.
- Change the three ranked line colors (each with a live color swatch), screen-space width (1–8 px), maximum vertical distance (0.5–10 blocks), and view-angle weight (0–6) from the English settings screen. The defaults are `#007A89` (nearest), `#20B9CE` (2nd nearest), and `#40E8FF` (3rd nearest). Values apply and save automatically as you type or use the adjustment buttons. A weight of 0 uses distance only. Settings are saved to `config/ghost-tracer.properties`.
- The chat commands `/ghosttracer color #40E8FF` and `/ghosttracer color` remain available as quick color controls; the color command sets all three tracer colors to the same value.
- Ghost detection behavior was implemented with reference to Nofrills 0.4.15's Ghost Vision feature. The 3D tracer rendering approach was implemented with reference to the Dragon Tracer feature in NoammAddons 1.3.2.
- This project contains an independent implementation; it does not include source code copied from Nofrills or NoammAddons.

## License

This project is licensed under GPL-3.0-only. See [LICENSE](LICENSE) for the full license text.
