package net.minecraft.util;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

public class MouseHelper {
    public int deltaX;
    public int deltaY;
    public boolean ignoreMouseInput;

    public void mouseXYChange() {
        Mouse.setClipMouseCoordinatesToWindow(true);
        this.deltaX = 0;
        this.deltaY = 0;
    }

    public void ungrabMouseCursor() {
        Mouse.setClipMouseCoordinatesToWindow(false);
        Mouse.setCursorPosition(Display.getWidth() / 2, Display.getHeight() / 2);
    }

    public void grabMouseCursor() {
        int dx = Mouse.getDX();
        int dy = Mouse.getDY();
        if (!Mouse.next()) {
            this.deltaX = dx;
            this.deltaY = dy;
        }

        if (dx != 0 || dy != 0) {
            com.moon.client.render.DisplayCompat.mouseEv(false);
        }
    }
}
