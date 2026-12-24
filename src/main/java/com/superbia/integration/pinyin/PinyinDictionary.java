package com.superbia.integration.pinyin;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Immutable Han-character to tone-less pinyin readings table, loaded from the bundled TSV
 * (generated from mozillazg/pinyin-data, MIT; see {@code LICENSE-pinyin-data.txt} next to
 * the resource). Only the standard JDK is used.
 */
public final class PinyinDictionary {
    /** Classpath location of the bundled dictionary. */
    public static final String RESOURCE = "/assets/superbia_integration/pinyin/mandarin.tsv";

    private final Map<Integer, String[]> readings;

    private PinyinDictionary(Map<Integer, String[]> readings) {
        this.readings = readings;
    }

    public static PinyinDictionary loadDefault() {
        try (InputStream in = PinyinDictionary.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("missing pinyin dictionary resource " + RESOURCE);
            }
            return load(in);
        } catch (IOException e) {
            throw new IllegalStateException("failed to load pinyin dictionary", e);
        }
    }

    /** Reads the TSV format: one line per character, {@code <char>\t<reading>[,<reading>...]}. */
    public static PinyinDictionary load(InputStream in) throws IOException {
        Map<Integer, String[]> map = new HashMap<>(32768);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty() || line.charAt(0) == '#' || line.length() < 3 || line.charAt(1) != '\t') {
                    continue;
                }
                String rest = line.substring(2).trim();
                if (rest.isEmpty()) {
                    continue;
                }
                map.put((int) line.charAt(0), rest.split(","));
            }
        }
        return new PinyinDictionary(Map.copyOf(map));
    }

    /** Tone-less readings of the character (lowercase a-z), or {@code null} if unknown. */
    public String[] readings(char ch) {
        return readings.get((int) ch);
    }

    public boolean contains(char ch) {
        return readings.containsKey((int) ch);
    }

    public int size() {
        return readings.size();
    }
}
