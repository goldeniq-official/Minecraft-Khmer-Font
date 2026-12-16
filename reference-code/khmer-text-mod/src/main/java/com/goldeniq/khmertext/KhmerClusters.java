package com.goldeniq.khmertext;

/**
 * Khmer for Minecraft's own text renderer. Minecraft draws one glyph per code point, so Khmer is
 * cut into syllables here (a base consonant or vowel with its subscripts and signs: every reordering
 * Khmer needs happens inside one) and each syllable gets a code point of its own in the
 * Supplementary Private Use Area; the font hands out that syllable's shaped picture as the glyph
 * ({@link KhmerFont}). Codes are given once per syllable and never reused, so glyphs vanilla
 * caches stay right; there is room for {@value #CAPACITY} different syllables. Looking up a known
 * syllable allocates nothing. No Minecraft imports.
 */
public final class KhmerClusters {
    private KhmerClusters() {}

    /**
     * At most {@value #CAPACITY} different syllables get a glyph (real Khmer uses a few thousand), and a
     * syllable longer than {@value #MAX_CLUSTER_CHARS} characters gets none: text from a server cannot
     * make the font atlas grow without end or bake a giant glyph. Past either, Khmer is drawn as before.
     */
    public static final int FIRST = 0xF0000, CAPACITY = 8192, LAST = FIRST + CAPACITY - 1, MAX_CLUSTER_CHARS = 12;
    private static final int COENG = 0x17D2, SLOTS = 1 << 17;   // open addressing, at most half full

    private static final String[] KEYS = new String[SLOTS];
    private static final int[] CODES = new int[SLOTS];
    private static final String[] BY_CODE = new String[CAPACITY];
    private static int used;

    /** Khmer letters, signs and symbols (U+1780-17FF, U+19E0-19FF). */
    public static boolean isKhmer(int c) { return (c >= 0x1780 && c <= 0x17FF) || (c >= 0x19E0 && c <= 0x19FF); }

    /** Whether {@code s} has any Khmer. Text without it never leaves the game's own path. */
    public static boolean hasKhmer(CharSequence s) {
        for (int i = 0; i < s.length(); i++) if (isKhmer(s.charAt(i))) return true;
        return false;
    }

    private static boolean isBase(int c) { return c >= 0x1780 && c <= 0x17B3; }
    private static boolean isConsonant(int c) { return c >= 0x1780 && c <= 0x17A2; }
    /** Dependent vowels and signs that belong to the syllable before them, and ZWNJ / ZWJ. */
    private static boolean isMark(int c) {
        return (c >= 0x17B4 && c <= 0x17D1) || c == 0x17D3 || c == 0x17DD || c == 0x200C || c == 0x200D;
    }

    /** Where the cluster starting at {@code i} ends (exclusive). A non-Khmer character is a cluster of its own. */
    public static int clusterEnd(CharSequence s, int i) {
        int n = s.length();
        char c = s.charAt(i);
        if (!isKhmer(c)) return Character.isHighSurrogate(c) && i + 1 < n ? i + 2 : i + 1;
        int j = i + 1;
        if (!isBase(c) && !isMark(c) && c != COENG) return j;   // digits, punctuation, symbols: alone
        while (j < n) {
            char d = s.charAt(j);
            if (d == COENG && j + 1 < n && isConsonant(s.charAt(j + 1))) j += 2;
            else if (isMark(d) || d == COENG) j++;
            else break;
        }
        return j;
    }

    /**
     * The text cursor moved {@code delta} steps (negative = left) in {@code text}, one step being one
     * syllable ({@link #clusterEnd}); outside Khmer that is one code point, exactly like vanilla's
     * Util.offsetByCodepoints. From inside a syllable it goes to that syllable's end (right) or start (left).
     */
    public static int moveCursor(String text, int cursor, int delta) {
        int n = text.length(), c = Math.max(0, Math.min(n, cursor));
        if (delta > 0) {
            for (int k = 0; k < delta && c < n; k++) {
                int s = 0;
                while (s < n) {
                    int e = clusterEnd(text, s);
                    if (e > c) { c = e; break; }
                    s = e;
                }
            }
        } else {
            for (int k = 0; k < -delta && c > 0; k++) {
                int s = 0, prev = 0;
                while (s < c) { prev = s; s = clusterEnd(text, s); }
                c = prev;
            }
        }
        return c;
    }

    /** The code standing for {@code s[from, to)}, or -1 to draw it as before: too long, not in the font, or every code is taken. */
    public static synchronized int codeFor(CharSequence s, int from, int to) {
        if (to - from > MAX_CLUSTER_CHARS) return -1;
        int h = 0;
        for (int i = from; i < to; i++) h = h * 31 + s.charAt(i);
        int slot = (h ^ (h >>> 16)) & (SLOTS - 1);
        while (true) {
            String k = KEYS[slot];
            if (k == null) break;
            if (same(k, s, from, to)) return CODES[slot];
            slot = (slot + 1) & (SLOTS - 1);
        }
        if (used >= CAPACITY) return -1;
        for (int i = from; i < to; i++) if (isKhmer(s.charAt(i)) && !KhmerFont.has(s.charAt(i))) return -1;
        String key = s.subSequence(from, to).toString();   // a new syllable: once per session
        KEYS[slot] = key;
        CODES[slot] = FIRST + used;
        BY_CODE[used] = key;
        return FIRST + used++;
    }

    private static boolean same(String k, CharSequence s, int from, int to) {
        if (k.length() != to - from) return false;
        for (int i = 0; i < k.length(); i++) if (k.charAt(i) != s.charAt(from + i)) return false;
        return true;
    }

    public static boolean isCode(int cp) { return cp >= FIRST && cp < FIRST + CAPACITY && cluster(cp) != null; }

    /** The syllable a code stands for, or null. */
    public static synchronized String cluster(int cp) {
        int i = cp - FIRST;
        return i >= 0 && i < CAPACITY ? BY_CODE[i] : null;
    }

    private static volatile boolean reported;

    /** Whether anything went wrong since the game started (the in-game test asks). */
    public static boolean hasFailed() { return reported; }

    /** Logs the first failure only: the game goes on either way, and one line is enough to find the cause. */
    public static void failed(String what, Throwable t) {
        if (reported) return;
        reported = true;
        org.slf4j.LoggerFactory.getLogger("khmertext").warn("Khmer Text: {} failed; Khmer is drawn unshaped where this happens", what, t);
    }
}
