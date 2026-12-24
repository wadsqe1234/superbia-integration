package com.superbia.integration.pinyin;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure-JDK pinyin matcher for item display names.
 *
 * <p>A name is tokenized into Han characters (each carrying its full readings and their
 * first-letter initials as alternatives) and folded Latin/digit runs. A query is folded to
 * lowercase ASCII letters and digits (tones, whitespace and punctuation removed). The query
 * matches when it is a substring of some concatenation of the per-token alternatives — this
 * covers full pinyin, initials, substrings inside syllables, cross-syllable substrings and
 * mixed Chinese+Latin names. Polyphonic characters contribute all their readings.</p>
 *
 * <p>Matching uses a KMP automaton for the query and keeps the set of reachable automaton
 * states across tokens, so alternative readings never blow up combinatorially. Per-name
 * token lists are cached by display name.</p>
 */
public final class PinyinMatcher {
    private static final int ALPHABET = 36; // a-z, 0-9
    private static final int MAX_CACHE = 16384;

    private final PinyinDictionary dictionary;
    private final ConcurrentHashMap<String, List<Token>> tokenCache = new ConcurrentHashMap<>();

    public PinyinMatcher(PinyinDictionary dictionary) {
        this.dictionary = dictionary;
    }

    public static PinyinMatcher loadDefault() {
        return new PinyinMatcher(PinyinDictionary.loadDefault());
    }

    public int dictionarySize() {
        return dictionary.size();
    }

    /**
     * @param displayName item display name in the current language
     * @param query       the core-normalized query (further normalized here: tone marks,
     *                    whitespace and punctuation are removed; case is folded)
     */
    public boolean matches(String displayName, String query) {
        if (displayName == null || displayName.isEmpty() || query == null) {
            return false;
        }
        String q = normalizeQuery(query);
        if (q.isEmpty()) {
            return false;
        }
        List<Token> tokens = tokens(displayName);
        if (tokens.isEmpty()) {
            return false;
        }
        int m = q.length();
        int[][] dfa = buildDfa(q);
        boolean[] states = new boolean[m];
        states[0] = true;
        for (Token token : tokens) {
            boolean[] next = new boolean[m];
            boolean any = false;
            for (int state = 0; state < m; state++) {
                if (!states[state]) {
                    continue;
                }
                for (String option : token.options) {
                    int s = state;
                    for (int i = 0; i < option.length(); i++) {
                        s = dfa[s][index(option.charAt(i))];
                        if (s == m) {
                            return true;
                        }
                    }
                    next[s] = true;
                    any = true;
                }
            }
            if (!any) {
                return false;
            }
            states = next;
        }
        return false;
    }

    /** Fold query to lowercase ASCII letters/digits: NFKC, umlaut to v, strip tone marks. */
    static String normalizeQuery(String query) {
        String s = Normalizer.normalize(query, Normalizer.Form.NFKC);
        StringBuilder mapped = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case 'ü', 'ǖ', 'ǘ', 'ǚ', 'ǜ', 'Ü', 'Ǖ', 'Ǘ', 'Ǚ', 'Ǜ' -> mapped.append('v');
                default -> mapped.append(c);
            }
        }
        s = Normalizer.normalize(mapped, Normalizer.Form.NFD);
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.getType(c) == Character.NON_SPACING_MARK) {
                continue;
            }
            char lower = Character.toLowerCase(c);
            if ((lower >= 'a' && lower <= 'z') || (lower >= '0' && lower <= '9')) {
                out.append(lower);
            }
        }
        return out.toString();
    }

    private List<Token> tokens(String name) {
        List<Token> cached = tokenCache.get(name);
        if (cached != null) {
            return cached;
        }
        if (tokenCache.size() >= MAX_CACHE) {
            tokenCache.clear();
        }
        List<Token> computed = tokenize(name);
        List<Token> result = computed == null ? List.of() : List.copyOf(computed);
        tokenCache.put(name, result);
        return result;
    }

    private List<Token> tokenize(String name) {
        List<Token> tokens = new ArrayList<>();
        boolean hasHan = false;
        StringBuilder latin = new StringBuilder();
        for (int i = 0; i < name.length(); ) {
            int cp = name.codePointAt(i);
            i += Character.charCount(cp);
            String[] readings = cp <= Character.MAX_VALUE ? dictionary.readings((char) cp) : null;
            if (readings != null) {
                flushLatin(tokens, latin);
                hasHan = true;
                tokens.add(hanToken(readings));
                continue;
            }
            String folded = foldAscii(cp);
            if (folded.isEmpty()) {
                flushLatin(tokens, latin);
            } else {
                latin.append(folded);
            }
        }
        flushLatin(tokens, latin);
        return hasHan ? tokens : null;
    }

    private static void flushLatin(List<Token> tokens, StringBuilder latin) {
        if (latin.length() > 0) {
            tokens.add(new Token(new String[]{latin.toString()}));
            latin.setLength(0);
        }
    }

    private static Token hanToken(String[] readings) {
        Set<String> options = new LinkedHashSet<>();
        for (String reading : readings) {
            addReading(options, reading);
            if (reading.indexOf('v') >= 0) {
                // Accept both lv/nv-style and lu/nu-style input for readings with ü.
                addReading(options, reading.replace('v', 'u'));
            }
        }
        return new Token(options.toArray(new String[0]));
    }

    private static void addReading(Set<String> options, String reading) {
        if (reading.isEmpty()) {
            return;
        }
        options.add(reading);
        options.add(reading.substring(0, 1));
    }

    /** Fold a non-Han code point to lowercase ASCII letters/digits (empty for separators). */
    private static String foldAscii(int codePoint) {
        String s = Normalizer.normalize(new String(Character.toChars(codePoint)), Normalizer.Form.NFKC);
        s = Normalizer.normalize(s, Normalizer.Form.NFD);
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.getType(c) == Character.NON_SPACING_MARK) {
                continue;
            }
            char lower = Character.toLowerCase(c);
            if ((lower >= 'a' && lower <= 'z') || (lower >= '0' && lower <= '9')) {
                out.append(lower);
            }
        }
        return out.toString();
    }

    private static int index(char c) {
        if (c >= 'a' && c <= 'z') {
            return c - 'a';
        }
        if (c >= '0' && c <= '9') {
            return 26 + (c - '0');
        }
        return 0;
    }

    /** KMP DFA for substring search of {@code q}; states 0..m-1, m means matched. */
    private static int[][] buildDfa(String q) {
        int m = q.length();
        int[] lps = new int[m];
        for (int i = 1, j = 0; i < m; i++) {
            while (j > 0 && q.charAt(i) != q.charAt(j)) {
                j = lps[j - 1];
            }
            if (q.charAt(i) == q.charAt(j)) {
                j++;
            }
            lps[i] = j;
        }
        int[][] dfa = new int[m][ALPHABET];
        for (int state = 0; state < m; state++) {
            for (int a = 0; a < ALPHABET; a++) {
                char c = (char) (a < 26 ? 'a' + a : '0' + (a - 26));
                if (c == q.charAt(state)) {
                    dfa[state][a] = state + 1;
                } else if (state == 0) {
                    dfa[state][a] = 0;
                } else {
                    dfa[state][a] = dfa[lps[state - 1]][a];
                }
            }
        }
        return dfa;
    }

    private static final class Token {
        final String[] options;

        Token(String[] options) {
            this.options = options;
        }
    }
}
