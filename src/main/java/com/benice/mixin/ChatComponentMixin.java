package com.benice.mixin;

import com.benice.config.BeNiceConfig;
import com.benice.filter.MessageFilter;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Rewrites hurtful text so it never actually renders in your chat window, even if
 * someone else sent it. This only changes what YOU see locally - it doesn't affect
 * what's sent to the server or shown to anyone else.
 *
 * Targets the confirmed real ChatComponent#addMessage overload for 1.21.11:
 *   addMessage(Component, MessageSignature, GuiMessageTag)
 */
@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {

    @ModifyVariable(
            method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
            at = @At("HEAD"),
            argsOnly = true
    )
    private Component benice$filter(Component message) {
        BeNiceConfig config = BeNiceConfig.get();
        if (!config.filterIncoming || message == null) {
            return message;
        }
        String plain = message.getString();
        if (!MessageFilter.isHurtful(plain)) {
            return message;
        }
        MutableComponent replacement = Component.literal(MessageFilter.censor(plain));
        replacement.setStyle(message.getStyle());
        return replacement;
    }
}
