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

## License
MIT, Travelboy22
