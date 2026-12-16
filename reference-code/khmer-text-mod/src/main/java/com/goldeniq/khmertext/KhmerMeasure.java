package com.goldeniq.khmertext;

import java.util.BitSet;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.StringSplitter;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSink;

/**
 * Wrapping, trimming and cursor maths for Khmer (StringSplitterMixin). Those walk the real characters
 * and use their indices to cut strings, so the characters are passed on unchanged; only their widths
 * change: while a Khmer syllable goes by, its first character is measured as the syllable's shaped
 * glyph (the same one the renderer draws, KhmerGlyph) and the rest as nothing. A line therefore
 * breaks where the shaped text really ends, never inside a syllable, and between words ({@link KhmerLines}) when the
 * game is looking for a line break ({@link LineBreaker}). One per thread, reused.
 */
public final class KhmerMeasure implements FormattedCharSink {
    /** The game's line-break finder (LineBreakFinderMixin): told where a Khmer word ends, as a space tells it for Latin. */
    public interface LineBreaker { void khmertext$mayBreakBefore(int index, Style style); }

    private static final int NONE = -1, ZERO = -2;
    private static final ThreadLocal<KhmerMeasure> MINE = ThreadLocal.withInitial(KhmerMeasure::new);
    /** Visits with Khmer in flight, any thread: the width wrapper's fast path when it is 0. */
    private static final AtomicInteger ACTIVE = new AtomicInteger();

    private FormattedCharSink delegate;
    private boolean backwards, stopped, inUse;
    private final StringBuilder run = new StringBuilder(64), forward = new StringBuilder(64);
    private final int[] runIndex = new int[256], starts = new int[257];
    /** The thread's own instance, which the width wrapper reads (a nested visit uses a second one). */
    private KhmerMeasure owner;
    private Style runStyle;
    /** What the next width question for this thread should measure instead (NONE = the character itself). */
    private int substitute = NONE;

    /** The font's width function, with Khmer syllables weighed as {@link KhmerMeasure} says. */
    public static StringSplitter.WidthProvider wrap(StringSplitter.WidthProvider font) {
        return (cp, style) -> {
            if (ACTIVE.get() == 0) return font.getWidth(cp, style);
            KhmerMeasure m = MINE.get();
            int sub = m.substitute;
            if (sub == NONE) return font.getWidth(cp, style);
            m.substitute = NONE;
            return sub == ZERO ? 0f : font.getWidth(sub, style);
        };
    }

    public static KhmerMeasure acquire(FormattedCharSink delegate, boolean backwards) {
        KhmerMeasure m = MINE.get();
        if (m.inUse) m = new KhmerMeasure();
        m.inUse = true;
        m.owner = MINE.get();
        m.delegate = delegate;
        m.backwards = backwards;
        m.stopped = false;
        m.run.setLength(0);
        return m;
    }

    public boolean finish(boolean visited) {
        boolean ok = visited && !stopped && flush(false);
        delegate = null;
        runStyle = null;
        inUse = false;
        return ok && !stopped;
    }

    @Override
    public boolean accept(int index, Style style, int codePoint) {
        if (stopped) return false;
        if (KhmerClusters.isKhmer(codePoint)) {
            if (run.length() > 0 && style != runStyle && !flush(false)) return false;
            if (run.length() == runIndex.length && !flush(true)) return false;
            if (run.length() == 0) runStyle = style;
            runIndex[run.length()] = index;
            run.append((char) codePoint);
            return true;
        }
        if (run.length() > 0 && !flush(false)) return false;
        if (!delegate.accept(index, style, codePoint)) { stopped = true; return false; }
        return true;
    }

    /**
     * Pass the held characters on, in the order they came, each with the width it should have. With {@code more} the
     * buffer was full and the text goes on, so the syllable still arriving stays held.
     */
    private boolean flush(boolean more) {
        int n = run.length();
        if (n == 0) return true;
        forward.setLength(0);
        if (backwards) for (int i = n - 1; i >= 0; i--) forward.append(run.charAt(i));
        else forward.append(run);
        int done = n;   // how many of the held characters were passed on
        ACTIVE.incrementAndGet();
        try {
            if (!backwards) {
                BitSet breaks = delegate instanceof LineBreaker ? KhmerLines.breaks(forward) : null;
                for (int s = 0; s < n && !stopped; ) {
                    int e = KhmerClusters.clusterEnd(forward, s);
                    if (more && e == n && s > 0) { done = s; break; }
                    if (breaks != null && breaks.get(s)) ((LineBreaker) delegate).khmertext$mayBreakBefore(runIndex[s], runStyle);
                    int code = KhmerClusters.codeFor(forward, s, e);
                    for (int k = s; k < e && !stopped; k++) emit(k, k, code < 0 ? NONE : k == s ? code : ZERO);
                    s = e;
                }
            } else {
                // the syllables in reverse, each from its last character to its first (still one weight each)
                int count = 0;
                for (int s = 0; s < n; s = KhmerClusters.clusterEnd(forward, s)) starts[count++] = s;
                starts[count] = n;
                int first = more && count > 1 ? 1 : 0;
                done = n - starts[first];
                for (int c = count - 1; c >= first && !stopped; c--) {
                    int s = starts[c], e = starts[c + 1], code = KhmerClusters.codeFor(forward, s, e);
                    for (int k = e - 1; k >= s && !stopped; k--) emit(n - 1 - k, k, code < 0 ? NONE : k == s ? code : ZERO);
                }
            }
        } finally {
            owner.substitute = NONE;
            ACTIVE.decrementAndGet();
        }
        if (stopped) done = n;
        System.arraycopy(runIndex, done, runIndex, 0, n - done);
        run.delete(0, done);
        return !stopped;
    }

    /** Hand one held character on ({@code held} = its place in the run as it came, {@code k} = in forward order). */
    private void emit(int held, int k, int weight) {
        owner.substitute = weight;
        if (!delegate.accept(runIndex[held], runStyle, forward.charAt(k))) stopped = true;
        owner.substitute = NONE;
    }
}
