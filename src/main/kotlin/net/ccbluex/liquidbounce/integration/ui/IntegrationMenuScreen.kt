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
package net.ccbluex.liquidbounce.integration.ui

import net.ccbluex.liquidbounce.integration.screen.CustomScreenType
import net.ccbluex.liquidbounce.integration.ui.customize.NativeCustomizeScreen
import net.ccbluex.liquidbounce.integration.ui.thememanager.NativeThemeManagerScreen
import net.ccbluex.liquidbounce.utils.client.mc
import net.ccbluex.liquidbounce.utils.text.asText
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen

class IntegrationMenuScreen(private val parent: Screen?) : Screen("PojavBounce".asText()) {

    override fun init() {
        var y = height / 2 - 70
        fun button(label: String, action: () -> Unit) {
            addRenderableWidget(Button.builder(label.asText()) { action() }.bounds(width / 2 - 100, y, 200, 20).build())
            y += 24
        }

        button("ClickGUI", CustomScreenType.CLICK_GUI::open)
        button("Accounts", CustomScreenType.ALT_MANAGER::open)
        button("Proxies", CustomScreenType.PROXY_MANAGER::open)
        button("Customize HUD") { mc.gui.setScreen(NativeCustomizeScreen(this)) }
        button("Themes") { mc.gui.setScreen(NativeThemeManagerScreen(this)) }
        button("Back", ::onClose)
    }

    override fun onClose() {
        mc.gui.setScreen(parent)
    }
}
