package ir.redwords;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;

public final class WordList {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("redwords.txt");
    public static final List<String> WORDS = new ArrayList<>();
    public static final List<Pattern> PATTERNS = new ArrayList<>();

    public static void load() {
        WORDS.clear();
        try {
            if (Files.exists(FILE)) {
                for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                    String w = line.replace("﻿", "").trim();
                    if (!w.isEmpty()) WORDS.add(w);
                }
            } else {
                WORDS.addAll(List.of("fuck*", "shit", "bitch", "asshole",
                        "کیر*", "کونی", "جنده", "کسکش", "حرومزاده", "مادرجنده",
                        "kir", "koni", "jende", "koskesh", "haroomzade", "madarjende"));
                save();
            }
        } catch (IOException e) {
            System.err.println("[redwords] " + e);
        }
        rebuild();
    }

    public static void add(String word) {
        String w = word.trim();
        if (w.isEmpty() || WORDS.contains(w)) return;
        WORDS.add(0, w);
        save();
        rebuild();
    }

    public static void remove(String word) {
        WORDS.remove(word);
        save();
        rebuild();
    }

    private static void save() {
        try {
            Files.write(FILE, WORDS, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[redwords] " + e);
        }
    }

    private static void rebuild() {
        PATTERNS.clear();
        for (String w : WORDS) {
            Pattern p = Matcher.compile(w);
            if (p != null) PATTERNS.add(p);
        }
    }
}
