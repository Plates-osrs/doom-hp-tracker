# Doom HP Tracker

A RuneLite plugin that tracks Doom of Mokhaiotl's HP throughout a delve run and highlights its tile when your hit is predicted to kill it.

## Features

- Tracks Doom's HP accurately using hitsplats throughout the entire fight
- Highlights Doom's tile when a predicted hit will kill it, giving you advance warning before the hitsplat visually lands
- Supports all delve levels (1-8 and deep delve 9+) with correct HP values per delve
- Automatically tracks the delve counter across an entire run — no manual input needed
- Automatically resets the delve counter when you start a new run
- Handles all three Doom phases correctly:
  - **Normal phase** — damage tracked toward real HP
  - **Shield phase** — damage ignored (goes to shield, not real HP)
  - **Car/burrowed phase** — damage tracked toward real HP
- Configurable highlight color, border width, and tile fill option

## Requirements

This plugin requires the **Customizable XP Drops** plugin to be installed with the following settings:

- **Use Customizable XP drops: OFF**
- **Show predicted hit: ON**

The predicted hit feature is used to accurately predict incoming damage on a per-hit basis. Without it the kill highlight will not fire.

## Configuration

| Setting | Description | Default |
|---|---|---|
| Your Max Hit | Your maximum hit on Doom. XP-based kill prediction activates when Doom's HP drops to this value or below. | 80 |
| Kill Highlight Color | The color to highlight Doom's tile when your hit will kill it. | Red |
| Tile Highlight Width | The border width of the tile highlight. | 2 |
| Fill Tile | If enabled, fills the tile with color instead of just outlining it. | Off |

## How it works

The plugin tracks Doom's HP from the start of each fight using confirmed hitsplats — this is exact and accurate throughout the entire kill. Once Doom's HP drops to or below your configured max hit, the plugin switches to using predicted hit data from the Customizable XP Drops plugin to fire the highlight before the hitsplat visually lands on screen.

The delve counter automatically increments each time Doom dies and resets to delve 1 when you leave the arena region, ensuring the correct starting HP is used for every fight without any manual configuration.

## Delve HP Values

| Delve | Max HP |
|---|---|
| 1 | 525 |
| 2 | 550 |
| 3 | 575 |
| 4 | 600 |
| 5 | 625 |
| 6 | 650 |
| 7 | 650 |
| 8 | 675 |
| 9+ (Deep Delve) | 625 |
