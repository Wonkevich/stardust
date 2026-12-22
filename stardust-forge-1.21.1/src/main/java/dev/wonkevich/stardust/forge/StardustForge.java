package dev.wonkevich.stardust.forge;

import net.minecraft.commands.CommandSourceStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

import dev.wonkevich.stardust.Stardust;
import dev.wonkevich.stardust.StardustCommands;
import dev.wonkevich.stardust.StardustConfigScreen;

/**
 * Точка входа Forge. Мод только клиентский: на сервере ничего не делает.
 * Тик, слой интерфейса и отрисовка комет подключены миксинами (MinecraftTickMixin, HudLayerMixin, EntityRenderersMixin).
 */
@Mod(Stardust.MOD_ID)
public final class StardustForge {
	public StardustForge(FMLJavaModLoadingContext context) {
		if (FMLEnvironment.dist != Dist.CLIENT) {
			return;
		}

		Stardust.init(FMLPaths.CONFIGDIR.get());
		context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
				() -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new StardustConfigScreen(parent)));
		MinecraftForge.EVENT_BUS.addListener((RegisterClientCommandsEvent e) -> e.getDispatcher().register(
				StardustCommands.<CommandSourceStack>root((src, text) -> src.sendSuccess(() -> text, false), CommandSourceStack::sendFailure)));
	}
}
