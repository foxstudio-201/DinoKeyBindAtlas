/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.components.AbstractWidget
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.gui.screens.controls.ControlsScreen
 *  net.minecraft.network.chat.Component
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.client.event.InputEvent$Key
 *  net.minecraftforge.client.event.RenderGuiOverlayEvent$Pre
 *  net.minecraftforge.client.event.ScreenEvent$Init$Post
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.foxstudio.dinokeybind;

import com.foxstudio.dinokeybind.KeyBindings;
import com.foxstudio.dinokeybind.render.KeyboardScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.controls.ControlsScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="dinokeybind", bus=Mod.EventBusSubscriber.Bus.FORGE, value={Dist.CLIENT})
@OnlyIn(value=Dist.CLIENT)
public class ClientEvents {
    private static final int CONTROLS_ROW_SPACING = 24;

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen == null && KeyBindings.OPEN_KEYBOARD.consumeClick()) {
            minecraft.setScreen((Screen)new KeyboardScreen());
        }
    }

    @SubscribeEvent
    public static void onRenderGuiOverlay(RenderGuiOverlayEvent.Pre event) {
        if (Minecraft.getInstance().screen instanceof KeyboardScreen) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        if (!(screen instanceof ControlsScreen)) {
            return;
        }
        ControlsScreen controlsScreen = (ControlsScreen)screen;
        int buttonX = controlsScreen.width / 2 - 155;
        int buttonY = controlsScreen.height / 6 - 12;
        for (GuiEventListener listener : event.getListenersList()) {
            if (!(listener instanceof AbstractWidget)) continue;
            AbstractWidget widget = (AbstractWidget)listener;
            widget.setY(widget.getY() + 24);
        }
        Button atlasButton = Button.builder((Component)Component.translatable((String)"key.dinokeybind.open_keyboard"), button -> Minecraft.getInstance().setScreen((Screen)new KeyboardScreen((Screen)controlsScreen))).bounds(buttonX, buttonY, 310, 20).build();
        event.addListener((GuiEventListener)atlasButton);
    }
}

