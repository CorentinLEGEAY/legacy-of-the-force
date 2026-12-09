package com.legacyoftheforce.planets;

/** Integrates a parabolic arch across each voxel column so steep sides remain connected. */
final class PlanetArchGeometry {
    static boolean contains(int height,int x,int y,int z){
        if(Math.abs(x)>6||Math.abs(z)>1||y< -5||y>height)return false;
        double inner=height*(1-Math.pow((Math.abs(x)+.6)/7.0,2));
        double outer=height*(1-Math.pow(Math.max(0,Math.abs(x)-.6)/7.0,2));
        return (y>=inner-2||Math.abs(x)>=5)&&y<=outer+1;
    }
    private PlanetArchGeometry(){}
}
