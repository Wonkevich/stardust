package dev.wonkevich.stardust;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import dev.wonkevich.stardust.compat.Compat;

/** Настройки. Открываются из списка модов или командой /stardust. Сохраняются при закрытии. */
public class StardustConfigScreen extends Screen {
	private static final int COLUMN = 150;
	private static final int GAP = 8;
	private static final int ROW = 24;
	private static final int TOP = 32;

	private record Placed(AbstractWidget widget, int y) {
	}

	private record Header(Component text, int y) {
	}

	private final Screen parent;
	private final List<Placed> placed = new ArrayList<>();
	private final List<Header> headers = new ArrayList<>();
	private int contentHeight;
	private double scroll;
	private Button colorA;
	private Button colorB;

	public StardustConfigScreen(Screen parent) {
		super(Component.translatable("stardust.config.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		placed.clear();
		headers.clear();
		int y = 0;

		y = header("general", y);
		y = wide(y, CycleButton.<Boolean>builder(v -> Component.translatable(v ? "stardust.config.style.classic" : "stardust.config.style.comets"))
				.withValues(true, false)
				.withInitialValue(StardustConfig.classic)
				.create(0, 0, COLUMN * 2 + GAP, 20, Component.translatable("stardust.config.style"), (b, v) -> StardustConfig.classic = v),
				"stardust.config.style");
		y = row(y, toggle("enabled", StardustConfig.enabled, v -> StardustConfig.enabled = v),
				toggle("hud_comets", StardustConfig.hudComets, v -> StardustConfig.hudComets = v));
		y = row(y, toggle("screen_effects", StardustConfig.screens, v -> StardustConfig.screens = v),
				toggle("smooth_bar", StardustConfig.smoothBar, v -> StardustConfig.smoothBar = v));

		y = header("colors", y);
		colorA = colorButton("color_a", () -> StardustConfig.colorA, c -> StardustConfig.colorA = c);
		colorB = colorButton("color_b", () -> StardustConfig.colorB, c -> StardustConfig.colorB = c);
		Button mode = Button.builder(modeLabel(), b -> {
			StardustConfig.colorMode = StardustConfig.colorMode.next();
			b.setMessage(modeLabel());
			b.setTooltip(modeTooltip());
			updateColorButtons();
		}).width(COLUMN).tooltip(modeTooltip()).build();
		y = row(y, mode, percent("color_speed", StardustConfig.colorSpeed, 25, 300, v -> StardustConfig.colorSpeed = v));
		y = row(y, colorA, colorB);
		y = row(y, toggle("tint_bar", StardustConfig.tintBar, v -> StardustConfig.tintBar = v),
				toggle("tint_level", StardustConfig.tintLevel, v -> StardustConfig.tintLevel = v));
		updateColorButtons();

		y = header("look", y);
		y = row(y, percent("trail_length", StardustConfig.trailLength, 25, 200, v -> StardustConfig.trailLength = v),
				percent("brightness", StardustConfig.brightness, 25, 200, v -> StardustConfig.brightness = v));
		y = row(y, percent("size", StardustConfig.size, 50, 200, v -> StardustConfig.size = v), null);

		y = header("sound", y);
		y = row(y, toggle("melody", StardustConfig.melody, v -> StardustConfig.melody = v),
				percent("volume", StardustConfig.volume, 0, 100, v -> StardustConfig.volume = v));
		contentHeight = y;

		for (Placed p : placed) {
			addRenderableWidget(p.widget());
		}

		addRenderableWidget(Button.builder(Component.translatable("stardust.config.reset"), b -> {
			StardustConfig.reset();
			StardustConfig.save();
			Compat.setScreen(Minecraft.getInstance(), new StardustConfigScreen(parent));
		}).bounds(width / 2 - COLUMN - GAP / 2, height - 28, COLUMN, 20).build());
		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
				.bounds(width / 2 + GAP / 2, height - 28, COLUMN, 20).build());
		scroll = Math.min(scroll, maxScroll());
		layoutRows();
	}

	private int header(String key, int y) {
		headers.add(new Header(Component.translatable("stardust.config.section." + key), y + 6));
		return y + 20;
	}

	private int row(int y, AbstractWidget left, AbstractWidget right) {
		int x = width / 2 - COLUMN - GAP / 2;

		if (left != null) {
			left.setX(x);
			placed.add(new Placed(left, y));
		}

		if (right != null) {
			right.setX(x + COLUMN + GAP);
			placed.add(new Placed(right, y));
		}

		return y + ROW;
	}

	/** Строка с одной кнопкой во всю ширину. */
	private int wide(int y, AbstractWidget widget, String key) {
		widget.setX(width / 2 - COLUMN - GAP / 2);
		widget.setTooltip(Tooltip.create(Component.translatable(key + ".tooltip")));
		placed.add(new Placed(widget, y));
		return y + ROW;
	}

	private int viewBottom() {
		return height - 36;
	}

	private double maxScroll() {
		return Math.max(0, contentHeight - (viewBottom() - TOP));
	}

	/** Сдвинуть строки на прокрутку и спрятать те, что вне окна. */
	private void layoutRows() {
		for (Placed p : placed) {
			int y = TOP + p.y() - (int) scroll;
			p.widget().setY(y);
			p.widget().visible = y >= TOP && y + 20 <= viewBottom();
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
		scroll = Math.max(0, Math.min(maxScroll(), scroll - scrollY * 20));
		layoutRows();
		return true;
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
		this.renderBackground(g);
		super.render(g, mouseX, mouseY, partial);
		g.drawCenteredString(this.font, this.title, width / 2, 12, 0xFFFFFF);

		for (Header h : headers) {
			int y = TOP + h.y() - (int) scroll;

			if (y >= TOP && y + 9 <= viewBottom()) {
				g.drawCenteredString(this.font, h.text(), width / 2, y, 0xFFE0A0);
			}
		}
	}

	@Override
	public void onClose() {
		Compat.setScreen(Minecraft.getInstance(), parent);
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

	private Button colorButton(String key, IntSupplier get, IntConsumer set) {
		String k = "stardust.config." + key;
		Component label = Component.translatable(k).append(": ").append(Compat.colored("■ ", get.getAsInt()))
				.append(ColorCodes.format(get.getAsInt()));
		return Button.builder(label, b -> Compat.setScreen(Minecraft.getInstance(),
						new ColorPickerScreen(this, Component.translatable(k), get.getAsInt(), set)))
				.width(COLUMN).tooltip(Tooltip.create(Component.translatable(k + ".tooltip"))).build();
	}

	private static CycleButton<Boolean> toggle(String key, boolean value, Consumer<Boolean> set) {
		String k = "stardust.config." + key;
		CycleButton<Boolean> b = CycleButton.onOffBuilder(value).create(0, 0, COLUMN, 20, Component.translatable(k), (btn, v) -> set.accept(v));
		b.setTooltip(Tooltip.create(Component.translatable(k + ".tooltip")));
		return b;
	}

	private static Percent percent(String key, int value, int min, int max, IntConsumer set) {
		String k = "stardust.config." + key;
		Percent p = new Percent(Component.translatable(k), value, min, max, set);
		p.setTooltip(Tooltip.create(Component.translatable(k + ".tooltip")));
		return p;
	}

	/** Ползунок в процентах с шагом 5. */
	private static final class Percent extends AbstractSliderButton {
		private final Component caption;
		private final int min;
		private final int max;
		private final IntConsumer set;

		Percent(Component caption, int value, int min, int max, IntConsumer set) {
			super(0, 0, COLUMN, 20, Component.empty(), (value - min) / (double) (max - min));
			this.caption = caption;
			this.min = min;
			this.max = max;
			this.set = set;
			updateMessage();
		}

		private int current() {
			return min + (int) Math.round(this.value * (max - min) / 5.0) * 5;
		}

		@Override
		protected void updateMessage() {
			if (caption != null) {
				setMessage(Component.translatable("options.generic_value", caption, current() + "%"));
			}
		}

		@Override
		protected void applyValue() {
			set.accept(current());
		}
	}
}
