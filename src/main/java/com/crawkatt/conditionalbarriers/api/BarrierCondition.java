package com.crawkatt.conditionalbarriers.api;

@FunctionalInterface
public interface BarrierCondition {
    BarrierDecision evaluate(BarrierConditionContext context);
}
