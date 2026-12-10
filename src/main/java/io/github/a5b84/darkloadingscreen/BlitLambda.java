package io.github.a5b84.darkloadingscreen;

import net.minecraft.client.gui.GuiPipeline;

@FunctionalInterface
public interface BlitLambda {
  void call(GuiPipeline pipeline, float x, float y, float z);
}
