package ir.redwords;

import java.util.*;
import java.util.regex.Pattern;

/** Finds listed words. Normalization keeps the text length, so positions stay valid. */
public final class Matcher {
    private static final String SKIP = "[\\u064B-\\u065F\\u0670\\u0640\\u200C._\\-*]*";

    public static String normalize(String s) {
        char[] c = s.toCharArray();
        for (int i = 0; i < c.length; i++) {
            char x = Character.toLowerCase(c[i]);
            if (x == 'ي' || x == 'ى') x = 'ی';
            if (x == 'ك') x = 'ک';
            if (x == 'أ' || x == 'إ' || x == 'آ') x = 'ا';
            c[i] = x;
        }
        return new String(c);
    }

    /** "word" = whole word only, "word*" = also inside longer words. */
    public static Pattern compile(String word) {
        String w = normalize(word.trim()).replace("‌", "");
        boolean anywhere = w.endsWith("*");
        if (anywhere) w = w.substring(0, w.length() - 1);
        if (w.isEmpty()) return null;
        StringBuilder re = new StringBuilder();
        for (int i = 0; i < w.length(); ) {
            char ch = w.charAt(i);
            int n = 1;
            while (i + n < w.length() && w.charAt(i + n) == ch) n++;
            if (i > 0) re.append(SKIP);
            if (ch == ' ') re.append("\\s+");
            else re.append("(?:").append(Pattern.quote(String.valueOf(ch))).append(SKIP).append("){").append(n).append(",}");
            i += n;
        }
        if (anywhere) return Pattern.compile(re.toString());
        return Pattern.compile("(?<![\\p{L}\\p{N}])" + re + "(?![\\p{L}\\p{N}])");
    }

    public static boolean[] mark(String text, List<Pattern> patterns) {
        boolean[] red = new boolean[text.length()];
        String n = normalize(text);
        for (Pattern p : patterns) {
            java.util.regex.Matcher m = p.matcher(n);
            while (m.find()) Arrays.fill(red, m.start(), m.end(), true);
        }
        return red;
    }
}
