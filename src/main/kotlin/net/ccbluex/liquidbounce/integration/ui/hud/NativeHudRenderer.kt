/*
 * This file is part of LiquidBounce (https://github.com/CCBlueX/LiquidBounce)
 *
 * Copyright (c) 2015 - 2027 CCBlueX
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
package net.ccbluex.liquidbounce.integration.ui.hud

import net.ccbluex.liquidbounce.LiquidBounce
import net.ccbluex.liquidbounce.event.EventListener
import net.ccbluex.liquidbounce.event.events.OverlayRenderEvent
import net.ccbluex.liquidbounce.event.handler
import net.ccbluex.liquidbounce.features.module.ModuleManager
import net.ccbluex.liquidbounce.features.module.modules.render.ModuleHud
import net.ccbluex.liquidbounce.integration.theme.component.HudComponentManager
import net.ccbluex.liquidbounce.integration.theme.component.components.NativeHudComponent
import net.ccbluex.liquidbounce.utils.client.inGame
import net.ccbluex.liquidbounce.utils.client.mc
import net.ccbluex.liquidbounce.utils.render.Alignment
import net.minecraft.client.gui.GuiGraphicsExtractor
import java.awt.Color

internal object NativeHudRenderer : EventListener {

    private val watermark = TextComponent("Watermark", Alignment.ScreenAxisX.LEFT)
    private val moduleList = TextComponent("ArrayList", Alignment.ScreenAxisX.RIGHT)

    fun init() {
        for (component in listOf(watermark, moduleList)) {
            ModuleHud.components.tree(component)
            HudComponentManager.register(component)
        }
    }

    @Suppress("unused")
    private val renderHandler = handler<OverlayRenderEvent> { event ->
        if (!inGame || !ModuleHud.running || mc.gui.hud.isHidden) {
            return@handler
        }

        if (watermark.enabled) {
            watermark.draw(event.context, listOf("LiquidBounce ${LiquidBounce.clientVersion}"))
        }
        if (moduleList.enabled) {
            val lines = ModuleManager.filter { it.enabled && !it.hidden }.map { module ->
                val tag = module.tag
                if (tag.isNullOrBlank()) module.name else "${module.name} §7$tag"
            }.sortedByDescending { mc.font.width(it) }
            moduleList.draw(event.context, lines)
        }
    }

    private class TextComponent(name: String, side: Alignment.ScreenAxisX) : NativeHudComponent(
        name, true, Alignment(side, 8, Alignment.ScreenAxisY.TOP, 8)
    ) {
        override var guiScaledWidth = 0f
            private set
        override var guiScaledHeight = 0f
            private set

        fun draw(context: GuiGraphicsExtractor, lines: List<String>) {
            val rowHeight = mc.font.lineHeight + 3
            guiScaledWidth = (lines.firstOrNull()?.let { mc.font.width(it) + 6 } ?: 0).toFloat()
            guiScaledHeight = (lines.size * rowHeight).toFloat()
            val bounds = getGuiScaledBounds()
            val rightAligned = alignment.horizontalAlignment == Alignment.ScreenAxisX.RIGHT
            val hue = System.currentTimeMillis() % 3600L / 3600f
            lines.forEachIndexed { index, text ->
                val width = mc.font.width(text) + 6
                val x = if (rightAligned) bounds.xMax.toInt() - width else bounds.xMin.toInt()
                val y = bounds.yMin.toInt() + index * rowHeight
                val color = Color.HSBtoRGB(hue + index * 0.025f, 0.8f, 1f)
                context.fill(x, y, x + width, y + rowHeight, 0x78000000)
                context.text(mc.font, text, x + 3, y + 2, color)
            }
        }
    }
}
