# GenViewer Marker

A small client-side add-on for [TFC GenViewer](https://www.curseforge.com/minecraft/mc-mods/tfcgenviewer)
on Minecraft 1.21.1 NeoForge. When you open GenViewer's in-game world viewer, it shows where you are:

- an arrow at your position that points the way you are facing, and
- your coordinates in the top left corner of the map.

The marker is drawn only while the viewer shows the dimension you are standing in, and only on the in-game
viewer (not the world-creation preview). If you move the view so your position is off the map, the arrow
is hidden and the coordinates stay. If the server turns on reduced debug info, the coordinates are hidden.

## Requirements
- NeoForge 21.1 for Minecraft 1.21.1
- TFC GenViewer 2.1.2 or newer (and TerraFirmaCraft, which GenViewer needs)

Client only: servers do not need it, and clients with or without it can join any server.

## Building
`gradlew build`. The jar lands in `build/libs`. `libs/tfcgenviewer-1.21.1-2.1.2.jar` is TFC GenViewer by
NotEnoughMail (MIT licence), used to compile against and in the dev runs only; it is not bundled.

The `dev` source set (dev runs only, never in the jar) adds two client commands for testing through the test
bridge, which cannot hold GenViewer's open key: `/gvmopen` opens the viewer, and `/gvmpeek <dx> <dz>` moves the
player on the client only, to check the marker away from the map centre.

## License
MIT, Travelboy22

## Servers
On a dedicated server, TFC GenViewer itself refuses the viewer to every player until an operator allows it, for
example with `/tfcgenviewer disable_permissions` (or per visualizer with its other `/tfcgenviewer` commands). In
single player it is always allowed. This add-on adds no permissions of its own.
