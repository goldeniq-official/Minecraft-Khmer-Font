package com.goldeniq.khmertext.mixin;

import com.goldeniq.khmertext.KhmerClusters;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Arrow keys, Backspace, Delete and shift-select in single-line fields (chat, anvil, search, and since 26.4 signs) step
 * a whole Khmer syllable, never into one. Text without Khmer takes vanilla's own code-point stepping.
 */
@Mixin(Util.class)
public abstract class UtilCursorMixin {
    @Inject(method = "offsetByCodepoints(Ljava/lang/String;II)I", at = @At("HEAD"), cancellable = true)
    private static void khmertext$khmerCursor(String text, int cursor, int delta, CallbackInfoReturnable<Integer> cir) {
        if (KhmerClusters.hasKhmer(text)) cir.setReturnValue(KhmerClusters.moveCursor(text, cursor, delta));
    }
}
