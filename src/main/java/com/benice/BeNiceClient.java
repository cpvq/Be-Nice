package com.benice;

import com.benice.config.BeNiceConfig;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class BeNiceClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BeNiceConfig.load();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                literal("benice")
                        .then(literal("status").executes(ctx -> {
                            feedback(status());
                            return 1;
                        }))
                        .then(literal("outgoing").then(literal("on").executes(ctx -> {
                            BeNiceConfig.get().filterOutgoing = true;
                            BeNiceConfig.save();
                            feedback("Outgoing message filtering: ON");
                            return 1;
                        })).then(literal("off").executes(ctx -> {
                            BeNiceConfig.get().filterOutgoing = false;
                            BeNiceConfig.save();
                            feedback("Outgoing message filtering: OFF");
                            return 1;
                        })))
                        .then(literal("incoming").then(literal("on").executes(ctx -> {
                            BeNiceConfig.get().filterIncoming = true;
                            BeNiceConfig.save();
                            feedback("Incoming message filtering: ON");
                            return 1;
                        })).then(literal("off").executes(ctx -> {
                            BeNiceConfig.get().filterIncoming = false;
                            BeNiceConfig.save();
                            feedback("Incoming message filtering: OFF");
                            return 1;
                        })))
                        .then(literal("mode").then(argument("mode", StringArgumentType.word()).executes(ctx -> {
                            String modeArg = StringArgumentType.getString(ctx, "mode").toUpperCase();
                            try {
                                BeNiceConfig.Mode mode = BeNiceConfig.Mode.valueOf(modeArg);
                                BeNiceConfig.get().outgoingMode = mode;
                                BeNiceConfig.save();
                                feedback("Outgoing mode set to " + mode);
                            } catch (IllegalArgumentException e) {
                                feedback("Unknown mode. Use one of: block, confirm, censor");
                            }
                            return 1;
                        })))
                        .executes(ctx -> {
                            feedback(status());
                            return 1;
                        })
        ));
    }

    private static String status() {
        BeNiceConfig c = BeNiceConfig.get();
        return "Be Nice - outgoing: " + (c.filterOutgoing ? "on" : "off")
                + " (mode: " + c.outgoingMode + "), incoming: " + (c.filterIncoming ? "on" : "off")
                + ". Use /benice outgoing <on|off>, /benice incoming <on|off>, /benice mode <block|confirm|censor>";
    }

    private static void feedback(String message) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal(message), false);
        }
    }
}
