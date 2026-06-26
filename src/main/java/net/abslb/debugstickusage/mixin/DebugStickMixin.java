package net.abslb.debugstickusage.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DebugStickItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DebugStickItem.class)
public abstract class DebugStickMixin {

    @Invoker("handleInteraction")
    public abstract boolean invokeHandleInteraction(
        ServerPlayer player,
        BlockState state,
        LevelAccessor level,
        BlockPos pos,
        boolean cycle,
        ItemStack itemStackInHand
    );

    @Redirect(
        method = "handleInteraction",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;canUseGameMasterBlocks()Z")
    )
    public boolean NewCanUseDebugStick(ServerPlayer instance){
        return !instance.isSpectator();
    }

    @Inject(
        method = "canDestroyBlock",
        at = @At(
            value = "HEAD"
        ),
        cancellable = true)
    public void OnlyForInstabuild(
        ItemStack itemStack,
        BlockState state,
        Level level,
        BlockPos pos,
        LivingEntity user,
        CallbackInfoReturnable<Boolean> cir) {
        if(user instanceof ServerPlayer player && !player.getAbilities().instabuild) {
            cir.setReturnValue(false);
            cir.cancel();
        }
    }
}
