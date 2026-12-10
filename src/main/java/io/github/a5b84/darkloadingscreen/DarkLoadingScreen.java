package io.github.a5b84.darkloadingscreen;

import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.BlendOp;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import io.github.a5b84.darkloadingscreen.config.Config;
import io.github.a5b84.darkloadingscreen.config.ConfigSerialization;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.pipeline.variant.GuiRenderPipelineVariant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DarkLoadingScreen {

  public static final String MOD_ID = "dark-loading-screen";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  /**
   * Render pipeline for the part of the Mojang logo that are darker than the background.
   *
   * @see GuiPipeline#MOJANG_LOGO
   */
  public static final GuiPipeline MOJANG_LOGO_SHADOWS =
      GuiPipeline.of(
          new GuiRenderPipelineVariant(
              "mojang_logo_shadows",
              true,
              new ColorTargetState(
                  new BlendFunction(
                      BlendFactor.SRC_ALPHA, BlendFactor.ONE, BlendOp.REVERSE_SUBTRACT))));

  public static Config config = ConfigSerialization.read();
}
