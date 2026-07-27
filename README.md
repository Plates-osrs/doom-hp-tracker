# Doom HP Tracker

A RuneLite plugin that tracks Doom of Mokhaiotl's HP and highlights its tile when your hit is predicted to kill it. Similar to Tzhaar-hp-tracker. 

## Features

- Tracks Doom's HP 
- Highlights Doom's tile when a predicted hit will kill it
- Supports all delve levels (1-8 and deep delve 9+)
- Automatically resets the delve counter when you teleport out of the area
- Configurable highlight color, border width, and tile fill option

## Requirements

This plugin requires the **Customizable XP Drops** plugin to be installed with the following settings:
- **Show predicted hit: ON**

The predicted hit feature is used to accurately predict incoming damage on a per-hit basis. Without it the kill highlight will not fire.

## Configuration

| Setting | Description | Default |
|---|---|---|
| Your Max Hit | Your maximum hit on Doom. Kill prediction activates when Doom's HP drops to this value or below. Implemented as a safeguard to ensure highlights don't happen early. | 80 |
| Kill Highlight Color | The color to highlight Doom's tile when your hit will kill it. | Red |
| Tile Highlight Width | The border width of the tile highlight. | 2 |
| Fill Tile | If enabled, fills the tile with color instead of just outlining it. | Off |

## How it works

The plugin tracks Doom's HP from the start of each fight using confirmed hitsplats. Once Doom's HP drops to or below your configured max hit, the plugin switches to using predicted hit data from the Customizable XP Drops plugin to fire the highlight before the hitsplat appears.

The delve counter automatically increments each time Doom dies and resets to delve 1 when you leave the region, ensuring the correct starting HP is used for every fight without any manual configuration.
