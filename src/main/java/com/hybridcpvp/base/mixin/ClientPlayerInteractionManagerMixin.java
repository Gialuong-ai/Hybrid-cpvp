package com.hybridcpvp.base.mixin;

import com.hybridcpvp.base.core.Module;
import com.hybridcpvp.base.core.ModuleManager;
import com.hybridcpvp.base.modules.PacketMine;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManagerMixin {

    @Inject(method = "attackBlock", at = @At("HEAD"), cancellable = true)
    private void hybrid$onAttackBlock(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        Module module = ModuleManager.get().getById("packet-mine");
        if (module instanceof PacketMine packetMine && packetMine.isEnabled()) {
            packetMine.startMining(pos, direction);
            cir.setReturnValue(false);
        }
    }
}
