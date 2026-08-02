package com.gameflix;

/**
 * The subscription tiers offered by GameFlix.
 * The label and price are kept here so the pages have something to display
 * without hard-coding tier details in the templates.
 */
public enum Plan {

    BASIC("Basic", 9.99),
    PREMIUM("Premium", 14.99),
    ULTIMATE("Ultimate", 19.99);

    private final String label;
    private final double monthlyPrice;

    Plan(String label, double monthlyPrice) {
        this.label = label;
        this.monthlyPrice = monthlyPrice;
    }

    public String getLabel() {
        return label;
    }

    public double getMonthlyPrice() {
        return monthlyPrice;
    }
}
