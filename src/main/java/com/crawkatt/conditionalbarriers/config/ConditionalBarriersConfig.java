package com.crawkatt.conditionalbarriers.config;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class ConditionalBarriersConfig {
    public boolean defaultPassable = false;
    public List<Rule> rules = new ArrayList<>();

    public static ConditionalBarriersConfig createDefault() {
        ConditionalBarriersConfig config = new ConditionalBarriersConfig();
        config.rules.add(Rule.allow(RuleType.SPECTATOR));
        config.rules.add(Rule.allow(RuleType.CREATIVE));
        return config;
    }

    public void normalize() {
        if (rules == null) {
            rules = new ArrayList<>();
            return;
        }

        rules.removeIf(Objects::isNull);
        for (Rule rule : rules) {
            rule.normalize();
        }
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
            rule.action = RuleAction.ALLOW;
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

            if (operatorLevel < 0) {
                operatorLevel = 0;
            }
        }

        public boolean matches(PlayerEntity player) {
            return switch (type) {
                case CREATIVE -> player.isCreative();
                case SPECTATOR -> player.isSpectator();
                case OPERATOR_LEVEL -> player instanceof ServerPlayerEntity serverPlayer && serverPlayer.hasPermissionLevel(operatorLevel);
                case PLAYER_NAME -> matchesText(player.getGameProfile().getName(), value, caseSensitive);
                case PLAYER_UUID -> matchesUuid(player.getUuid(), value);
                case SCOREBOARD_TAG -> !value.isBlank() && player.getCommandTags().contains(value);
            };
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
