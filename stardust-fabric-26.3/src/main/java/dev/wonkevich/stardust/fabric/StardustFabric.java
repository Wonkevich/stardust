package dev.wonkevich.stardust.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.world.entity.EntityTypes;

import dev.wonkevich.stardust.Stardust;
import dev.wonkevich.stardust.StardustCommands;
import dev.wonkevich.stardust.hud.HudComets;
import dev.wonkevich.stardust.world.CometRenderer;

/** Точка входа Fabric. */
public final class StardustFabric implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Stardust.init(FabricLoader.getInstance().getConfigDir());
		EntityRendererRegistry.register(EntityTypes.EXPERIENCE_ORB, CometRenderer::new);
		// Свой слой, а не к цифре уровня: на нулевом уровне игра её не рисует
		HudElementRegistry.addLast(Stardust.id("comets"), (g, delta) -> HudComets.hudLayer(g));
		ClientTickEvents.END_CLIENT_TICK.register(Stardust::tick);

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
				StardustCommands.<FabricClientCommandSource>root(FabricClientCommandSource::sendFeedback, FabricClientCommandSource::sendError)));
	}
}
