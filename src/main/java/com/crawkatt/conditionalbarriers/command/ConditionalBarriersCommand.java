package com.crawkatt.conditionalbarriers.command;

import com.crawkatt.conditionalbarriers.api.ConditionalBarriersApi;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class ConditionalBarriersCommand {
    private ConditionalBarriersCommand() {
    }

    public static void register(
            CommandDispatcher<ServerCommandSource> dispatcher,
            CommandRegistryAccess registryAccess,
            CommandManager.RegistrationEnvironment environment
    ) {
        dispatcher.register(
                CommandManager.literal("conditionalbarriers")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("on").executes(context -> setEnabled(context.getSource(), true)))
                        .then(CommandManager.literal("off").executes(context -> setEnabled(context.getSource(), false)))
                        .then(CommandManager.literal("status").executes(context -> showStatus(context.getSource())))
                        .then(CommandManager.literal("reload").executes(context -> reloadConfig(context.getSource())))
        );

        dispatcher.register(
                CommandManager.literal("cb")
                        .requires(source -> source.hasPermissionLevel(2))
                        .redirect(dispatcher.getRoot().getChild("conditionalbarriers"))
        );
    }

    private static int setEnabled(ServerCommandSource source, boolean enabled) {
        ConditionalBarriersApi.setEnabled(source.getServer(), enabled);
        source.sendFeedback(
                () -> Text.literal(
                        enabled
                                ? "Conditional Barriers enabled: access rules are active."
                                : "Conditional Barriers disabled: Barriers are solid."
                ),
                true
        );
        return 1;
    }

    private static int showStatus(ServerCommandSource source) {
        boolean enabled = ConditionalBarriersApi.isEnabled();
        source.sendFeedback(
                () -> Text.literal(
                        enabled
                                ? "Status: ENABLED (access rules are active)."
                                : "Status: DISABLED (barriers are solid)."
                ),
                false
        );
        return 1;
    }

    private static int reloadConfig(ServerCommandSource source) {
        ConditionalBarriersApi.reloadConfig();
        source.sendFeedback(() -> Text.literal("Conditional Barriers configuration reloaded."), true);
        return 1;
    }
}
