package com.terraformersmc.modmenu.api;

import net.minecraft.client.gui.screens.Screen;

/** Заглушка API Mod Menu - только для компиляции. */
@FunctionalInterface
public interface ConfigScreenFactory<S extends Screen> {
	S create(Screen parent);
}
