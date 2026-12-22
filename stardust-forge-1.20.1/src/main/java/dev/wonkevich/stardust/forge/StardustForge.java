package dev.wonkevich.stardust.forge;

import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

import dev.wonkevich.stardust.Stardust;
import dev.wonkevich.stardust.StardustCommands;
import dev.wonkevich.stardust.StardustConfigScreen;
import dev.wonkevich.stardust.hud.HudComets;
import dev.wonkevich.stardust.world.CometRenderer;

/** Точка входа Forge. Мод только клиентский: на сервере ничего не делает. */
@Mod(Stardust.MOD_ID)
public final class StardustForge {
	public StardustForge() {
		if (FMLEnvironment.dist != Dist.CLIENT) {
			return;
		}

		Stardust.init(FMLPaths.CONFIGDIR.get());
		ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
				() -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new StardustConfigScreen(parent)));

		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(EntityType.EXPERIENCE_ORB, CometRenderer::new));
		// Свой слой поверх интерфейса: на нулевом уровне игра цифру уровня не рисует
		modBus.addListener((RegisterGuiOverlaysEvent e) -> e.registerAboveAll("comets", (gui, g, partial, w, h) -> HudComets.hudLayer(g)));

		MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
			if (e.phase == TickEvent.Phase.END) {
				Stardust.tick(Minecraft.getInstance());
			}
		});
		MinecraftForge.EVENT_BUS.addListener((RegisterClientCommandsEvent e) -> e.getDispatcher().register(
				StardustCommands.<CommandSourceStack>root((src, text) -> src.sendSuccess(() -> text, false), CommandSourceStack::sendFailure)));
	}
}
