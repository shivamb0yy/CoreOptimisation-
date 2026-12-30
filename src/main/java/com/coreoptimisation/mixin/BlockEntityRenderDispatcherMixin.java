package com.coreoptimisation.mixin;

import com.coreoptimisation.Visibility;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityRenderDispatcherMixin {
    @Inject(method = "tryExtractRenderState", at = @At("HEAD"), cancellable = true)
    private void coreoptimisation$occlusion(CallbackInfoReturnable<BlockEntityRenderState> cir,
                                            @Local(argsOnly = true) BlockEntity blockEntity,
                                            @Local(argsOnly = true) boolean isGloballyRendered) {
        // Beacon beam jaisi globally rendered cheezon ko nahi chhedna
        if (!isGloballyRendered && Visibility.isHidden(blockEntity)) {
            cir.setReturnValue(null);
        }
    }
}
