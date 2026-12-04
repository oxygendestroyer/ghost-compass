# Ghost Compass

A client-side Fabric mod for Hypixel SkyBlock on Minecraft 26.1.2. In the Dwarven Mines, it finds the nearest live Creeper below Y=100 whose vertical distance from the player is less than 4 blocks. It draws a smooth 3D tracer with a constant screen-space width from just in front of the camera to the Ghost. The target check follows the behavior observed in Nofrills 0.4.15's Ghost Vision class.

## Build

Use JDK 25 and run `gradlew.bat build`. The distributable JAR will be in `build/libs/`.

Install the resulting JAR in the instance's `mods` folder. Fabric Loader and Fabric API are required.

## Notes

- The feature is active only when the Hypixel tab list reports `Area: Dwarven Mines`.
- The tracer is rendered in world space and remains visible through blocks.
- The nearest Ghost is selected by distance from the player's position.
- Change the line color in game with `/ghostcompass color #40E8FF`; use `/ghostcompass color` to see the current color. The setting is saved to `config/ghost-compass.properties`.
- The line keeps a constant 3-pixel width at different view angles and distances.
- World-space rendering follows the Dragon Tracer approach observed in NoammAddons 1.3.2.
- The source uses a fresh implementation of the observed target criteria; no Nofrills source code is included.
