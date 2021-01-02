package me.serega100.cubecraft.util;

import org.bukkit.ChatColor;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MessageUtil {
    private static final Pattern COLOR_KEYS_PATTERN = Pattern.compile("&([0-9a-fk-or])");
    private static final Pattern VAR_PATTERN = Pattern.compile("%([0-9A-z_]+)%");
    private static final Map<String, String> colorReplacements = new HashMap<>();

    static {
        for (ChatColor color : ChatColor.values()) {
            colorReplacements.put(color.name().toLowerCase(), color.toString());
        }
    }

    /**
     * Replaces color keys and color replacements to displayable Minecraft color codes.
     * @param string string to handle
     * @return handled string
     */
    public static String handleColors(String string) {
        string = COLOR_KEYS_PATTERN.matcher(string).replaceAll("§$1");
        return handleVars(colorReplacements, string);
    }

    /**
     * Replaces map keys to its values in message.
     * For example, if map contains "white" => "§f", "%white%" in the string will be replaced to "§f".
     * @param vars map with replacements and values
     * @param string string to handle
     * @return handled string
     */
    public static String handleVars(Map<String, String> vars, String string) {
        Matcher matcher = VAR_PATTERN.matcher(string);
        StringBuilder builder = new StringBuilder();
        int lastStart = 0;
        while (matcher.find()) {
            builder.append(string, lastStart, matcher.start());
            String varName = matcher.group(1);
            String replacement = vars.get(varName);
            if (replacement == null) {
                builder.append(matcher.group(0));
            } else {
                builder.append(replacement);
            }
            lastStart = matcher.end();
        }
        builder.append(string, lastStart, string.length());
        return builder.toString();
    }
}
