package com.doomhptracker;

import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

import javax.inject.Inject;
import java.awt.*;

public class DoomHpTrackerOverlay extends Overlay
{
    private final Client client;
    private final DoomHpTrackerPlugin plugin;
    private final DoomHpTrackerConfig config;

    @Inject
    public DoomHpTrackerOverlay(Client client, DoomHpTrackerPlugin plugin, DoomHpTrackerConfig config)
    {
        this.client = client;
        this.plugin = plugin;
        this.config = config;

        setPosition(OverlayPosition.DYNAMIC);
        setLayer(OverlayLayer.ABOVE_SCENE);
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
        // Only draw if the highlight is active and Doom is present
        if (!plugin.killHighlightActive || plugin.doomNpc == null)
        {
            return null;
        }

        NPC doom = plugin.doomNpc;
        LocalPoint localPoint = doom.getLocalLocation();

        if (localPoint == null)
        {
            return null;
        }

        Color highlightColor = config.killHighlightColor();
        int width = config.tileHighlightWidth();
        boolean fill = config.fillHighlight();

        // Get the polygon for Doom's tile
        // Doom is a large NPC (occupies multiple tiles), so we use getCanvasTilePoly
        // which accounts for NPC size
        Polygon tilePoly = Perspective.getCanvasTileAreaPoly(
                client,
                localPoint,
                doom.getComposition().getSize()
        );

        if (tilePoly == null)
        {
            return null;
        }

        if (fill)
        {
            // Semi-transparent fill
            graphics.setColor(new Color(
                    highlightColor.getRed(),
                    highlightColor.getGreen(),
                    highlightColor.getBlue(),
                    80
            ));
            graphics.fillPolygon(tilePoly);
        }

        // Draw the outline
        graphics.setColor(highlightColor);
        graphics.setStroke(new BasicStroke(width));
        graphics.drawPolygon(tilePoly);

        return null;
    }
}
