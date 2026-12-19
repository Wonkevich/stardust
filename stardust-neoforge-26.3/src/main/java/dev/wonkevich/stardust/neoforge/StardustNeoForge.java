package dev.wonkevich.stardust.neoforge;

import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.entity.EntityTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

import dev.wonkevich.stardust.Stardust;
import dev.wonkevich.stardust.StardustCommands;
import dev.wonkevich.stardust.StardustConfigScreen;
import dev.wonkevich.stardust.hud.HudComets;
import dev.wonkevich.stardust.world.CometRenderer;

/** Точка входа NeoForge. Мод только клиентский: на сервере не загружается. */
@Mod(value = Stardust.MOD_ID, dist = Dist.CLIENT)
public final class StardustNeoForge {
	public StardustNeoForge(IEventBus modBus, ModContainer container) {
		Stardust.init(FMLPaths.CONFIGDIR.get());
		container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new StardustConfigScreen(parent));

		modBus.addListener(EntityRenderersEvent.RegisterRenderers.class,
				e -> e.registerEntityRenderer(EntityTypes.EXPERIENCE_ORB, CometRenderer::new));
		// Свой слой поверх всего: на нулевом уровне игра цифру уровня не рисует
		modBus.addListener(RegisterGuiLayersEvent.class, e -> e.registerAboveAll(Stardust.id("comets"), (g, delta) -> HudComets.hudLayer(g)));

		NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, e -> Stardust.tick(Minecraft.getInstance()));
		NeoForge.EVENT_BUS.addListener(RegisterClientCommandsEvent.class, e -> e.getDispatcher().register(
				StardustCommands.<CommandSourceStack>root((src, text) -> src.sendSuccess(() -> text, false), CommandSourceStack::sendFailure)));
	}
}
