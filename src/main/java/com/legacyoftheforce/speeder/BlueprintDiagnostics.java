package com.legacyoftheforce.speeder;

import java.util.*;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import static com.legacyoftheforce.speeder.SpeederBlueprint.*;
import static com.legacyoftheforce.speeder.SpeederModule.Family;

/** Server-computed editor hints. BlueprintValidator remains the sole design acceptance decision. */
public final class BlueprintDiagnostics {
    public static final int DETACHED=1,SEAT_BLOCKED=2,PROPULSION=4,OVERLAP=8;
    public static boolean available(Plan plan,Map<ResourceLocation,SpeederModule> catalog){
        if(plan.modules().size()>128||plan.width()<1||plan.width()>12||plan.height()<1||plan.height()>7||plan.depth()<1||plan.depth()>5)return false;
        for(var part:plan.modules()){
            var at=part.at();if(at.x()<0||at.x()>=plan.width()||at.y()<0||at.y()>=plan.height()||at.z()<0||at.z()>=plan.depth()||part.rotation()<0||part.rotation()>3||!catalog.containsKey(part.kind()))return false;
        }
        return true;
    }
    public static Map<Cell,Integer> inspect(Plan plan,Map<ResourceLocation,SpeederModule> catalog){
        if(!available(plan,catalog))return Map.of();
        var cells=new HashMap<Cell,PlacedModule>();var flags=new HashMap<Cell,Integer>();PlacedModule root=null;
        for(var part:plan.modules()){
            if(cells.put(part.at(),part)!=null)mark(flags,part.at(),OVERLAP);
            var definition=catalog.get(part.kind());if(root==null&&definition!=null&&definition.family()==Family.CHASSIS)root=part;
        }
        var connected=new HashSet<Cell>();var queue=new ArrayDeque<PlacedModule>();
        if(root!=null){queue.add(root);connected.add(root.at());}
        while(!queue.isEmpty()){
            var part=queue.removeFirst();var definition=catalog.get(part.kind());if(definition==null)continue;
            for(var direction:Direction.values()){
                var other=cells.get(offset(part.at(),direction));if(other==null||connected.contains(other.at()))continue;
                var adjacent=catalog.get(other.kind());
                if(adjacent!=null&&definition.connects(direction,part.rotation())&&adjacent.connects(direction.getOpposite(),other.rotation())){connected.add(other.at());queue.add(other);}
            }
        }
        for(var part:plan.modules()){
            var definition=catalog.get(part.kind());if(definition==null)continue;
            if(!connected.contains(part.at()))mark(flags,part.at(),DETACHED);
            var family=definition.family();
            if(family==Family.PILOT||family==Family.PASSENGER){
                Direction front=Direction.NORTH;for(int turn=0;turn<part.rotation();turn++)front=front.getClockWise();
                if(cells.containsKey(offset(part.at(),Direction.UP))||cells.containsKey(offset(part.at(),front))||family==Family.PASSENGER&&part.rotation()!=0)mark(flags,part.at(),SEAT_BLOCKED);
                if(family==Family.PILOT&&part.rotation()!=0)mark(flags,part.at(),PROPULSION);
                if(family==Family.PASSENGER)for(var other:plan.modules()){
                    var adjacent=catalog.get(other.kind());if(other==part||adjacent==null||adjacent.family()!=Family.PILOT&&adjacent.family()!=Family.PASSENGER)continue;
                    int dx=other.at().x()-part.at().x(),dy=other.at().y()-part.at().y(),dz=other.at().z()-part.at().z();
                    if(Math.abs(dy)<3&&dx*dx+dz*dz<4){mark(flags,part.at(),SEAT_BLOCKED);mark(flags,other.at(),SEAT_BLOCKED);}
                }
            }
            if(family==Family.ENGINE&&part.rotation()==0&&cells.containsKey(offset(part.at(),Direction.NORTH)))mark(flags,part.at(),PROPULSION);
        }
        return Map.copyOf(flags);
    }
    private static void mark(Map<Cell,Integer> flags,Cell cell,int flag){flags.merge(cell,flag,(left,right)->left|right);}
    private static Cell offset(Cell cell,Direction direction){return new Cell(cell.x()+direction.getStepX(),cell.y()+direction.getStepY(),cell.z()+direction.getStepZ());}
    private BlueprintDiagnostics(){}
}
