package com.legacyoftheforce.client;
/** Scoped only to a render call, never a global change to Minecraft window dimensions. */
public final class ResponsiveRenderContext {
    private static final ThreadLocal<ResponsiveContainerScreen<?>> ACTIVE=new ThreadLocal<>();
    public static ResponsiveContainerScreen<?> active(){return ACTIVE.get();}
    public static ResponsiveContainerScreen<?> set(ResponsiveContainerScreen<?> value){var old=ACTIVE.get();if(value==null)ACTIVE.remove();else ACTIVE.set(value);return old;}
    private ResponsiveRenderContext(){}
}
