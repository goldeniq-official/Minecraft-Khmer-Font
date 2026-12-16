package com.goldeniq.khmertext.mixin;

import com.goldeniq.khmertext.KhmerClusters;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.client.gui.components.Whence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Books and other multi-line boxes: one step of the arrow keys, Backspace or Delete is one Khmer syllable. The game
 * steps one UTF-16 unit here, without the Util method that UtilCursorMixin covers. Longer moves are left alone.
 */
@Mixin(MultilineTextField.class)
public abstract class MultilineTextFieldMixin {
    @Shadow private String value;
    @Shadow private int cursor;

    @ModifyVariable(method = "seekCursor", at = @At("HEAD"), argsOnly = true)
    private int khmertext$step(int delta, Whence from) {
        return from == Whence.RELATIVE ? khmertext$syllable(delta) : delta;
    }

    @ModifyVariable(method = "deleteText", at = @At("HEAD"), argsOnly = true)
    private int khmertext$delete(int delta) {
        return khmertext$syllable(delta);
    }

    @Unique
    private int khmertext$syllable(int delta) {
        return Math.abs(delta) == 1 && KhmerClusters.hasKhmer(value) ? KhmerClusters.moveCursor(value, cursor, delta) - cursor : delta;
    }
}
