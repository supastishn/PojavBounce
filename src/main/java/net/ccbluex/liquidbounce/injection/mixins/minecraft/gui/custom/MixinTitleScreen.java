/*
 * This file is part of LiquidBounce (https://github.com/CCBlueX/LiquidBounce)
 *
 * Copyright (c) 2015 - 2026 CCBlueX
 *
 * LiquidBounce is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * LiquidBounce is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with LiquidBounce. If not, see <https://www.gnu.org/licenses/>.
 */

package net.ccbluex.liquidbounce.injection.mixins.minecraft.gui.custom;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.ccbluex.liquidbounce.LiquidBounce;
import net.ccbluex.liquidbounce.features.misc.SelfDestruct;
import net.ccbluex.liquidbounce.injection.mixins.minecraft.gui.MixinScreen;
import net.ccbluex.liquidbounce.integration.backend.BrowserBackendManagerKt;
import net.ccbluex.liquidbounce.integration.screen.CustomScreenType;
import net.ccbluex.liquidbounce.integration.screen.ScreenManager;
import net.ccbluex.liquidbounce.integration.screen.ScreenTweak;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class MixinTitleScreen extends MixinScreen {

    @Inject(method = "init()V", at = @At("TAIL"))
    private void addNativeMenuButtons(CallbackInfo ci) {
        if (!BrowserBackendManagerKt.isBrowserSkipped() || SelfDestruct.INSTANCE.isDestructed()) {
            return;
        }

        addRenderableWidget(Button.builder(Component.literal("Alts"), _ -> CustomScreenType.ALT_MANAGER.open())
            .bounds(this.width - 70, 10, 60, 20).build());
        addRenderableWidget(Button.builder(Component.literal("LB"), _ -> CustomScreenType.BASIC_MENU.open())
            .bounds(this.width - 70, 34, 60, 20).build());
    }

    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/LogoRenderer;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IF)V"))
    private boolean hookLogo(LogoRenderer logoRenderer, GuiGraphicsExtractor graphics, int width, float alpha) {
        return !LiquidBounce.INSTANCE.isInitialized() || !ScreenManager.isTweakEnabled(ScreenTweak.DISABLE_LOGO);
    }

    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/SplashRenderer;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;ILnet/minecraft/client/gui/Font;F)V"))
    private boolean hookSplash(SplashRenderer splashRenderer, GuiGraphicsExtractor graphics, int width, Font font, float alpha) {
        return !LiquidBounce.INSTANCE.isInitialized() || !ScreenManager.isTweakEnabled(ScreenTweak.DISABLE_SPLASH);
    }

}
