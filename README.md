# Flashback True View

You zoomed in on that perfect sunset. You switched to third person for your epic hero walk. Then you opened the replay and… Flashback shows your boring default head-cam, like none of it ever happened. Rude.

**True View** remembers what your camera was actually doing – and plays it back when you spectate yourself. Your replay, the way you saw it. Drama included.

## What it records
- **Zoom** – any zoom (Cinematic Zoom, spyglass, sprint FOV…), smoothly interpolated
- **Letterbox bars** from [Cinematic Zoom](https://modrinth.com/mod/cinematic-zoom-(fabric))
- **Perspective** – first person, third person back, third person front
- **Boat rowing** – your oars (and arms, with Not Enough Animations or Fresh Animations) move in the replay

## In the replay
- Spectate yourself → zoom and perspective play back exactly as recorded
- Free camera and keyframes stay untouched
- Fixes Flashback's front view: the camera actually faces you now (no more holes in the world)
- Optionally hides Xaero's Minimap while exporting
- **Seamless Rowing supported:** its hands hold the oars in first-person replays too (recorded with True View 1.2.0 or newer)
- **Presence Footsteps supported:** footsteps follow the player you spectate and no longer stop partway
- **Hold My Items supported:** first-person hands show your held item, mining, swinging and eating – just like when you played

## Settings (Mod Menu)
| Option | Default |
|---|---|
| Play back zoom | On |
| Play back perspective | On |
| Hide minimap when exporting | On |
| Share hand animations | On |

Stored in `config/flashback-true-view.properties`.

## Good to know
- Works for replays recorded **with** True View installed
- Old replays open normally – and replays made with True View open fine without it
- Letterbox bars are part of the GUI: keep **No GUI** unticked when exporting

## Requirements
- Minecraft 26.3, Fabric Loader 0.20+
- [Flashback](https://modrinth.com/mod/flashback)
- Optional: Mod Menu, Cinematic Zoom, Xaero's Minimap, Hold My Items, Seamless Rowing, Presence Footsteps

## License
MIT
