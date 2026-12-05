package dev.travelboy.genviewermarker;

import java.util.Locale;
import java.util.regex.Pattern;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.TranslatableEnum;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * The client config, {@code config/genviewermarker-client.toml}. Every value is read again on each frame the viewer
 * draws, so edits (from the file or the in-game config screen) apply the next time the map is drawn, no restart.
 * <p>
 * Colours are strings, {@code #RRGGBB} or {@code #AARRGGBB}, parsed by {@link #color}. A value that does not parse
 * falls back to the option's default instead of failing.
 */
public final class MarkerConfig {
    /** What the marker looks like: an arrow turned the way you face, or a round dot. */
    public enum Style implements TranslatableEnum {
        ARROW, DOT;

        @Override
        public Component getTranslatedName() {
            return displayName("style", this);
        }
    }

    /** What happens when you are outside the area the map shows. */
    public enum OffMap implements TranslatableEnum {
        HIDE, PIN_TO_EDGE;

        @Override
        public Component getTranslatedName() {
            return displayName("off_map", this);
        }
    }

    /** Which corner of the map the text label sits in. */
    public enum Corner implements TranslatableEnum {
        TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT;

        @Override
        public Component getTranslatedName() {
            return displayName("corner", this);
        }
    }

    /** The config screen's button text for an enum value, such as "Pin to Edge" (the file keeps PIN_TO_EDGE). */
    private static Component displayName(String option, Enum<?> value) {
        return Component.translatable("genviewermarker.configuration." + option + "." + value.name().toLowerCase(Locale.ROOT));
    }

    private static final Pattern COLOR = Pattern.compile("#?([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})");

    public static final ModConfigSpec SPEC;

    // Your marker
    public static final ModConfigSpec.BooleanValue SHOW_MARKER;
    public static final ModConfigSpec.EnumValue<Style> STYLE;
    public static final ModConfigSpec.DoubleValue SCALE;
    public static final ModConfigSpec.ConfigValue<String> FILL_COLOR;
    public static final ModConfigSpec.ConfigValue<String> OUTLINE_COLOR;
    public static final ModConfigSpec.EnumValue<OffMap> OFF_MAP;

    // The text label
    public static final ModConfigSpec.BooleanValue SHOW_COORDINATES;
    public static final ModConfigSpec.BooleanValue SHOW_Y;
    public static final ModConfigSpec.BooleanValue SHOW_FACING;
    public static final ModConfigSpec.EnumValue<Corner> LABEL_CORNER;
    public static final ModConfigSpec.IntValue LABEL_BACKGROUND_OPACITY;

    // World spawn
    public static final ModConfigSpec.BooleanValue SHOW_SPAWN;
    public static final ModConfigSpec.ConfigValue<String> SPAWN_COLOR;

    // Other players
    public static final ModConfigSpec.BooleanValue SHOW_OTHER_PLAYERS;
    public static final ModConfigSpec.BooleanValue SHOW_OTHER_PLAYER_NAMES;
    public static final ModConfigSpec.ConfigValue<String> OTHER_PLAYER_COLOR;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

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
    public static int color(ModConfigSpec.ConfigValue<String> option) {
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
