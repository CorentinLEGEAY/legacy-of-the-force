package com.legacyoftheforce.lightsaber;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SaberProjectionWindowsTest {
    @Test void projectedParryExpiresAtTheActualServerBoundaryWithoutChangingCooldown(){
        var state=new SaberEndurance();assertTrue(state.beginGuard(100,10,6,40,20));
        assertEquals(6,state.parryRemaining(100));assertEquals(1,state.parryRemaining(105));assertEquals(0,state.parryRemaining(106));
        assertEquals(34,state.guardRemaining(106));assertEquals(0,state.guardRemaining(140));assertEquals(90,state.energy());
        state.endGuard();assertEquals(0,state.parryRemaining(101));assertEquals(39,state.guardRemaining(101));
    }
    @Test void longPersistedDeadlinesStayBoundedWithoutBecomingAvailable(){
        var state=new SaberEndurance();assertTrue(state.attacking(Long.MAX_VALUE-4,10,20,20));
        assertEquals(4,state.attackRemaining(Long.MAX_VALUE-4));assertEquals(0,state.attackRemaining(Long.MAX_VALUE));
        assertEquals(0,state.attackRemaining(-1));
    }
}
