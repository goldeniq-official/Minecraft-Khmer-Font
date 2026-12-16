package com.goldeniq.khmertext.mixin;

import com.goldeniq.khmertext.KhmerMeasure;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The end of a Khmer word is a place to break, remembered where the game remembers the last space. The game drops the
 * space it breaks at; at a word end there is nothing to drop, so the break is reported as not being at a space.
 */
@Mixin(targets = "net.minecraft.client.StringSplitter$LineBreakFinder")
public abstract class LineBreakFinderMixin implements KhmerMeasure.LineBreaker {
    @Shadow private int lastSpace;
    @Shadow private Style lastSpaceStyle;
    @Shadow private int offset;
    @Unique private int khmertext$wordEnd = -1;

    @Override
    public void khmertext$mayBreakBefore(int index, Style style) {
        lastSpace = khmertext$wordEnd = index + offset;
        lastSpaceStyle = style;
    }

    @ModifyArg(method = "accept", index = 1,
            at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/client/StringSplitter$LineBreakFinder;lineBreakFound(IILnet/minecraft/network/chat/Style;)Z"))
    private int khmertext$keepTheLetter(int codePoint) {
        return lastSpace == khmertext$wordEnd ? 0 : codePoint;
    }

    @Inject(method = "resetForNewLine", at = @At("TAIL"))
    private void khmertext$newLine(CallbackInfo ci) {
        khmertext$wordEnd = -1;
    }
}
