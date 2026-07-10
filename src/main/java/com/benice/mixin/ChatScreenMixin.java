package com.benice.mixin;

import com.benice.config.BeNiceConfig;
import com.benice.filter.MessageFilter;
import com.benice.gui.BeNiceConfirmScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Intercepts chat messages typed by the local player before they leave the client.
 * Slash commands (starting with "/") are left untouched.
 *
 * NOTE: as of Minecraft 1.20.5, ChatScreen's send method is named
 * handleChatInput(String, boolean) and returns void (it used to be
 * sendMessage(String, boolean) -> boolean in older versions).
 */
@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {

    @Inject(method = "handleChatInput", at = @At("HEAD"), cancellable = true)
    private void benice$onHandleChatInput(String chatText, boolean addToHistory, CallbackInfo ci) {
        BeNiceConfig config = BeNiceConfig.get();
        if (!config.filterOutgoing) {
            return;
        }
        if (chatText == null || chatText.startsWith("/")) {
            return; // don't touch commands
        }
        if (!MessageFilter.isHurtful(chatText)) {
            return;
        }

        Minecraft client = Minecraft.getInstance();

        switch (config.outgoingMode) {
            case BLOCK -> {
                if (client.player != null) {
                    client.player.displayClientMessage(
                            Component.literal("Be Nice: that message wasn't sent - it looked hurtful. Consider rephrasing.")
                                    .withStyle(style -> style.withColor(0xFF5555)),
                            false
                    );
                }
                ci.cancel();
            }
            case CENSOR -> {
                String censored = MessageFilter.censor(chatText);
                LocalPlayer player = client.player;
                if (player != null) {
                    player.connection.sendChat(censored);
                }
                ci.cancel();
            }
            case CONFIRM -> {
                if (client.player != null) {
                    client.player.displayClientMessage(
                            Component.literal("Be Nice: hold on - that message looked hurtful.")
                                    .withStyle(style -> style.withColor(0xFFAA00)),
                            false
                    );
                }
                client.setScreen(new BeNiceConfirmScreen(chatText, null));
                ci.cancel();
            }
        }
    }
}
