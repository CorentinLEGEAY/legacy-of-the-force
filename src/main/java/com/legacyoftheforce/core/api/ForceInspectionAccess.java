package com.legacyoftheforce.core.api;

import java.util.Objects;
import net.minecraft.server.level.ServerPlayer;

/** Only subscribes to bounded read-only diagnostics. It cannot execute a Force action. */
public final class ForceInspectionAccess {
    @FunctionalInterface public interface Handler { void request(ServerPlayer actor,long sequence,int mode); }
    private static Handler handler=(actor,sequence,mode)->{};
    public static void install(Handler implementation){handler=Objects.requireNonNull(implementation);}
    public static void request(ServerPlayer actor,long sequence,int mode){
        if(actor!=null&&actor.server.isSameThread()&&!actor.isFakePlayer()&&sequence>=0&&mode>=0&&mode<=2)handler.request(actor,sequence,mode);
    }
    private ForceInspectionAccess(){}
}
