package com.goldeniq.khmertext.mixin;

import com.goldeniq.khmertext.KhmerClusters;
import com.goldeniq.khmertext.KhmerGlyph;
import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A new GUI scale: Khmer glyphs are drawn again at the new pixel size (KhmerGlyph). */
@Mixin(Window.class)
public abstract class WindowMixin {
    @Inject(method = "setGuiScale(I)V", at = @At("TAIL"))
    private void khmertext$redrawKhmer(int scale, CallbackInfo ci) {
        try {
            KhmerGlyph.guiScaleChanged(scale);
        } catch (Throwable t) {
            KhmerClusters.failed("redrawing Khmer at the new GUI scale", t);   // the glyphs keep their old size
        }
    }
}
