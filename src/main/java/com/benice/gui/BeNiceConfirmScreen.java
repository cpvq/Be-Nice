package com.benice.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Thin wrapper around vanilla's ConfirmScreen asking "are you sure you want to send this?"
 * for a message that was flagged as potentially hurtful.
 */
public class BeNiceConfirmScreen extends ConfirmScreen {

    public BeNiceConfirmScreen(String originalMessage, Screen parent) {
        super(
                confirmed -> {
                    Minecraft client = Minecraft.getInstance();
                    if (confirmed && client.player != null) {
                        client.player.connection.sendChat(originalMessage);
                    }
                    client.setScreen(parent);
                },
                Component.literal("Send this message anyway?"),
                Component.literal("Be Nice thinks this message might hurt someone. You can still send it if you want."),
                Component.literal("Send anyway"),
                Component.literal("Cancel")
        );
    }
}
