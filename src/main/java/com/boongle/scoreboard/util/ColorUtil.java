package com.boongle.scoreboard.util;

import net.md_5.bungee.api.ChatColor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Translates legacy (&amp;), 24-bit hex (&amp;#RRGGBB / &lt;#RRGGBB&gt;), and Unicode escapes
 * for custom resource-pack fonts and glyphs.
 */
public final class ColorUtil {

    private static final Pattern HEX_AMP_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private static final Pattern HEX_BRACKET_PATTERN = Pattern.compile("<#([A-Fa-f0-9]{6})>");
    private static final Pattern UNICODE_PATTERN = Pattern.compile("\\\\u([0-9A-Fa-f]{4})");

    private ColorUtil() {
    }

    public static String colorize(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String result = unescapeUnicode(text);
        result = replaceHex(result, HEX_AMP_PATTERN);
        result = replaceHex(result, HEX_BRACKET_PATTERN);
        return ChatColor.translateAlternateColorCodes('&', result);
    }

    public static String unescapeUnicode(String input) {
        Matcher matcher = UNICODE_PATTERN.matcher(input);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            char ch = (char) Integer.parseInt(matcher.group(1), 16);
            matcher.appendReplacement(buffer, Matcher.quoteReplacement(String.valueOf(ch)));
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }

    private static String replaceHex(String input, Pattern pattern) {
        Matcher matcher = pattern.matcher(input);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            String hex = "#" + matcher.group(1);
            matcher.appendReplacement(buffer, Matcher.quoteReplacement(ChatColor.of(hex).toString()));
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }
}
