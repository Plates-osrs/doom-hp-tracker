package com.doomhptracker;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

import java.awt.Color;

@ConfigGroup("doomhptracker")
public interface DoomHpTrackerConfig extends Config
{
    @ConfigItem(
            keyName = "maxHit",
            name = "Your Max Hit",
            description = "Your maximum hit on Doom. Predicted hit kill detection activates when Doom's HP drops to this value or below."
    )
    default int maxHit()
    {
        return 80;
    }

    @ConfigItem(
            keyName = "killHighlightColor",
            name = "Kill Highlight Color",
            description = "The color to highlight Doom's tile when your hit will kill it"
    )
    default Color killHighlightColor()
    {
        return Color.RED;
    }

    @ConfigItem(
            keyName = "tileHighlightWidth",
            name = "Tile Highlight Width",
            description = "The border width of the tile highlight"
    )
    default int tileHighlightWidth()
    {
        return 2;
    }

    @ConfigItem(
            keyName = "fillHighlight",
            name = "Fill Tile",
            description = "If enabled, fills the tile with color instead of just outlining it"
    )
    default boolean fillHighlight()
    {
        return false;
    }
}
