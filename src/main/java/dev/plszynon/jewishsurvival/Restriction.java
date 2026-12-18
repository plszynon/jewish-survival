package dev.plszynon.jewishsurvival;

public enum Restriction {
    CRAFTING("Crafting"), SMELTING("Smelting and cooking"), MINING("Mining"), BUILDING("Building"),
    FIRE("Kindling fire"), FARMING("Farming"), REDSTONE("Redstone"), HUNTING("Hunting animals"),
    FISHING("Fishing"), TRADING("Trading");
    public final String title;
    Restriction(String title) { this.title = title; }
}
