package com.goldeniq.khmertext.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.goldeniq.khmertext.KhmerShaper;
import com.goldeniq.khmertext.KhmerVisitor;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * vanilla text drawing (chat, name tags, signs, screens) sees each Khmer syllable as one glyph,
 * drawn shaped (KhmerVisitor, FontStorageKhmerMixin). A string without Khmer takes the original call.
 */
@Mixin(Font.class)
public abstract class FontMixin {
    @WrapOperation(method = {
            "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;",
            "prepare8xTextOutline(Lnet/minecraft/util/FormattedCharSequence;FFI)Lnet/minecraft/client/gui/Font$PreparedText;"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/FormattedCharSequence;accept(Lnet/minecraft/util/FormattedCharSink;)Z"))
    private boolean khmertext$khmerOrdered(FormattedCharSequence text, FormattedCharSink visitor, Operation<Boolean> original) {
        KhmerVisitor v = KhmerVisitor.acquire(visitor);
        return v.finish(original.call(text, v));
    }

    @WrapOperation(method = "prepareText(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/StringDecomposer;iterateFormatted(Ljava/lang/String;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z"))
    private boolean khmertext$khmerString(String text, Style style, FormattedCharSink visitor, Operation<Boolean> original) {
        if (!KhmerShaper.needsShaping(text)) return original.call(text, style, visitor);
        KhmerVisitor v = KhmerVisitor.acquire(visitor);
        return v.finish(original.call(text, style, v));
    }
}
