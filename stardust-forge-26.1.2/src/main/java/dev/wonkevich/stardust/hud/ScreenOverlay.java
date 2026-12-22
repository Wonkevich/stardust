package dev.wonkevich.stardust.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.gui.screens.inventory.GrindstoneScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.Slot;

import dev.wonkevich.stardust.StardustConfig;
import dev.wonkevich.stardust.compat.Compat;
import dev.wonkevich.stardust.compat.Gfx;
import dev.wonkevich.stardust.mixin.ContainerScreenAccessor;

/**
 * Экраны, где работает опыт (чародейский стол, наковальня, точило, печи, торговля, экран смерти):
 * полоска опыта видна поверх затемнения фона, а кометы летают поверх всего окна.
 */
public final class ScreenOverlay {
	/** Во всех этих окнах слот с результатом - третий (0 и 1 - входные). */
	private static final int RESULT_SLOT = 2;

	private ScreenOverlay() {
	}

	/** Нужна ли этому экрану полоска поверх затемнения. */
	public static boolean wants(Screen s) {
		if (s == null || !StardustConfig.enabled || !StardustConfig.screens) {
			return false;
		}

		LocalPlayer p = Minecraft.getInstance().player;

		if (p == null || p.isCreative() || p.isSpectator()) {
			return false;
		}

		return s instanceof EnchantmentScreen || s instanceof AnvilScreen || s instanceof GrindstoneScreen
				|| s instanceof AbstractFurnaceScreen || s instanceof MerchantScreen || s instanceof DeathScreen;
	}

	/** Сейчас открыт такой экран: кометы рисуются поверх него, а не в обычном интерфейсе. */
	public static boolean active() {
		return wants(Compat.screen(Minecraft.getInstance()));
	}

	/** После затемнения фона, но до окна: полоска опыта и цифра уровня. */
	public static void background(Screen screen, GuiGraphicsExtractor g) {
		if (!wants(screen)) {
			return;
		}

		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;
		XpBar.frame(p);
		int x = (g.guiWidth() - HudComets.BAR_WIDTH) / 2;
		int y = g.guiHeight() - 29;
		Gfx.xpBarBackground(g, x, y);
		int fill = (int) (XpBar.progress(p) * (HudComets.BAR_WIDTH + 1));

		if (fill > 0) {
			if (BarTint.barTinted()) {
				BarTint.progress(g, x, y, fill);
			} else {
				Gfx.xpBarProgress(g, x, y, fill);
			}
		}

		int level = XpBar.level(p.experienceLevel);

		if (level > 0) {
			BarTint.drawLevel(g, mc.font, level);
		}
	}

	/** После всего окна: кометы и вспышки поверх. */
	public static void foreground(Screen screen, GuiGraphicsExtractor g) {
		if (!wants(screen)) {
			return;
		}

		Gfx.beginTop(g);
		HudComets.draw(g);
		Gfx.endTop(g);
	}

	/** Уровни ушли. Если это зачарование или наковальня - опыт улетает в предмет. */
	static void spent(int levels) {
		Minecraft mc = Minecraft.getInstance();
		Screen s = Compat.screen(mc);

		if (!wants(s) || !StardustConfig.hudComets) {
			return;
		}

		float[] to = null;

		if (s instanceof EnchantmentScreen es) {
			// Предмет на столе - в первом слоте
			to = slotCenter(es, 0);
		} else if (s instanceof AnvilScreen as) {
			// Готовый предмет уже «в руке» у курсора, а если забрали шифтом - летим в слот результата
			if (!as.getMenu().getCarried().isEmpty()) {
				to = new float[] {Compat.mouseGuiX(mc), Compat.mouseGuiY(mc)};
			} else {
				to = slotCenter(as, RESULT_SLOT);
			}
		}

		if (to != null) {
			HudComets.spend(levels, to[0], to[1]);
		}
	}

	private static float[] slotCenter(AbstractContainerScreen<?> screen, int index) {
		if (index >= screen.getMenu().slots.size()) {
			return null;
		}

		Slot slot = screen.getMenu().slots.get(index);
		ContainerScreenAccessor acc = (ContainerScreenAccessor) screen;
		return new float[] {acc.stardust$leftPos() + slot.x + 8, acc.stardust$topPos() + slot.y + 8};
	}
}
