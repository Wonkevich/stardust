package dev.wonkevich.stardust.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

/** Где на экране окно контейнера - чтобы знать, где его слоты. */
@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccessor {
	@Accessor("leftPos")
	int stardust$leftPos();

	@Accessor("topPos")
	int stardust$topPos();

	@Accessor("imageWidth")
	int stardust$imageWidth();

	@Accessor("imageHeight")
	int stardust$imageHeight();
}
