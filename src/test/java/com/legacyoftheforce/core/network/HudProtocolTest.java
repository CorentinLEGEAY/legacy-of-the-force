package com.legacyoftheforce.core.network;

import com.legacyoftheforce.core.api.*;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HudProtocolTest {
    @Test void inspectionRequestsHaveFixedSizeAndRejectUnknownModesOrNegativeSequences(){
        for(int mode=0;mode<=2;mode++){
            var buffer=new RegistryFriendlyByteBuf(Unpooled.buffer(),RegistryAccess.EMPTY);
            try{var value=new ForceViewRequest(Long.MAX_VALUE,mode);ForceViewRequest.CODEC.encode(buffer,value);
                assertEquals(9,buffer.readableBytes());assertEquals(value,ForceViewRequest.CODEC.decode(buffer));
            }finally{buffer.release();}
        }
        assertThrows(IllegalArgumentException.class,()->new ForceViewRequest(-1,1));
        assertThrows(IllegalArgumentException.class,()->new ForceViewRequest(0,3));
    }
    @Test void bothHudProjectionsRoundTripWithSmallPayloadsAndTheirDimension(){
        var dimension=ResourceLocation.parse("legacyoftheforce:jedha");
        var force=new ForceViewPayload(dimension,new ForceViewSnapshot(3,true,32,31.5,24,17.2,true,"group_grabbed","cooldown"));
        var saber=new SaberViewPayload(dimension,new SaberViewSnapshot(15,true,82.5,2,4,10,35,6,12,95,3,4));
        var buffer=new RegistryFriendlyByteBuf(Unpooled.buffer(),RegistryAccess.EMPTY);
        try{
            ForceViewPayload.CODEC.encode(buffer,force);assertTrue(buffer.readableBytes()<192);assertEquals(force,ForceViewPayload.CODEC.decode(buffer));assertEquals(0,buffer.readableBytes());
            buffer.clear();SaberViewPayload.CODEC.encode(buffer,saber);assertTrue(buffer.readableBytes()<96);assertEquals(saber,SaberViewPayload.CODEC.decode(buffer));assertEquals(0,buffer.readableBytes());
        }finally{buffer.release();}
    }
    @Test void malformedProjectionNumbersAndTextCannotBecomeReadyState(){
        assertThrows(IllegalArgumentException.class,()->new ForceViewSnapshot(3,true,33,1,6,2,true,"grabbed",""));
        assertThrows(IllegalArgumentException.class,()->new ForceViewSnapshot(2,false,1,Double.NaN,6,2,false,"grabbed",""));
        assertThrows(IllegalArgumentException.class,()->new ForceViewSnapshot(2,false,1,1,25,2,false,"grabbed",""));
        assertThrows(IllegalArgumentException.class,()->new ForceViewSnapshot(2,false,1,1,6,Double.POSITIVE_INFINITY,false,"grabbed",""));
        assertThrows(IllegalArgumentException.class,()->new ForceViewSnapshot(2,false,1,1,6,2,false,"../claim",""));
        assertThrows(IllegalArgumentException.class,()->new SaberViewSnapshot(4,true,100,1,0,0,0,0,0,100,1,1));
        assertThrows(IllegalArgumentException.class,()->new SaberViewSnapshot(1,true,101,1,0,0,0,0,0,100,1,1));
        assertThrows(IllegalArgumentException.class,()->new SaberViewSnapshot(1,true,100,1,0,1_000_001,0,0,0,100,1,1));
    }
    @Test void shortDefensiveWindowsAreCriticalUpdatesAndEnergyUsesPeriodicRefresh(){
        var baseline=new SaberViewSnapshot(5,true,100,1,0,0,0,0,0,100,1,1);
        var energy=new SaberViewSnapshot(5,true,99,1,0,0,0,0,0,100,1,1);
        var guard=new SaberViewSnapshot(5,true,90,1,0,0,35,6,0,100,1,1);
        assertFalse(energy.importantChange(baseline));assertTrue(guard.importantChange(baseline));
        assertTrue(baseline.importantChange(guard));assertTrue(SaberViewSnapshot.empty().importantChange(baseline));
    }
}
