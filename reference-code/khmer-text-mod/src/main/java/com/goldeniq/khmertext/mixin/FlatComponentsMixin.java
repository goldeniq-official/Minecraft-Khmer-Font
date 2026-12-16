package com.goldeniq.khmertext.mixin;

import com.goldeniq.khmertext.KhmerClusters;
import com.goldeniq.khmertext.KhmerMeasure;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSink;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Wrapping styled text (chat, tooltips, book pages): the same as StringSplitterMixin's wrapping of plain strings. */
@Mixin(targets = "net.minecraft.client.StringSplitter$FlatComponents")
public abstract class FlatComponentsMixin {
    @WrapOperation(method = "findNextLineBreak",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/StringDecomposer;iterateFormatted(Ljava/lang/String;ILnet/minecraft/network/chat/Style;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z"))
    private boolean khmertext$khmerWrap(String text, int start, Style style, Style resetStyle, FormattedCharSink visitor, Operation<Boolean> original) {
        if (!KhmerClusters.hasKhmer(text)) return original.call(text, start, style, resetStyle, visitor);
        KhmerMeasure m = KhmerMeasure.acquire(visitor, false);
        return m.finish(original.call(text, start, style, resetStyle, m));
    }
}
