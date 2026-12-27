package dev.wonkevich.stardust.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import dev.wonkevich.stardust.StardustConfigScreen;

/** Кнопка "Настроить" у мода в Mod Menu. Без Mod Menu этот класс просто не загружается. */
public final class StardustModMenu implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return StardustConfigScreen::new;
	}
}
