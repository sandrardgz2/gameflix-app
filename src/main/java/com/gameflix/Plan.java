package com.gameflix;

/**
 * The subscription tiers offered by GameFlix.
 * The label and price are kept here so the pages have something to display
 * without hard-coding tier details in the templates.
 */
public enum Plan {

    BASIC("Basic", 9.99, "access to standard library"),
    PREMIUM("Premium", 14.99, "Standard + new releases"),
    ULTIMATE("Ultimate", 19.99, "everything plus early access");

    private final String label;
    private final double monthlyPrice;
    private final String description;

    Plan(String label, double monthlyPrice, String description) {
        this.label = label;
        this.monthlyPrice = monthlyPrice;
        this.description = description;
    }

    public String getDescription() {return description;}
    public String getLabel() {
        return label;
    }

    public double getMonthlyPrice() {
        return monthlyPrice;
    }
}
