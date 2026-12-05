package dev.oxyge.ghosttracer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Bridges the screen API move from Minecraft to Gui in Minecraft 26.2. */
public final class MinecraftScreenCompat {
    private MinecraftScreenCompat() {}

    public static void setScreen(Minecraft client, Screen screen) {
        try {
            Method guiSetter = client.gui.getClass().getMethod("setScreen", Screen.class);
            guiSetter.invoke(client.gui, screen);
            return;
        } catch (NoSuchMethodException ignored) {
            // Minecraft 26.1.2 keeps setScreen on Minecraft itself.
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to change the Minecraft screen", exception);
        }

        try {
            Method clientSetter = client.getClass().getMethod("setScreen", Screen.class);
            clientSetter.invoke(client, screen);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to change the Minecraft screen", exception);
        }
    }

    public static boolean hasScreen(Minecraft client) {
        try {
            Method guiScreen = client.gui.getClass().getMethod("screen");
            return guiScreen.invoke(client.gui) != null;
        } catch (NoSuchMethodException ignored) {
            // Minecraft 26.1.2 exposes the current screen as a field on Minecraft.
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to read the current Minecraft screen", exception);
        }

        try {
            Field clientScreen = client.getClass().getField("screen");
            return clientScreen.get(client) != null;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to read the current Minecraft screen", exception);
        }
    }
}
