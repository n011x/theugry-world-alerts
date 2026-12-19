package com.theugry.worldalerts.server;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.theugry.worldalerts.api.WorldAlertPublishResult;
import com.theugry.worldalerts.api.WorldAlertsApi;
import com.theugry.worldalerts.registry.WorldAlertProfile;
import com.theugry.worldalerts.registry.WorldAlertRegistry;
import java.util.Collection;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * Operator-only {@code /worldalerts} command for safe previewing and diagnostics.
 * Never spawns boss entities; defaults to sending preview only to the invoking operator.
 */
public final class WorldAlertsCommands {
    private static final SuggestionProvider<CommandSourceStack> PROFILE_SUGGESTIONS =
            (ctx, builder) -> SharedSuggestionProvider.suggestResource(
                    WorldAlertRegistry.all().stream().map(WorldAlertProfile::id),
                    builder
            );

    private WorldAlertsCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("worldalerts")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("status")
                        .executes(ctx -> {
                            CommandSourceStack src = ctx.getSource();
                            String metrics = WorldAlertService.formatMetrics(src.getServer());
                            src.sendSuccess(() -> Component.literal("[WorldAlerts] " + metrics)
                                    .withStyle(ChatFormatting.LIGHT_PURPLE), false);
                            return 1;
                        }))
                .then(Commands.literal("preview")
                        .executes(ctx -> runPreview(
                                ctx.getSource(),
                                WorldAlertRegistry.MALEFICENT_SPAWN_ID,
                                List.of(ctx.getSource().getPlayerOrException()),
                                true))
                        .then(Commands.argument("profile", ResourceLocationArgument.id())
                                .suggests(PROFILE_SUGGESTIONS)
                                .executes(ctx -> runPreview(
                                        ctx.getSource(),
                                        ResourceLocationArgument.getId(ctx, "profile"),
                                        List.of(ctx.getSource().getPlayerOrException()),
                                        true))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> runPreview(
                                                ctx.getSource(),
                                                ResourceLocationArgument.getId(ctx, "profile"),
                                                EntityArgument.getPlayers(ctx, "targets"),
                                                true))
                                        .then(Commands.argument("withChat", BoolArgumentType.bool())
                                                .executes(ctx -> runPreview(
                                                        ctx.getSource(),
                                                        ResourceLocationArgument.getId(ctx, "profile"),
                                                        EntityArgument.getPlayers(ctx, "targets"),
                                                        BoolArgumentType.getBool(ctx, "withChat")))))))
        );
    }

    private static int runPreview(
            CommandSourceStack source,
            ResourceLocation profileId,
            Collection<ServerPlayer> targets,
            boolean withChat
    ) {
        WorldAlertPublishResult result = WorldAlertsApi.previewToPlayers(
                source.getServer(), profileId, targets, withChat);
        if (result.isPublished()) {
            source.sendSuccess(() -> Component.literal(
                    "[WorldAlerts] Preview " + profileId + " sent (hud=" + result.hudRecipients()
                            + ", chat=" + result.chatRecipients() + ")")
                    .withStyle(ChatFormatting.GREEN), false);
            return 1;
        }
        source.sendFailure(Component.literal(
                "[WorldAlerts] Preview rejected: " + result.status() + " (" + result.detail() + ")"));
        return 0;
    }
}
