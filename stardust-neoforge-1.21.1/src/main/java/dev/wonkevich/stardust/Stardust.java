package dev.wonkevich.stardust;

import java.nio.file.Path;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;

import dev.wonkevich.stardust.compat.Compat;
import dev.wonkevich.stardust.hud.Death;
import dev.wonkevich.stardust.hud.HudComets;
import dev.wonkevich.stardust.world.Comets;

/** Stardust: опыт летит кометами и влетает прямо в полоску опыта. Чисто клиентский мод. */
public final class Stardust {
	public static final String MOD_ID = "stardust";
	public static final Logger LOGGER = LoggerFactory.getLogger("Stardust");

	/** Экран, который откроем на следующем тике: из команды сразу открыть нельзя - чат закроется и закроет его. */
	private static Supplier<Screen> pendingScreen;

	private Stardust() {
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	public static void init(Path configDir) {
		StardustConfig.load(configDir.resolve(MOD_ID + ".json"));
	}

	/** Открыть настройки на следующем тике (команда приходит, пока открыт чат). */
	public static void requestSettings() {
		requestScreen(() -> new StardustConfigScreen(null));
	}

	public static void requestScreen(Supplier<Screen> screen) {
		pendingScreen = screen;
	}

	public static void tick(Minecraft mc) {
		// Смерть - раньше шариков: выпавший при смерти опыт появляется в тот же тик
		Death.tick(mc);
		Comets.tick(mc);
		HudComets.tick(mc);

		if (pendingScreen != null && Compat.screen(mc) == null) {
			Supplier<Screen> screen = pendingScreen;
			pendingScreen = null;
			Compat.setScreen(mc, screen.get());
		}
	}
}
