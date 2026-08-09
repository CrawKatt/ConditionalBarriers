package com.crawkatt.conditionalbarriers.config;

import com.crawkatt.conditionalbarriers.access.PlayerBarrierAccess;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class BarrierConfig {
    public boolean defaultPassable = false;
    public List<Rule> rules = new ArrayList<>();

    public static BarrierConfig defaults() {
        BarrierConfig config = new BarrierConfig();
        config.rules.add(Rule.allow(RuleType.SPECTATOR));
        config.rules.add(Rule.allow(RuleType.CREATIVE));
        return config;
    }

    public void normalize() {
        if (rules == null) {
            rules = new ArrayList<>();
            return;
        }

        rules.removeIf(rule -> rule == null);
        rules.forEach(Rule::normalize);
    }

    public boolean isPassableFor(PlayerEntity player) {
        for (Rule rule : rules) {
            if (rule.matches(player)) {
                return rule.action == RuleAction.ALLOW;
            }
        }

        return defaultPassable;
    }

    public enum RuleType {
        CREATIVE,
        SPECTATOR,
        OPERATOR_LEVEL,
        PLAYER_NAME,
        PLAYER_UUID,
        SCOREBOARD_TAG
    }

    public enum RuleAction {
        ALLOW,
        DENY
    }

    public static final class Rule {
        public RuleType type = RuleType.CREATIVE;
        public RuleAction action = RuleAction.ALLOW;
        public String value = "";
        public int operatorLevel = 2;
        public boolean caseSensitive = false;

        public static Rule allow(RuleType type) {
            Rule rule = new Rule();
            rule.type = type;
            return rule;
        }

        public void normalize() {
            if (type == null) {
                type = RuleType.CREATIVE;
            }
            if (action == null) {
                action = RuleAction.ALLOW;
            }
            if (value == null) {
                value = "";
            }
            operatorLevel = Math.max(0, operatorLevel);
        }

        public boolean matches(PlayerEntity player) {
            return switch (type) {
                case CREATIVE -> player.isCreative();
                case SPECTATOR -> player.isSpectator();
                case OPERATOR_LEVEL -> hasOperatorLevel(player);
                case PLAYER_NAME -> matchesText(player.getGameProfile().getName(), value, caseSensitive);
                case PLAYER_UUID -> matchesUuid(player.getUuid(), value);
                case SCOREBOARD_TAG -> !value.isBlank() && player.getCommandTags().contains(value);
            };
        }

        private boolean hasOperatorLevel(PlayerEntity player) {
            if (player instanceof ServerPlayerEntity serverPlayer) {
                return serverPlayer.hasPermissionLevel(operatorLevel);
            }

            return player instanceof PlayerBarrierAccess state
                    && state.conditionalbarriers$getPermissionLevel() >= operatorLevel;
        }

        private static boolean matchesText(String actual, String expected, boolean caseSensitive) {
            if (actual == null || expected == null || expected.isBlank()) {
                return false;
            }

            return caseSensitive ? actual.equals(expected) : actual.equalsIgnoreCase(expected);
        }

        private static boolean matchesUuid(UUID actualUuid, String expectedUuid) {
            if (actualUuid == null || expectedUuid == null || expectedUuid.isBlank()) {
                return false;
            }

            try {
                return actualUuid.equals(UUID.fromString(expectedUuid));
            } catch (IllegalArgumentException ignored) {
                return false;
            }
        }
    }
}
