package com.legacyoftheforce.core.api;

/** Read-only combat view. Remaining ticks never authorize a strike, guard or counter on the client. */
public record SaberViewSnapshot(int equipment,boolean available,double endurance,int style,int form,
        int attackTicks,int guardTicks,int parryTicks,int counterTicks,int condition,int crystalState,int bond) {
    public SaberViewSnapshot {
        if(equipment<0||equipment>15||(equipment&4)!=0&&(equipment&1)==0||(equipment&8)!=0&&(equipment&2)==0
                ||!Double.isFinite(endurance)||endurance<0||endurance>100||style<0||style>2||form<0||form>4
                ||!ticks(attackTicks)||!ticks(guardTicks)||!ticks(parryTicks)||!ticks(counterTicks)
                ||condition<0||condition>100||crystalState<0||crystalState>3||bond<0||bond>4)
            throw new IllegalArgumentException("Invalid saber combat view");
    }
    private static boolean ticks(int value){return value>=0&&value<=1_000_000;}
    public boolean equipped(){return (equipment&3)!=0;}
    public boolean mainActive(){return (equipment&4)!=0;}
    public boolean offActive(){return (equipment&8)!=0;}
    public boolean importantChange(SaberViewSnapshot other){
        return other==null||equipment!=other.equipment||available!=other.available||style!=other.style||form!=other.form
                ||(attackTicks>0)!=(other.attackTicks>0)||(guardTicks>0)!=(other.guardTicks>0)
                ||(parryTicks>0)!=(other.parryTicks>0)||(counterTicks>0)!=(other.counterTicks>0)
                ||condition!=other.condition||crystalState!=other.crystalState||bond!=other.bond;
    }
    public static SaberViewSnapshot empty(){return new SaberViewSnapshot(0,false,0,1,0,0,0,0,0,0,0,0);}
}
