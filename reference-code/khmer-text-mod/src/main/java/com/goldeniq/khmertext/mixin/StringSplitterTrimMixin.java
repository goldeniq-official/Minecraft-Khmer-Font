package com.goldeniq.khmertext.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.goldeniq.khmertext.KhmerShaper;
import com.goldeniq.khmertext.KhmerMeasure;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSink;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** trimToWidth(StringVisitable) measures each part's Khmer by its shaped width (see KhmerMeasure). */
@Mixin(targets = "net.minecraft.client.StringSplitter$1")
public abstract class StringSplitterTrimMixin {
    @WrapOperation(method = "accept(Lnet/minecraft/network/chat/Style;Ljava/lang/String;)Ljava/util/Optional;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/StringDecomposer;iterateFormatted(Ljava/lang/String;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z"))
    private boolean khmertext$khmerTrim(String text, Style style, FormattedCharSink visitor, Operation<Boolean> original) {
        if (!KhmerShaper.needsShaping(text)) return original.call(text, style, visitor);
        KhmerMeasure m = KhmerMeasure.acquire(visitor, false);
        return m.finish(original.call(text, style, m));
    }
}
