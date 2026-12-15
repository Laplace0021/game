package com.laplace.roguelike.gui;

import java.awt.Graphics2D;
import java.awt.RenderingHints;

public final class PixelArt {
    private PixelArt() {}

    public static void applyHints(Graphics2D graphics) {
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }
}
