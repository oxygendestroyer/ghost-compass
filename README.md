# Ghost Compass

A client-side Fabric mod for Hypixel SkyBlock on Minecraft 26.1.2. In the Dwarven Mines, it finds the nearest live Creeper below Y=100 and draws a HUD line from the screen center toward its projected position. The target check follows the behavior observed in Nofrills 0.4.15's Ghost Vision class.

## Build

Use JDK 25 and run `gradlew.bat build`. The distributable JAR will be in `build/libs/`.

Install the resulting JAR in the instance's `mods` folder. Fabric Loader and Fabric API are required.

## Notes

- The feature is active only when the Hypixel tab list reports `Area: Dwarven Mines`.
- The line ends at the Ghost's screen position, or at the nearest screen edge when the Ghost is off-screen.
- The source uses a fresh implementation of the observed target criteria; no Nofrills source code is included.
