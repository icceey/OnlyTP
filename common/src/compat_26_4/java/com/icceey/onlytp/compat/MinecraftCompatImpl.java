package com.icceey.onlytp.compat;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public final class MinecraftCompatImpl implements MinecraftCompat {
    @Override
    public SuggestionProvider<CommandSourceStack> onlinePlayersSuggestionProvider() {
        return SuggestionProviders.serverOnly((server, context, builder) -> {
            Entity executor = context.getSource().entity();
            return SuggestionContext.suggest(
                    server.getPlayerList().getPlayers().stream()
                            .filter(player -> !player.equals(executor))
                            .map(ServerPlayer::getScoreboardName),
                    builder
            );
        });
    }

    @Override
    public boolean hasPermissionLevel(CommandSourceStack source, ServerPlayer player, int level) {
        if (level <= 0) {
            return true;
        }
        return source.permissions().hasPermission(permissionForLevel(level));
    }

    @Override
    public ServerLevel getServerLevel(Entity entity) {
        return (ServerLevel) entity.level();
    }

    @Override
    public boolean teleportEntityTo(Entity entity, ServerLevel targetLevel,
                                    double targetX, double targetY, double targetZ,
                                    float targetYRot, float targetXRot, boolean setCamera) {
        return entity.teleportTo(
                targetLevel,
                targetX,
                targetY,
                targetZ,
                Set.<Relative>of(),
                targetYRot,
                targetXRot,
                setCamera
        );
    }

    @Override
    public Entity teleportAcrossDimensions(LivingEntity entity, ServerLevel targetLevel,
                                           double targetX, double targetY, double targetZ,
                                           float targetYRot, float targetXRot) {
        return entity.teleport(new TeleportTransition(
                targetLevel,
                new Vec3(targetX, targetY, targetZ),
                entity.getDeltaMovement(),
                targetYRot,
                targetXRot,
                TeleportTransition.DO_NOTHING
        ));
    }

    @Override
    public void startRiding(ServerPlayer player, Entity vehicle) {
        player.startRiding(vehicle, true, false);
    }

    @Override
    public Component translatableWithFallback(ServerPlayer recipient, String key, Object... args) {
        String serverText = Component.translatable(key).getString();
        return Component.translatableWithFallback(key, serverText, args);
    }

    @Override
    public void sendSuccess(CommandSourceStack source, Component message, boolean broadcastToAdmins) {
        source.sendSuccess(() -> message, broadcastToAdmins);
    }

    @Override
    public void sendSystemMessage(ServerPlayer player, Component message) {
        player.sendSystemMessage(message);
    }

    private static Permission permissionForLevel(int level) {
        return switch (level) {
            case 1 -> Permissions.COMMANDS_MODERATOR;
            case 2 -> Permissions.COMMANDS_GAMEMASTER;
            case 3 -> Permissions.COMMANDS_ADMIN;
            default -> Permissions.COMMANDS_OWNER;
        };
    }
}
