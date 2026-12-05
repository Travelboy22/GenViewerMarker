# GenViewer Marker

A small client-side add-on for [TFC GenViewer](https://www.curseforge.com/minecraft/mc-mods/tfcgenviewer), the
world viewer for TerraFirmaCraft. GenViewer draws a map of your world; this mod adds **you** to it:

- an arrow at your position that turns the way you face,
- your coordinates (and, if you like, your compass direction) in a corner of the map,
- optionally the world spawn and the other players near you.

Everything about the marker can be changed in the config: style, size, colours, what the label shows and where.

This branch is the **Forge 1.20.1** version. The **NeoForge 1.21.1** version lives on the `1.21.1` branch.

## How to use it
1. Install GenViewer Marker next to TFC GenViewer (and TerraFirmaCraft, which GenViewer needs).
2. In a TFC world, open GenViewer's world viewer (its "Open World Viewer" key, K by default; some modpacks use J).
3. Your marker is on the map. Change the visualizer or the size and apply: the marker follows.

Where it draws:
- Only on GenViewer's in-game world viewer, not on the world-creation preview (there is no player yet).
- Only while you are in the dimension the viewer is showing.
- If you are outside the area the map shows, a slightly faded arrow sits on the map's edge and points to where you
  are (or nothing, if you set `offMap = "HIDE"`). The coordinates stay.
- If the server turns on reduced debug info, the coordinates are hidden (as on the F3 screen). The arrow stays.

## Configuration
All options are in `config/genviewermarker-client.toml` (Forge 1.20.1 has no built-in config screen; the 1.21.1
version has one). Changes to the file apply straight away, no restart, even while the viewer is open.

| Section | Option | Default | What it does |
|---|---|---|---|
| marker | `showMarker` | `true` | Draw your marker. |
| marker | `style` | `ARROW` | `ARROW` turns the way you face; `DOT` is a plain round dot. |
| marker | `scale` | `1.5` | Size of all markers, 0.5 to 4.0. 1.0 is an arrow about 15 GUI pixels long. |
| marker | `fillColor` | `#FFFFFF` | Fill colour, `#RRGGBB` or `#AARRGGBB`. |
| marker | `outlineColor` | `#000000` | Outline colour. `#00000000` means no outline. Also used for the spawn and player markers. |
| marker | `offMap` | `PIN_TO_EDGE` | When you are off the map: `HIDE`, or `PIN_TO_EDGE` (an arrow on the edge pointing to you). |
| label | `showCoordinates` | `true` | Show your block coordinates. |
| label | `showY` | `true` | Include your height (Y). |
| label | `showFacing` | `false` | Show the compass direction you face (North, North-East and so on). |
| label | `corner` | `TOP_LEFT` | `TOP_LEFT`, `TOP_RIGHT`, `BOTTOM_LEFT` or `BOTTOM_RIGHT`. |
| label | `backgroundOpacity` | `160` | Opacity of the box behind the label, 0 (none, text gets a shadow) to 255. |
| spawn | `showSpawn` | `false` | Mark the world spawn with a diamond (overworld only). |
| spawn | `spawnColor` | `#FFD700` | Spawn marker colour. |
| otherPlayers | `showOtherPlayers` | `false` | Mark other players with small dots. |
| otherPlayers | `showNames` | `true` | Write their names next to the dots. |
| otherPlayers | `color` | `#55FFFF` | Dot colour. |

A colour that does not parse falls back to the option's default.

### For modpack makers
- Ship your preferred look by including `config/genviewermarker-client.toml` in the pack. It is a client config, so
  each player can still change it.
- The mod has no recipes, items, blocks, tags or data files, and no KubeJS integration: it only draws on one screen
  on the client, so there is nothing a script could usefully change that the config does not already cover.
- Other players: a client only knows where players are when they are within its render distance. On a map several
  kilometres wide those dots sit close to your own marker, which is why the option is off by default.
- The world spawn is the overworld spawn the server sends to every client. It is not drawn in other dimensions.

## Multiplayer
The mod is client only. Servers do not need it, and players with and without it can join the same server. Each
player sees their own marker. Your position comes from your own game, so the marker moves live with you while the
viewer is open (in single player the game pauses while the viewer is open).

On a dedicated server, TFC GenViewer itself decides who may open the viewer. On 1.20.1 its default is that only
players allowed to use `/seed` (operators) may view; server owners change that with `viewPermission` in GenViewer's
server config. In single player it is always allowed. This add-on adds no permissions of its own.

## Requirements
| | 1.21.1 (`1.21.1` branch) | 1.20.1 (this branch) |
|---|---|---|
| Loader | NeoForge 21.1 | Forge 47 |
| TFC GenViewer | 2.1.2 or newer | 1.5.1 or newer |
| TerraFirmaCraft | as GenViewer requires (4.2.x) | as GenViewer requires (3.2.x) |
| Side | client only | client only |

## How it works
- `PreviewPaneMixin` (client mixin on GenViewer's `PreviewPane`) records which blocks the current map image covers
  and, after GenViewer draws the pane, calls `MarkerRenderer`.
- `MarkerRenderer` maps block positions to screen pixels with the inverse of GenViewer's own hover-coordinate
  mapping, and draws the shapes as GUI quads, clipped to the map.
- `MarkerConfig` is the client config (Forge `ForgeConfigSpec`).

## Building from source
`gradlew build` (Java 17; Gradle downloads it if needed). The reobfuscated jar lands in `build/libs`.
TFC GenViewer 1.20.1-1.5.1 (NotEnoughMail, MIT licence) and TerraFirmaCraft 3.2.30 come from Modrinth's maven, to
compile against and for the dev runs only; neither is bundled. Built with ModDevGradle (legacyforge).

The `dev` source set (dev runs only, never in the jar) adds two client commands for testing through the test bridge,
which cannot hold GenViewer's open key: `/gvmopen` opens the viewer, and `/gvmpeek <dx> <dz>` moves the player on the
client only, to check the marker away from the map centre.

## Branches
- `1.21.1`: NeoForge 1.21.1
- `1.20.1`: Forge 1.20.1 (this branch)

## License
MIT, see `LICENSE`. Made by Travelboy22. TFC GenViewer is by NotEnoughMail; this add-on is not affiliated with it.
