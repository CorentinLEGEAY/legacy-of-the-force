package com.legacyoftheforce.client;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpeederHullGeometryTest {
    @Test void allFacesAreFiniteAndNonDegenerateAcrossRotations(){
        for(var kind:List.of("chassis_light","chassis_forest","body_cowling","seat_pilot","seat_passenger","engine_standard","thruster_cryo","battery_small","armor_plate","stabilizer_gyro","cargo_crate"))for(int rotation=0;rotation<4;rotation++){
            var mesh=SpeederHullGeometry.build(List.of(new SpeederHullGeometry.Module(kind,0,0,0,rotation)));
            assertFalse(mesh.isEmpty(),kind);
            for(var face:mesh){
                var a=face.a();var b=face.b();var c=face.c();
                double ux=b.x()-a.x(),uy=b.y()-a.y(),uz=b.z()-a.z(),vx=c.x()-a.x(),vy=c.y()-a.y(),vz=c.z()-a.z();
                double nx=uy*vz-uz*vy,ny=uz*vx-ux*vz,nz=ux*vy-uy*vx;
                assertTrue(Double.isFinite(nx*nx+ny*ny+nz*nz)&&nx*nx+ny*ny+nz*nz>1e-12,kind);
                for(var p:List.of(face.a(),face.b(),face.c(),face.d()))assertTrue(Math.abs(p.x())<1&&Math.abs(p.y())<1&&Math.abs(p.z())<1,kind);
            }
        }
    }
    @Test void deckTopFacesPointUpAndUnderbodyPointsDown(){
        var mesh=SpeederHullGeometry.build(List.of(new SpeederHullGeometry.Module("chassis_light",0,0,0,0)));
        var bottom=mesh.get(0);var top=mesh.get(1);
        assertTrue(normalY(bottom)<0);assertTrue(normalY(top)>0);
    }
    @Test void meshBudgetIsBoundedAndInputIsNotMutated(){
        var modules=new ArrayList<SpeederHullGeometry.Module>();
        for(int i=0;i<128;i++)modules.add(new SpeederHullGeometry.Module("seat_pilot",i%12,i%7,i%5,i%4));
        var copy=List.copyOf(modules);var mesh=SpeederHullGeometry.build(modules);
        assertEquals(copy,modules);assertTrue(mesh.size()<128*80);assertThrows(UnsupportedOperationException.class,()->mesh.clear());
        modules.add(modules.getFirst());assertTrue(SpeederHullGeometry.build(modules).isEmpty());
    }
    @Test void fairingsDoNotFillEmptyBaysOrInventTowersUnderSidewaysAttachments(){
        var sparse=SpeederHullGeometry.build(List.of(new SpeederHullGeometry.Module("chassis_light",0,0,0,0),
                new SpeederHullGeometry.Module("chassis_light",2,0,0,0)));
        assertTrue(sparse.stream().flatMap(f->List.of(f.a(),f.b(),f.c(),f.d()).stream()).noneMatch(p->p.x()>.6&&p.x()<1.4));
        var elevated=SpeederHullGeometry.build(List.of(new SpeederHullGeometry.Module("chassis_light",0,0,0,0),
                new SpeederHullGeometry.Module("seat_pilot",0,2,0,0)));
        assertTrue(elevated.stream().flatMap(f->List.of(f.a(),f.b(),f.c(),f.d()).stream()).noneMatch(p->p.y()>.1&&p.y()<1.4));
    }
    @Test void joinedDecksHaveFewerCapsAndOnlyExposedBowsEmitLight(){
        var single=SpeederHullGeometry.build(List.of(new SpeederHullGeometry.Module("chassis_light",0,0,0,0)));
        var pair=SpeederHullGeometry.build(List.of(new SpeederHullGeometry.Module("chassis_light",0,0,0,0),
                new SpeederHullGeometry.Module("chassis_light",0,0,1,0)));
        assertTrue(pair.size()<single.size()*2);
        assertEquals(single.stream().filter(SpeederHullGeometry.Face::emissive).count(),pair.stream().filter(SpeederHullGeometry.Face::emissive).count());
        for(var face:pair)if(face.emissive())assertTrue(face.a().z()<-.8&&face.c().z()<-.8);
    }
    private static double normalY(SpeederHullGeometry.Face f){var a=f.a();var b=f.b();var c=f.c();return (b.z()-a.z())*(c.x()-a.x())-(b.x()-a.x())*(c.z()-a.z());}
}
