package dev.travelboy.genviewermarker;

import java.util.regex.Pattern;


import net.minecraftforge.common.ForgeConfigSpec;

/**
 * The client config, {@code config/genviewermarker-client.toml}. Every value is read again on each frame the viewer
 * draws, so edits to the file apply the next time the map is drawn, no restart. (Forge 1.20.1 has no built-in
 * config screen, so unlike the 1.21.1 branch there is no in-game editor.)
 * <p>
 * Colours are strings, {@code #RRGGBB} or {@code #AARRGGBB}, parsed by {@link #color}. A value that does not parse
 * falls back to the option's default instead of failing.
 */
public final class MarkerConfig {
    /** What the marker looks like: an arrow turned the way you face, or a round dot. */
    public enum Style { ARROW, DOT }

    /** What happens when you are outside the area the map shows. */
    public enum OffMap { HIDE, PIN_TO_EDGE }

    /** Which corner of the map the text label sits in. */
    public enum Corner { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

    private static final Pattern COLOR = Pattern.compile("#?([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})");

    public static final ForgeConfigSpec SPEC;

    // Your marker
    public static final ForgeConfigSpec.BooleanValue SHOW_MARKER;
    public static final ForgeConfigSpec.EnumValue<Style> STYLE;
    public static final ForgeConfigSpec.DoubleValue SCALE;
    public static final ForgeConfigSpec.ConfigValue<String> FILL_COLOR;
    public static final ForgeConfigSpec.ConfigValue<String> OUTLINE_COLOR;
    public static final ForgeConfigSpec.EnumValue<OffMap> OFF_MAP;

    // The text label
    public static final ForgeConfigSpec.BooleanValue SHOW_COORDINATES;
    public static final ForgeConfigSpec.BooleanValue SHOW_Y;
    public static final ForgeConfigSpec.BooleanValue SHOW_FACING;
    public static final ForgeConfigSpec.EnumValue<Corner> LABEL_CORNER;
    public static final ForgeConfigSpec.IntValue LABEL_BACKGROUND_OPACITY;

    // World spawn
    public static final ForgeConfigSpec.BooleanValue SHOW_SPAWN;
    public static final ForgeConfigSpec.ConfigValue<String> SPAWN_COLOR;

    // Other players
    public static final ForgeConfigSpec.BooleanValue SHOW_OTHER_PLAYERS;
    public static final ForgeConfigSpec.BooleanValue SHOW_OTHER_PLAYER_NAMES;
    public static final ForgeConfigSpec.ConfigValue<String> OTHER_PLAYER_COLOR;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Your own marker on the GenViewer world viewer.").push("marker");
        SHOW_MARKER = b.comment("Draw a marker at your position. Default: true")
            .define("showMarker", true);
        STYLE = b.comment("ARROW points the way you face; DOT is a plain round dot. Default: ARROW")
            .defineEnum("style", Style.ARROW);
        SCALE = b.comment("Size of the marker (and of the spawn and player markers). 1.0 is about 15 GUI pixels long. Range: 0.5 to 4.0. Default: 1.5")
            .defineInRange("scale", 1.5, 0.5, 4.0);
        FILL_COLOR = b.comment("Fill colour, #RRGGBB or #AARRGGBB. Default: #FFFFFF (white)")
            .define("fillColor", "#FFFFFF", MarkerConfig::isColor);
        OUTLINE_COLOR = b.comment("Outline colour, #RRGGBB or #AARRGGBB. Use #00000000 for no outline. Default: #000000 (black)")
            .define("outlineColor", "#000000", MarkerConfig::isColor);
        OFF_MAP = b.comment("When you are outside the area the map shows: HIDE the marker, or PIN_TO_EDGE (a faded arrow on the map's edge pointing to where you are). Default: PIN_TO_EDGE")
            .defineEnum("offMap", OffMap.PIN_TO_EDGE);
        b.pop();

        b.comment("The text label in a corner of the map.").push("label");
        SHOW_COORDINATES = b.comment("Show your block coordinates. Hidden anyway when the server turns on reduced debug info. Default: true")
            .define("showCoordinates", true);
        SHOW_Y = b.comment("Include your Y (height) in the coordinates. Default: true")
            .define("showY", true);
        SHOW_FACING = b.comment("Show the compass direction you face, such as North-East. Default: false")
            .define("showFacing", false);
        LABEL_CORNER = b.comment("Which corner of the map the label sits in. Default: TOP_LEFT")
            .defineEnum("corner", Corner.TOP_LEFT);
        LABEL_BACKGROUND_OPACITY = b.comment("Opacity of the dark box behind the label, 0 (none) to 255 (solid). Default: 160")
            .defineInRange("backgroundOpacity", 160, 0, 255);
        b.pop();

        b.comment("The world spawn point (overworld only; the server only tells clients the overworld spawn).").push("spawn");
        SHOW_SPAWN = b.comment("Mark the world spawn with a small diamond. Default: false")
            .define("showSpawn", false);
        SPAWN_COLOR = b.comment("Spawn marker colour, #RRGGBB or #AARRGGBB. Default: #FFD700 (gold)")
            .define("spawnColor", "#FFD700", MarkerConfig::isColor);
        b.pop();

        b.comment("Other players. Your client only knows where players are when they are within your render distance,",
                "so on a map of several kilometres they sit close to your own marker.").push("otherPlayers");
        SHOW_OTHER_PLAYERS = b.comment("Mark other players your client can see with small dots. Default: false")
            .define("showOtherPlayers", false);
        SHOW_OTHER_PLAYER_NAMES = b.comment("Write their names next to the dots. Default: true")
            .define("showNames", true);
        OTHER_PLAYER_COLOR = b.comment("Dot colour, #RRGGBB or #AARRGGBB. Default: #55FFFF (aqua)")
            .define("color", "#55FFFF", MarkerConfig::isColor);
        b.pop();

        SPEC = b.build();
    }

    private MarkerConfig() {}

    private static boolean isColor(Object value) {
        return value instanceof String s && COLOR.matcher(s.trim()).matches();
    }

    /** The colour as ARGB; six digits get full opacity. An unreadable value gives the option's default. */
    public static int color(ForgeConfigSpec.ConfigValue<String> option) {
        int parsed = parse(option.get());
        return parsed != 0 || isColor(option.get()) ? parsed : parse(option.getDefault());
    }

    private static int parse(String value) {
        String s = value.trim();
        if (!COLOR.matcher(s).matches()) {
            return 0;
        }
        if (s.startsWith("#")) {
            s = s.substring(1);
        }
        long v = Long.parseLong(s, 16);
        return (int) (s.length() == 6 ? 0xFF000000L | v : v);
    }
}
