package com.coreoptimisation.mixin;

import com.coreoptimisation.Visibility;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelExtractor.class)
public class LevelExtractorMixin {
    @ModifyReturnValue(method = "isEntityVisible", at = @At("RETURN"))
    private boolean coreoptimisation$occlusion(boolean visible, @Local(argsOnly = true) Entity entity) {
        return visible && !Visibility.isHidden(entity);
    }
}
