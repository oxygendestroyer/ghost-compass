# Ghost Tracer

A client-side Fabric mod for Hypixel SkyBlock on Minecraft 26.1.2. In the Dwarven Mines, it finds up to ten live Creepers below Y=100 within the configurable vertical distance from the player (4 blocks by default). It draws a smooth 3D tracer with a constant screen-space width from just in front of the camera to each Ghost. The closest Ghost is green, the second is yellow, the third is red, and additional lines are black by default.

## Build

Use JDK 25 and run `gradlew.bat build`. The distributable JAR will be in `build/libs/`.

Install the resulting JAR in the instance's `mods` folder. Fabric Loader and Fabric API are required.

## Notes

- The feature is active only when the Hypixel tab list reports `Area: Dwarven Mines`.
- The tracer is rendered in world space and remains visible through blocks.
- Ghost selection ranks eligible Ghosts by distance with a configurable view-angle preference, so ghosts in front are usually chosen first; ghosts behind the player remain eligible. The number of ranked Ghosts traced at once is configurable from 1 to 10.
- Type `/ghosttracer` in chat or click the Mod Menu config button to open the settings screen.
- Change the number of lines (1–10), each ranked line color (with a live color swatch), screen-space width (1–8 px), maximum vertical distance (0.5–10 blocks), and view-angle weight (0–6) from the English settings screen. Defaults are `#00FF00` (nearest), `#FFFF00` (2nd nearest), `#FF0000` (3rd nearest), and `#000000` for each additional line. Adding a line creates a color setting for it; removing a line removes that setting. Values apply and save automatically as you type or use the adjustment buttons. A weight of 0 uses distance only. Settings are saved to `config/ghost-tracer.properties`.
- The chat commands `/ghosttracer color #40E8FF` and `/ghosttracer color` remain available as quick color controls; the color command sets all active tracer colors to the same value.
- Ghost detection behavior was implemented with reference to Nofrills 0.4.15's Ghost Vision feature. The 3D tracer rendering approach was implemented with reference to the Dragon Tracer feature in NoammAddons 1.3.2.
- This project contains an independent implementation; it does not include source code copied from Nofrills or NoammAddons.

## License

This project is licensed under GPL-3.0-only. See [LICENSE](LICENSE) for the full license text.
