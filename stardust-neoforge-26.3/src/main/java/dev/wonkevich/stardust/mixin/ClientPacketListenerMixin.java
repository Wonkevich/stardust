package dev.wonkevich.stardust.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;

import dev.wonkevich.stardust.world.Pickups;

/** Подбор шарика опыта: вместо ванильного «втягивания» и звука - наша комета. Предметы не трогаем. */
@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
	@Inject(method = "handleTakeItemEntity", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",
			shift = At.Shift.AFTER), cancellable = true)
	private void stardust$pickup(ClientboundTakeItemEntityPacket packet, CallbackInfo ci) {
		if (Pickups.handle(packet.getItemId(), packet.getPlayerId())) {
			ci.cancel();
		}
	}
}
