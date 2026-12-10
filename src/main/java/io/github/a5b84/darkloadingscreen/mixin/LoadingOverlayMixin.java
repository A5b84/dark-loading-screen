package io.github.a5b84.darkloadingscreen.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.a5b84.darkloadingscreen.BlitLambda;
import io.github.a5b84.darkloadingscreen.DarkLoadingScreen;
import io.github.a5b84.darkloadingscreen.config.Config;
import io.github.a5b84.darkloadingscreen.config.PreviewSplashOverlay;
import java.util.function.IntSupplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {

  @Unique private final Config config = DarkLoadingScreen.config;

  @Mutable @Shadow private static @Final IntSupplier BRAND_BACKGROUND;

  @Inject(method = "<clinit>", at = @At("RETURN"))
  private static void modifyBackgroundColor(CallbackInfo ci) {
    BRAND_BACKGROUND = () -> DarkLoadingScreen.config.backgroundColor;
  }

  @Definition(id = "color", method = "Lnet/minecraft/util/ARGB;color(IIII)I")
  @Expression("? = color(?, ?, ?, ?)")
  @ModifyVariable(
      method = "extractProgressBar",
      at = @At(value = "MIXINEXTRAS:EXPRESSION", shift = At.Shift.AFTER),
      name = "white")
  private int modifyBarColorAndFillBackground(
      int white, GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, float fade) {
    int alpha = white & 0xff000000;
    graphics.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, config.barBackgroundColor | alpha);
    return config.barColor | alpha;
  }

  @ModifyVariable(
      method = "extractProgressBar",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V",
              ordinal = 0,
              shift = At.Shift.AFTER),
      name = "white")
  private int modifyBarBorderColor(int white) {
    return config.barBorderColor | white & 0xff000000;
  }

  /** Changes the logo color. */
  @WrapOperation(
      method = "extractRenderState",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V"))
  private void onBlitLogo(
      GuiGraphicsExtractor graphics,
      GuiPipeline guiPipeline,
      Identifier texture,
      int x,
      int y,
      float u,
      float v,
      int width,
      int height,
      int srcWidth,
      int srcHeight,
      int textureWidth,
      int textureHeight,
      int color,
      Operation<Void> original) {
    // `RenderSystem.blendFunc(GL_SRC_ALPHA, Gl_ONE_MINUS_SOURCE_ALPHA)`
    // causes an ugly outline, so we render the logo twice:
    // - once for channels that are brighter than the background
    // - once for those that are darker)

    int alpha = ARGB.alpha(color);

    BlitLambda blit =
        (pipeline, r, g, b) -> {
          if (r > 0 || g > 0 || b > 0) {
            original.call(
                graphics,
                pipeline,
                texture,
                x,
                y,
                u,
                v,
                width,
                height,
                srcWidth,
                srcHeight,
                textureWidth,
                textureHeight,
                ARGB.color(
                    alpha,
                    ARGB.as8BitChannel(Math.max(r, 0)),
                    ARGB.as8BitChannel(Math.max(g, 0)),
                    ARGB.as8BitChannel(Math.max(b, 0))));
          }
        };

    blit.call(
        DarkLoadingScreen.MOJANG_LOGO_SHADOWS,
        config.backgroundRed - config.logoRed,
        config.backgroundGreen - config.logoGreen,
        config.backgroundBlue - config.logoBlue);

    blit.call(
        guiPipeline,
        config.logoRed - config.backgroundRed,
        config.logoGreen - config.backgroundGreen,
        config.logoBlue - config.backgroundBlue);
  }

  @Inject(
      method = "update",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/gui/Gui;setOverlay(Lnet/minecraft/client/gui/screens/Overlay;)V"))
  private void onOverlayRemoved(CallbackInfo info) {
    //noinspection ConstantConditions
    if ((Object) this instanceof PreviewSplashOverlay previewScreen) {
      previewScreen.onRemoved();
    }
  }

  @ModifyVariable(method = "extractRenderState", at = @At(value = "STORE"), name = "fadeInAnim")
  private float modifyFadeInAnim(float fadeInAnim) {
    return modifyFadeAnim(fadeInAnim, LoadingOverlay.FADE_IN_TIME, config.fadeInMillis);
  }

  @ModifyVariable(method = "extractRenderState", at = @At(value = "STORE"), name = "fadeOutAnim")
  private float modifyFadeOutAnim(float fadeOutAnim) {
    return modifyFadeAnim(fadeOutAnim, LoadingOverlay.FADE_OUT_TIME, config.fadeOutMillis);
  }

  @Unique
  private float modifyFadeAnim(float value, float vanillaValue, float newValue) {
    return value >= 0 ? value * vanillaValue / newValue : value;
  }
}
