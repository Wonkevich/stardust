package dev.wonkevich.stardust;

import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import dev.wonkevich.stardust.compat.Compat;
import dev.wonkevich.stardust.world.Comets;

/**
 * Команда /stardust (только у игрока, серверу не нужна):
 * <ul>
 * <li>/stardust - настройки;</li>
 * <li>/stardust style comets|classic;</li>
 * <li>/stardust color, color mode vanilla|value|solid|gradient|rainbow, color a|b [код], color speed 25..300;</li>
 * <li>/stardust test [n] - шарики опыта вокруг себя (видны только тебе).</li>
 * </ul>
 * Одна на все загрузчики: им остаётся передать, как писать ответ в чат.
 */
public final class StardustCommands<S> {
	private final BiConsumer<S, Component> ok;
	private final BiConsumer<S, Component> error;

	private StardustCommands(BiConsumer<S, Component> ok, BiConsumer<S, Component> error) {
		this.ok = ok;
		this.error = error;
	}

	public static <S> LiteralArgumentBuilder<S> root(BiConsumer<S, Component> ok, BiConsumer<S, Component> error) {
		return new StardustCommands<>(ok, error).build();
	}

	private static <S> LiteralArgumentBuilder<S> literal(String name) {
		return LiteralArgumentBuilder.literal(name);
	}

	private LiteralArgumentBuilder<S> build() {
		LiteralArgumentBuilder<S> mode = literal("mode");

		for (ColorMode m : ColorMode.values()) {
			mode.then(StardustCommands.<S>literal(m.key()).executes(ctx -> {
				StardustConfig.colorMode = m;
				StardustConfig.save();
				ok.accept(ctx.getSource(), Component.translatable("stardust.command.color.mode", modeName()));
				return 1;
			}));
		}

		return StardustCommands.<S>literal("stardust")
				.executes(ctx -> {
					Stardust.requestSettings();
					return 1;
				})
				.then(StardustCommands.<S>literal("style")
						.executes(ctx -> {
							ok.accept(ctx.getSource(), Component.translatable("stardust.command.style.current", styleName()));
							return 1;
						})
						.then(StardustCommands.<S>literal("comets").executes(ctx -> style(false, ctx.getSource())))
						.then(StardustCommands.<S>literal("classic").executes(ctx -> style(true, ctx.getSource()))))
				.then(StardustCommands.<S>literal("color")
						.executes(ctx -> {
							ok.accept(ctx.getSource(), Component.translatable("stardust.command.color.current", modeName(),
									swatch(StardustConfig.colorA), swatch(StardustConfig.colorB), StardustConfig.colorSpeed + "%"));
							return 1;
						})
						.then(mode)
						.then(slot("a", () -> StardustConfig.colorA, c -> StardustConfig.colorA = c))
						.then(slot("b", () -> StardustConfig.colorB, c -> StardustConfig.colorB = c))
						.then(StardustCommands.<S>literal("speed")
								.then(RequiredArgumentBuilder.<S, Integer>argument("percent", IntegerArgumentType.integer(25, 300)).executes(ctx -> {
									StardustConfig.colorSpeed = IntegerArgumentType.getInteger(ctx, "percent");
									StardustConfig.save();
									ok.accept(ctx.getSource(), Component.translatable("stardust.command.color.speed", StardustConfig.colorSpeed + "%"));
									return 1;
								}))))
				.then(StardustCommands.<S>literal("test")
						.executes(ctx -> test(12, ctx.getSource()))
						.then(RequiredArgumentBuilder.<S, Integer>argument("count", IntegerArgumentType.integer(1, 64))
								.executes(ctx -> test(IntegerArgumentType.getInteger(ctx, "count"), ctx.getSource()))));
	}

	private int style(boolean classic, S source) {
		StardustConfig.classic = classic;
		StardustConfig.save();
		ok.accept(source, Component.translatable("stardust.command.style.set", styleName()));
		return 1;
	}

	private int test(int count, S source) {
		Minecraft mc = Minecraft.getInstance();
		mc.execute(() -> Comets.spawnTest(mc, count));
		ok.accept(source, Component.translatable("stardust.command.test", count));
		return 1;
	}

	private LiteralArgumentBuilder<S> slot(String name, IntSupplier get, IntConsumer set) {
		Component title = Component.translatable("stardust.config.color_" + name);
		return StardustCommands.<S>literal(name)
				// Без кода - открыть палитру
				.executes(ctx -> {
					Stardust.requestScreen(() -> new ColorPickerScreen(null, title, get.getAsInt(), c -> {
						set.accept(c);
						StardustConfig.save();
					}));
					return 1;
				})
				.then(RequiredArgumentBuilder.<S, String>argument("code", StringArgumentType.greedyString()).executes(ctx -> {
					String code = StringArgumentType.getString(ctx, "code");
					Integer c = ColorCodes.parse(code);

					if (c == null) {
						error.accept(ctx.getSource(), Component.translatable("stardust.command.color.bad", code));
						return 0;
					}

					set.accept(c);
					StardustConfig.save();
					ok.accept(ctx.getSource(), Component.translatable("stardust.command.color.set", title, swatch(c)));
					return 1;
				}));
	}

	private static Component styleName() {
		return Component.translatable(StardustConfig.classic ? "stardust.config.style.classic" : "stardust.config.style.comets");
	}

	private static Component modeName() {
		return Component.translatable("stardust.color_mode." + StardustConfig.colorMode.key());
	}

	private static Component swatch(int rgb) {
		return Compat.colored("■ " + ColorCodes.format(rgb), rgb);
	}
}
