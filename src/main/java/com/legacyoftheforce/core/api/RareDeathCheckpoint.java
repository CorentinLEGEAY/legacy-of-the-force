package com.legacyoftheforce.core.api;
/** Server-only observation point. Does not authorize inventory or world mutations. */
public final class RareDeathCheckpoint extends net.neoforged.bus.api.Event {
    public enum Stage{PREPARED,DROPS_SEALED,PLAYER_DURABLE,ENTITY_DURABLE,COMMITTED,CLOSED,MENU_RELEASED}
    public final Stage stage;public final java.util.UUID actor,operation;
    public RareDeathCheckpoint(Stage stage,java.util.UUID actor,java.util.UUID operation){this.stage=stage;this.actor=actor;this.operation=operation;}
}
