package dev.wonkevich.stardust.compat;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.renderer.RenderType;

/** Наследник только ради доступа к защищённым частям ванильных типов отрисовки. */
final class CometTypes extends RenderType {
	private CometTypes() {
		super("stardust", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 256, false, false, () -> {
		}, () -> {
		});
	}

	static RenderType comet() {
		return create("stardust_comet", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536, false, false,
				CompositeState.builder()
						.setShaderState(RENDERTYPE_LIGHTNING_SHADER)
						.setWriteMaskState(COLOR_WRITE)
						.setTransparencyState(LIGHTNING_TRANSPARENCY)
						.setCullState(NO_CULL)
						.setOutputState(WEATHER_TARGET)
						.createCompositeState(false));
	}
}
