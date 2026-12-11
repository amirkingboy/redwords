package ir.redwords;

import net.minecraft.text.*;
import net.minecraft.util.Formatting;
import java.util.*;

public final class Highlighter {
    public static Text apply(Text message) {
        StringBuilder plain = new StringBuilder();
        List<Style> styles = new ArrayList<>();
        message.visit((style, str) -> {
            Style current = style;
            for (int i = 0; i < str.length(); i++) {
                char c = str.charAt(i);
                if (c == '§' && i + 1 < str.length()) {   // color codes used by some servers
                    Formatting f = Formatting.byCode(str.charAt(++i));
                    if (f != null) current = f == Formatting.RESET ? style : current.withExclusiveFormatting(f);
                    continue;
                }
                plain.append(c);
                styles.add(current);
            }
            return Optional.empty();
        }, Style.EMPTY);

        String text = plain.toString();
        boolean[] red = Matcher.mark(text, WordList.PATTERNS);
        boolean found = false;
        for (boolean b : red) found |= b;
        if (!found) return message;
        net.minecraft.client.MinecraftClient.getInstance().getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(net.minecraft.sound.SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F));

        MutableText out = Text.empty();
        int start = 0;
        for (int i = 1; i <= text.length(); i++) {
            if (i == text.length() || red[i] != red[start] || !styles.get(i).equals(styles.get(start))) {
                Style s = styles.get(start);
                if (red[start]) s = s.withColor(Formatting.RED).withUnderline(true);
                out.append(Text.literal(text.substring(start, i)).setStyle(s));
                start = i;
            }
        }
        return out;
    }
}
