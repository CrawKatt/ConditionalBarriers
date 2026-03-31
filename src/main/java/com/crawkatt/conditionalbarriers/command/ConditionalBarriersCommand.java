package com.crawkatt.conditionalbarriers.command;

import com.crawkatt.conditionalbarriers.api.ConditionalBarriersApi;
import com.crawkatt.conditionalbarriers.internal.BarrierAccessService;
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
            CommandRegistryAccess ignored,
            CommandManager.RegistrationEnvironment ignored2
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
        BarrierAccessService.setBarriersEnabled(source.getServer(), enabled);
        source.sendFeedback(
                () -> Text.literal(
                        enabled
                                ? "Conditional Barriers enabled: Barriers enforce access rules."
                                : "Conditional Barriers disabled: Barriers are now solid."
                ),
                true
        );
        return 1;
    }

    private static int showStatus(ServerCommandSource source) {
        boolean enabled = ConditionalBarriersApi.areBarriersEnabled();
        source.sendFeedback(
                () -> Text.literal(
                        enabled
                                ? "Status: ENABLED (Barriers enforce access rules)."
                                : "Status: DISABLED (Barriers are solid)."
                ),
                false
        );
        return 1;
    }

    private static int reloadConfig(ServerCommandSource source) {
        ConditionalBarriersApi.reloadConfig();
        source.sendFeedback(() -> Text.literal("Conditional Barriers settings have been reloaded."), true);
        return 1;
    }
}
