package com.legacyoftheforce.core.api;
/** Observation of a single native-file click, not a second ownership journal. */
public final class RareEnderCheckpoint extends net.neoforged.bus.api.Event {
    public enum Stage { BEFORE_DURABLE, CLICK_APPLIED, AFTER_DURABLE }
    public final Stage stage;
    public final java.util.UUID actor,operation;
    public RareEnderCheckpoint(Stage stage,java.util.UUID actor,java.util.UUID operation){this.stage=stage;this.actor=actor;this.operation=operation;}
}
