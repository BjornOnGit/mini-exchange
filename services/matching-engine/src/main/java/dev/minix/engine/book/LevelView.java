package dev.minix.engine.book;

/** A read-only snapshot of one price level: its price and total resting quantity. */
public record LevelView(long priceTicks, long totalLots) {}
