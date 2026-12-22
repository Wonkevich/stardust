package dev.wonkevich.stardust;

import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import dev.wonkevich.stardust.compat.Compat;

/** Настройки в стиле ванильных. Открываются из Mod Menu или командой /stardust. Сохраняются при закрытии. */
public class StardustConfigScreen extends OptionsSubScreen {
	private Button colorA;
	private Button colorB;

	public StardustConfigScreen(Screen parent) {
		super(parent, Minecraft.getInstance().options, Component.translatable("stardust.config.title"));
	}

	@Override
	protected void addOptions() {
		this.list.addHeader(Component.translatable("stardust.config.section.general"));
		this.list.addBig(style());
		this.list.addSmall(
				toggle("enabled", StardustConfig.enabled, v -> StardustConfig.enabled = v),
				toggle("hud_comets", StardustConfig.hudComets, v -> StardustConfig.hudComets = v),
				toggle("screen_effects", StardustConfig.screens, v -> StardustConfig.screens = v),
				toggle("smooth_bar", StardustConfig.smoothBar, v -> StardustConfig.smoothBar = v));

		this.list.addHeader(Component.translatable("stardust.config.section.colors"));
		colorA = colorButton("color_a", () -> StardustConfig.colorA, c -> StardustConfig.colorA = c);
		colorB = colorButton("color_b", () -> StardustConfig.colorB, c -> StardustConfig.colorB = c);
		Button mode = Button.builder(modeLabel(), b -> {
			StardustConfig.colorMode = StardustConfig.colorMode.next();
			b.setMessage(modeLabel());
			b.setTooltip(modeTooltip());
			updateColorButtons();
		}).width(150).tooltip(modeTooltip()).build();
		this.list.addSmall(mode,
				percent("color_speed", StardustConfig.colorSpeed, 25, 300, v -> StardustConfig.colorSpeed = v).createButton(this.options));
		this.list.addSmall(colorA, colorB);
		this.list.addSmall(
				toggle("tint_bar", StardustConfig.tintBar, v -> StardustConfig.tintBar = v),
				toggle("tint_level", StardustConfig.tintLevel, v -> StardustConfig.tintLevel = v));
		updateColorButtons();

		this.list.addHeader(Component.translatable("stardust.config.section.look"));
		this.list.addSmall(
				percent("trail_length", StardustConfig.trailLength, 25, 200, v -> StardustConfig.trailLength = v),
				percent("brightness", StardustConfig.brightness, 25, 200, v -> StardustConfig.brightness = v),
				percent("size", StardustConfig.size, 50, 200, v -> StardustConfig.size = v));

		this.list.addHeader(Component.translatable("stardust.config.section.sound"));
		this.list.addSmall(
				toggle("melody", StardustConfig.melody, v -> StardustConfig.melody = v),
				percent("volume", StardustConfig.volume, 0, 100, v -> StardustConfig.volume = v));
	}

	@Override
	protected void addFooter() {
		LinearLayout row = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
		row.addChild(Button.builder(Component.translatable("stardust.config.reset"), b -> {
			// Не пересобираем этот экран: у настроек ванили общий макет, и старые кнопки остались бы под новыми.
			// Открываем настройки заново - все кнопки сразу со сброшенными значениями
			StardustConfig.reset();
			StardustConfig.save();
			Compat.setScreen(Minecraft.getInstance(), new StardustConfigScreen(this.lastScreen));
		}).width(150).build());
		row.addChild(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose()).width(150).build());
	}

	@Override
	public void removed() {
		StardustConfig.save();
		super.removed();
	}

	private static Component modeLabel() {
		return Component.translatable("stardust.config.color_mode",
				Component.translatable("stardust.color_mode." + StardustConfig.colorMode.key()));
	}

	private static Tooltip modeTooltip() {
		return Tooltip.create(Component.translatable("stardust.color_mode." + StardustConfig.colorMode.key() + ".tooltip"));
	}

	/** Свои цвета нужны только режимам «один цвет» и «градиент». */
	private void updateColorButtons() {
		ColorMode m = StardustConfig.colorMode;
		colorA.active = m == ColorMode.SOLID || m == ColorMode.GRADIENT;
		colorB.active = m == ColorMode.GRADIENT;
	}

	/** Вернулись из палитры: экран не пересоздаётся, поэтому обновляем подписи цветов сами. */
	@Override
	public void added() {
		super.added();

		if (colorA != null && colorB != null) {
			colorA.setMessage(colorLabel("color_a", StardustConfig.colorA));
			colorB.setMessage(colorLabel("color_b", StardustConfig.colorB));
			updateColorButtons();
		}
	}

	private static Component colorLabel(String key, int rgb) {
		return Component.translatable("stardust.config." + key).append(": ")
				.append(Component.literal("\u25A0 ").withColor(rgb))
				.append(ColorCodes.format(rgb));
	}

	private Button colorButton(String key, IntSupplier get, IntConsumer set) {
		String k = "stardust.config." + key;
		Component label = colorLabel(key, get.getAsInt());
		return Button.builder(label, b -> Compat.setScreen(Minecraft.getInstance(),
						new ColorPickerScreen(this, Component.translatable(k), get.getAsInt(), set)))
				.width(150).tooltip(Tooltip.create(Component.translatable(k + ".tooltip"))).build();
	}

	private static OptionInstance<Boolean> toggle(String key, boolean value, Consumer<Boolean> set) {
		String k = "stardust.config." + key;
		return OptionInstance.createBoolean(k, OptionInstance.cachedConstantTooltip(Component.translatable(k + ".tooltip")), value, set::accept);
	}

	/** Вид опыта: кометы или классические шарики. */
	private static OptionInstance<Boolean> style() {
		String k = "stardust.config.style";
		return new OptionInstance<>(k, OptionInstance.cachedConstantTooltip(Component.translatable(k + ".tooltip")),
				// Название настройки кнопка добавляет сама
				(caption, v) -> Component.translatable(v ? k + ".classic" : k + ".comets"),
				OptionInstance.BOOLEAN_VALUES, StardustConfig.classic, v -> StardustConfig.classic = v);
	}

	/** Ползунок в процентах с шагом 5. */
	private static OptionInstance<Integer> percent(String key, int value, int min, int max, IntConsumer set) {
		String k = "stardust.config." + key;
		return new OptionInstance<>(k, OptionInstance.cachedConstantTooltip(Component.translatable(k + ".tooltip")),
				(caption, v) -> Options.genericValueLabel(caption, Component.literal(v * 5 + "%")),
				new OptionInstance.IntRange(min / 5, max / 5, true), Math.round(value / 5f), v -> set.accept(v * 5));
	}
}
