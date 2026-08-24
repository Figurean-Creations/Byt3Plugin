package com.figurean_creations.byt3.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.figurean_creations.byt3.Byt3Settings;
import com.figurean_creations.byt3.helper.Byt3BlockContainer;
import com.figurean_creations.byt3.helper.Byt3BlockHandler;
import net.minecraft.client.Minecraft;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import com.figurean_creations.byt3.Byt3Plugin;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.figuramc.figura.avatar.AvatarManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Dictionary;
import java.util.Iterator;
import java.util.Map;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Shadow
    private ClientLevel level;

    //? if >=1.21.4 {
    @WrapOperation(method = "handleSetTime", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;setTimeFromServer(JJZ)V"))
    public void byt3$daytimeOverride(ClientLevel instance, long l, long m, boolean bl, Operation<Void> original) {
        var hostByt3 = Byt3Plugin.hostInstance;
        if (hostByt3 == null || !(hostByt3.cheatsEnabled() && hostByt3.dayTime.isOverridden())) {
            original.call(instance, l, m, bl);
            return;
        }
        original.call(instance, l, hostByt3.dayTime.getValue(), false);
    }
    //?} else {
    /*@WrapOperation(method = "handleSetTime", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;setDayTime(J)V"))
    public void byt3$daytimeOverride(ClientLevel instance, long l, Operation<Void> original) {
        var hostByt3 = Byt3Plugin.hostInstance;
        if (hostByt3 == null || !(hostByt3.cheatsEnabled() && hostByt3.dayTime.isOverridden())) {
            original.call(instance, l);
            return;
        }
        original.call(instance, hostByt3.dayTime.getValue());
    }*///?}

    @Inject(method = "handleBlockUpdate", at = @At("HEAD"), cancellable = true)
    public void handleBlockUpdateMixin(ClientboundBlockUpdatePacket clientboundBlockUpdatePacket, CallbackInfo ci) {
        if (level == null || !level.isClientSide || !Byt3Settings.CHEATS.getBool()) return;
        BlockPos updated = clientboundBlockUpdatePacket.getPos();
        if (Byt3Plugin.fakeExistsAt(updated)) {
            BlockState state = clientboundBlockUpdatePacket.getBlockState();
            BlockEntity entity;
            if (state.hasBlockEntity()) {
                entity = level.getBlockEntity(updated);
            } else {
                entity = null;
            }
            Minecraft.getInstance().execute(() -> {
                Byt3BlockHandler.REAL_BLOCKS.put(updated, new Byt3BlockContainer(updated, state, entity));
                if (!AvatarManager.panic && !(Byt3Plugin.hostInstance != null && Byt3Plugin.hostInstance.fakeBlocksDisabled)) {
                    Byt3BlockHandler.setBlock(Byt3BlockHandler.BLOCKS.get(updated), level);
                }
            });
            if (!AvatarManager.panic && !(Byt3Plugin.hostInstance != null && Byt3Plugin.hostInstance.fakeBlocksDisabled)) {
                ci.cancel();
                return;
            }
        }
    }
}
