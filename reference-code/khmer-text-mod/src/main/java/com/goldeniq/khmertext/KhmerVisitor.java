package com.goldeniq.khmertext;

import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSink;

/**
 * Sits between Minecraft's text and its text renderer (FontMixin): every character goes straight
 * through, except Khmer, which is held until its syllable ends and then passed on as that syllable's
 * one glyph ({@link KhmerClusters}, drawn shaped by {@link KhmerGlyph}). One per thread, reused, so
 * drawing and measuring text allocates nothing.
 */
public final class KhmerVisitor implements FormattedCharSink {
    private static final ThreadLocal<KhmerVisitor> MINE = ThreadLocal.withInitial(KhmerVisitor::new);

    private FormattedCharSink delegate;
    private final StringBuilder run = new StringBuilder(64);
    private final int[] runIndex = new int[256];
    private Style runStyle;
    private boolean stopped, inUse;

    /** A visitor that folds Khmer syllables for {@code delegate}; hand it to {@link #finish} afterwards. */
    public static KhmerVisitor acquire(FormattedCharSink delegate) {
        KhmerVisitor v = MINE.get();
        if (v.inUse) v = new KhmerVisitor();   // text measured while drawing text: rare, keep it correct
        v.inUse = true;
        v.delegate = delegate;
        v.stopped = false;
        v.run.setLength(0);
        return v;
    }

    /** Pass on what is still held; {@return what the visit should return} */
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
            run.append((char) codePoint);   // all Khmer is in the BMP
            return true;
        }
        if (run.length() > 0 && !flush(false)) return false;
        if (!delegate.accept(index, style, codePoint)) { stopped = true; return false; }
        return true;
    }

    /**
     * Hand the held Khmer on, one glyph per syllable (or as it was, if the syllable has no code). With {@code more}
     * the buffer was full and the text goes on, so the last syllable, which may not be whole yet, stays held.
     */
    private boolean flush(boolean more) {
        int n = run.length(), i = 0;
        while (i < n) {
            int end = KhmerClusters.clusterEnd(run, i);
            if (more && end == n && i > 0) break;
            int code = KhmerClusters.codeFor(run, i, end);
            if (code >= 0) {
                if (!delegate.accept(runIndex[i], runStyle, code)) stopped = true;
            } else {
                for (int k = i; k < end && !stopped; k++)
                    if (!delegate.accept(runIndex[k], runStyle, run.charAt(k))) stopped = true;
            }
            if (stopped) break;
            i = end;
        }
        if (stopped) i = n;
        System.arraycopy(runIndex, i, runIndex, 0, n - i);
        run.delete(0, i);
        return !stopped;
    }
}
