# GenViewer Marker 1.0.0 (Minecraft 1.21.1 NeoForge and 1.20.1 Forge)

First release. The same features on both versions: NeoForge 1.21.1 with TFC GenViewer 2.1.2 or newer, and Forge 1.20.1 with TFC GenViewer 1.5.1 or newer. Client only.

## New: player marker on the world viewer

- Draws on TFC GenViewer's in-game world viewer (`ViewWorldScreen`), on top of the map image, clipped to it.
- The marker is an arrow rotated by the player's view yaw (interpolated per frame), or a dot. Coordinates (block X, Y, Z) and an optional eight-point compass direction go in a label in a chosen corner.
- Block to screen mapping is the exact inverse of GenViewer's own hover-coordinate mapping: on 1.21.1 from the image's top left block and `size * blocksPerPixel`, on 1.20.1 from `PreviewInfo` (`x0`, `y0`, `previewSizeGrids * 128`). Tested at grid and chunk scale and at several sizes.
- Drawn only while the viewer shows the dimension the player is in (the dimension is remembered when the pane is created). The world-creation preview is never touched, since no level is loaded there.
- Off the map: by default an arrow pinned just inside the map's edge, at 70% opacity, points from the map's centre towards the player. Can be set to hide instead.
- Coordinates are hidden when the server has reduced debug info on, the same rule as the F3 screen.
- World spawn (overworld only): the spawn position the server sends to all clients, as a diamond.
- Other players: every player the client currently tracks (within render distance), as dots with optional names. Players invisible to you are skipped.

## Config: `config/genviewermarker-client.toml`

Client config, read on every frame, so file edits apply at once. On 1.21.1 it is also editable in game through NeoForge's config screen (Mods, GenViewer Marker, Config), with readable names for every option and value. Forge 1.20.1 has no built-in config screen.

| Option | Default | Range or values |
|---|---|---|
| `marker.showMarker` | `true` | |
| `marker.style` | `ARROW` | `ARROW`, `DOT` |
| `marker.scale` | `1.5` | 0.5 to 4.0, also sizes the spawn and player markers |
| `marker.fillColor` | `#FFFFFF` | `#RRGGBB` or `#AARRGGBB` |
| `marker.outlineColor` | `#000000` | `#RRGGBB` or `#AARRGGBB`, `#00000000` for none; shared by all markers |
| `marker.offMap` | `PIN_TO_EDGE` | `HIDE`, `PIN_TO_EDGE` |
| `label.showCoordinates` | `true` | |
| `label.showY` | `true` | |
| `label.showFacing` | `false` | |
| `label.corner` | `TOP_LEFT` | `TOP_LEFT`, `TOP_RIGHT`, `BOTTOM_LEFT`, `BOTTOM_RIGHT` |
| `label.backgroundOpacity` | `160` | 0 to 255; at 0 the text gets a shadow instead |
| `spawn.showSpawn` | `false` | |
| `spawn.spawnColor` | `#FFD700` | |
| `otherPlayers.showOtherPlayers` | `false` | |
| `otherPlayers.showNames` | `true` | |
| `otherPlayers.color` | `#55FFFF` | |

Invalid colours fall back to the option's default.

There are no recipes, tags, data files or KubeJS hooks: the mod only draws on one client screen, and the config covers everything that can be changed there.

## Technical notes

- One client mixin on GenViewer's `PreviewPane` (1.21.1: `io.github.notenoughmail.tfcgenviewer.client.widget.PreviewPane`, hooks `<init>`, `updateImage`, `alterState`, `renderWidget`; 1.20.1: `com.notenoughmail.tfcgenviewer.util.custom.PreviewPane`, hooks `<init>`, `setInfo`, `renderWidget`). GenViewer has no drawing API, so a newer GenViewer that renames these would need an update of this mod.
- Shapes are drawn as quads in `RenderType.gui()` at z 50, above the map and below GenViewer's deferred tooltips.
- 1.21.1: `@Mod(dist = CLIENT)`. 1.20.1: the mod class only registers the client config. Both use `displayTest = "IGNORE_ALL_VERSION"` and client-side dependencies, so servers and clients do not need to match.
- On dedicated servers TFC GenViewer decides who may open the viewer. On 1.21.1 it is closed until an operator runs `/tfcgenviewer disable_permissions` (or allows visualizers individually). On 1.20.1 the default needs `/seed` permission, set by `viewPermission` in GenViewer's server config.
- Tested on both versions: every config option in single player (arrow and dot, colours, facing, corners, spawn, off-map pin, live config reload), and the marker on a dedicated server, where it follows the player live with the viewer open. Not tested: the other-players dots with a second real player.
