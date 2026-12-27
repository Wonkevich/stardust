package com.terraformersmc.modmenu.api;

/**
 * Заглушка API Mod Menu - только для компиляции (в мод не попадает).
 * В игре используется настоящий интерфейс из Mod Menu, если он установлен.
 */
public interface ModMenuApi {
	default ConfigScreenFactory<?> getModConfigScreenFactory() {
		return parent -> null;
	}
}
