package com.loyalty.platform.domain.customer;

public enum CustomerTier {
    BRONZE(1.0),
    SILVER(1.5),
    GOLD(2.0),
    PLATINUM(3.0);

    private final double multiplier;

    CustomerTier(double multiplier) {
        this.multiplier = multiplier;
    }

    public double getMultiplier() {
        return multiplier;
    }
}
