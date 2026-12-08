package com.goldeniq.khmertext.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.goldeniq.khmertext.KhmerShaper;
import com.goldeniq.khmertext.KhmerMeasure;
import com.goldeniq.khmertext.KhmerVisitor;
import net.minecraft.client.StringSplitter;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * text widths measure Khmer the way it is drawn: one shaped glyph per syllable. Wrapping, trimming
 * and the cursor (which cut strings by index) keep the real characters and weigh each syllable by its
 * shaped width on its first character (KhmerMeasure). A string without Khmer takes the original call.
 */
@Mixin(StringSplitter.class)
public abstract class StringSplitterMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true)
    private static StringSplitter.WidthProvider khmertext$khmerWidths(StringSplitter.WidthProvider font) {
        return KhmerMeasure.wrap(font);
    }

    @WrapOperation(method = "plainIndexAtWidth(Ljava/lang/String;ILnet/minecraft/network/chat/Style;)I",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/StringDecomposer;iterate(Ljava/lang/String;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z"))
    private boolean khmertext$khmerForwards(String text, Style style, FormattedCharSink visitor, Operation<Boolean> original) {
        if (!KhmerShaper.needsShaping(text)) return original.call(text, style, visitor);
        KhmerMeasure m = KhmerMeasure.acquire(visitor, false);
        return m.finish(original.call(text, style, m));
    }

    @WrapOperation(method = "plainTailByWidth(Ljava/lang/String;ILnet/minecraft/network/chat/Style;)Ljava/lang/String;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/StringDecomposer;iterateBackwards(Ljava/lang/String;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z"))
    private boolean khmertext$khmerBackwards(String text, Style style, FormattedCharSink visitor, Operation<Boolean> original) {
        if (!KhmerShaper.needsShaping(text)) return original.call(text, style, visitor);
        KhmerMeasure m = KhmerMeasure.acquire(visitor, true);
        return m.finish(original.call(text, style, m));
    }

    @WrapOperation(method = "findLineBreak(Ljava/lang/String;ILnet/minecraft/network/chat/Style;)I",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/StringDecomposer;iterateFormatted(Ljava/lang/String;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z"))
    private boolean khmertext$khmerEnding(String text, Style style, FormattedCharSink visitor, Operation<Boolean> original) {
        if (!KhmerShaper.needsShaping(text)) return original.call(text, style, visitor);
        KhmerMeasure m = KhmerMeasure.acquire(visitor, false);
        return m.finish(original.call(text, style, m));
    }

    @WrapOperation(method = {"splitLines(Ljava/lang/String;ILnet/minecraft/network/chat/Style;ZLnet/minecraft/client/StringSplitter$LinePosConsumer;)V",
            "splitLines(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/network/chat/Style;Ljava/util/function/BiConsumer;)V"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/StringDecomposer;iterateFormatted(Ljava/lang/String;ILnet/minecraft/network/chat/Style;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z"))
    private boolean khmertext$khmerWrap(String text, int start, Style style, Style resetStyle, FormattedCharSink visitor, Operation<Boolean> original) {
        if (!KhmerShaper.needsShaping(text)) return original.call(text, start, style, resetStyle, visitor);
        KhmerMeasure m = KhmerMeasure.acquire(visitor, false);
        return m.finish(original.call(text, start, style, resetStyle, m));
    }

    @WrapOperation(method = "stringWidth(Lnet/minecraft/util/FormattedCharSequence;)F",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/FormattedCharSequence;accept(Lnet/minecraft/util/FormattedCharSink;)Z"))
    private boolean khmertext$khmerOrdered(FormattedCharSequence text, FormattedCharSink visitor, Operation<Boolean> original) {
        KhmerVisitor v = KhmerVisitor.acquire(visitor);
        return v.finish(original.call(text, v));
    }

    @WrapOperation(method = "stringWidth(Ljava/lang/String;)F",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/StringDecomposer;iterateFormatted(Ljava/lang/String;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z"))
    private boolean khmertext$khmerString(String text, Style style, FormattedCharSink visitor, Operation<Boolean> original) {
        if (!KhmerShaper.needsShaping(text)) return original.call(text, style, visitor);
        KhmerVisitor v = KhmerVisitor.acquire(visitor);
        return v.finish(original.call(text, style, v));
    }

    @WrapOperation(method = "stringWidth(Lnet/minecraft/network/chat/FormattedText;)F",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/StringDecomposer;iterateFormatted(Lnet/minecraft/network/chat/FormattedText;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z"))
    private boolean khmertext$khmerVisitable(FormattedText text, Style style, FormattedCharSink visitor, Operation<Boolean> original) {
        KhmerVisitor v = KhmerVisitor.acquire(visitor);
        return v.finish(original.call(text, style, v));
    }
}
