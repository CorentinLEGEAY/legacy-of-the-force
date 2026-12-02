package com.legacyoftheforce.client;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.operation.AtomicNbtFile;
import com.legacyoftheforce.rpg.SkillMenu;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.nbt.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Native client input driver for one grouped fixture campaign. Never distributed in the production JAR. */
@EventBusSubscriber(modid="legacyoftheforce",value=Dist.CLIENT)
public final class FinalRuntimeClientDriver {
    private record Action(long sequence, String kind, String value) {}
    private static final ArrayDeque<Action> QUEUE=new ArrayDeque<>();
    private static final ListTag actions=new ListTag(),messages=new ListTag(),frames=new ListTag();
    private static final long STARTED=System.nanoTime();
    private static Action current;
    private static long ticks,waitUntil,startedAt,lastSequence=-1;
    private static int step,pointsBefore;
    private static boolean active,failed,passed,paged;

    private static boolean eligible(Minecraft mc) {
        return Boolean.getBoolean("lotf.validation.finalCampaign")
                && mc.gameDirectory.toPath().getFileName().toString().startsWith("run-final-client-")
                && mc.getCurrentServer()!=null && mc.getCurrentServer().ip.equals("127.0.0.1:25589");
    }
    private static void require(boolean valid,String message) {if(!valid)throw new IllegalStateException(message);}

    @SubscribeEvent public static void feedback(ClientChatReceivedEvent.System event) {
        var mc=Minecraft.getInstance();if(!eligible(mc)||failed)return;
        String text=event.getMessage().getString();
        if(messages.size()<256) {var row=new CompoundTag();row.putLong("tick",ticks);row.putString("text",text.substring(0,Math.min(2048,text.length())));messages.add(row);}
        if(text.equals("LOTF_FINAL_PASS"))passed=true;
        if(!text.startsWith("LOTF_FINAL_ACTION "))return;
        try {
            var fields=text.split(" ",4);require(fields.length>=3,"Malformed fixture action");
            long sequence=Long.parseLong(fields[1]);
            if(sequence<=lastSequence)return;
            require(sequence<=10000&&QUEUE.size()<32,"Fixture action budget exceeded");
            QUEUE.add(new Action(sequence,fields[2],fields.length==4?fields[3]:""));lastSequence=sequence;
        }catch(Exception invalid){fail(mc,invalid);}
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc=Minecraft.getInstance();if(!eligible(mc)||failed)return;ticks++;
        try {
            require((System.nanoTime()-STARTED)/1_000_000_000L<600,"Grouped client deadline exceeded");
            if(mc.player==null||mc.level==null||mc.gameMode==null||mc.getConnection()==null)return;
            active=true;require(mc.player.isAlive(),"Original client must stay alive");
            if(current==null) {
                current=QUEUE.poll();if(current==null)return;
                step=0;paged=false;startedAt=ticks;waitUntil=ticks;
            }
            require(ticks-startedAt<2400,"Fixture action timed out: "+current.kind());
            if(ticks<waitUntil)return;
            if(current.kind().equals("learn_shield")){learnShield(mc);return;}
            if(step==0) {
                switch(current.kind()) {
                    case "command" -> {
                        require(allowedCommand(current.value()),"Unexpected fixture command");
                        mc.getConnection().sendCommand(current.value());
                    }
                    case "slot" -> {
                        int slot=Integer.parseInt(current.value());require(slot>=0&&slot<9,"Hotbar slot out of range");
                        mc.player.getInventory().selected=slot;
                        mc.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
                    }
                    case "face" -> {
                        var coordinates=current.value().split(" ");require(coordinates.length==3,"Invalid facing target");
                        var point=new Vec3(Double.parseDouble(coordinates[0]),Double.parseDouble(coordinates[1]),Double.parseDouble(coordinates[2]));
                        require(Double.isFinite(point.lengthSqr())&&point.distanceToSqr(mc.player.getEyePosition())>1e-8
                                &&point.distanceToSqr(mc.player.getEyePosition())<=1024,"Facing target outside fixture bounds");
                        NativeWalkingDriver.face(mc,point);
                    }
                    case "close" -> mc.player.closeContainer();
                    case "capture" -> capture(mc,current.value());
                    case "finish" -> {
                        require(passed,"Server must verify the campaign before client completion");finish(mc);return;
                    }
                    default -> throw new IllegalStateException("Unknown fixture action: "+current.kind());
                }
                step=1;waitUntil=ticks+(current.kind().equals("command")?24:12);return;
            }
            completed(mc);
        }catch(Exception failure){fail(mc,failure);}
    }
    private static boolean allowedCommand(String command) {
        if(command.length()>256||!command.matches("[a-z0-9_:. -]+"))return false;
        return command.startsWith("lotf speeder plans ")||command.startsWith("lotf skill learn ")
                ||Set.of("lotf force grab","lotf force cancel","lotf force power debris_shield","lotf force status","lotf diagnostics").contains(command);
    }
    private static void learnShield(Minecraft mc) {
        if(step==0){mc.getConnection().sendCommand("lotf skill menu");step=1;waitUntil=ticks+12;return;}
        if(!(mc.screen instanceof SkillScreen screen)||!(mc.player.containerMenu instanceof SkillMenu menu))return;
        int index=SkillMenu.IDS.indexOf("debris_shield");require(index>=0,"Shield must be part of the production tree");
        if(step==1){capture(mc,"tree-first");step=2;waitUntil=ticks+10;return;}
        if(step==2) {
            String label=Component.translatable("power.legacyoftheforce.debris_shield").getString();
            Button node=screen.children().stream().filter(child->child instanceof Button).map(child->(Button)child)
                    .filter(button->button.visible&&button.getMessage().getString().equals(label)).findFirst().orElse(null);
            if(node==null) {
                require(!paged,"Shield must be accessible on the second tree page");
                String next=ReadOnlyTextPane.pageButton(true,()->{}).build().getMessage().getString();
                var button=screen.children().stream().filter(child->child instanceof Button).map(child->(Button)child)
                        .filter(value->value.visible&&value.active&&value.getMessage().getString().equals(next)).findFirst().orElseThrow();
                click(screen,button);paged=true;waitUntil=ticks+12;return;
            }
            if(menu.state(index)==0)return;
            require(menu.state(index)==1&&node.active,"Shield must be learnable through the actual button");
            capture(mc,"tree-shield");pointsBefore=menu.points();click(screen,node);step=3;waitUntil=ticks+12;return;
        }
        if(step==3) {
            if(menu.state(index)!=3)return;
            require(menu.points()==pointsBefore-1,"Learning must consume one real skill point");
            capture(mc,"tree-learned");var row=new CompoundTag();row.putInt("index",index);row.putBoolean("paged",paged);
            row.putInt("pointsBefore",pointsBefore);row.putInt("pointsAfter",menu.points());row.putInt("state",menu.state(index));actions.add(row);
            mc.player.closeContainer();step=4;waitUntil=ticks+12;return;
        }
        completed(mc);
    }
    private static void click(SkillScreen screen,Button button) {
        require(button.visible&&button.active,"Widget must be visible and active");
        double x=button.getX()+button.getWidth()/2d,y=button.getY()+button.getHeight()/2d;
        require(screen.mouseClicked(x,y,0),"Native screen must accept the widget click");
        screen.mouseReleased(x,y,0);
    }
    private static void capture(Minecraft mc,String key) {
        require(key.matches("[a-z0-9_-]{1,40}"),"Invalid capture name");
        String name="final-"+current.sequence()+"-"+key+".png";
        net.minecraft.client.Screenshot.grab(mc.gameDirectory,name,mc.getMainRenderTarget(),message->LegacyOfTheForce.LOGGER.info("FINAL_NATIVE_CAPTURE {}",name));
        var frame=new CompoundTag();frame.putString("file",name);frame.putInt("width",mc.getWindow().getGuiScaledWidth());frame.putInt("height",mc.getWindow().getGuiScaledHeight());frames.add(frame);
    }
    private static void completed(Minecraft mc) {
        var row=new CompoundTag();row.putLong("sequence",current.sequence());row.putString("kind",current.kind());row.putString("value",current.value());row.putLong("tick",ticks);
        row.putInt("selected",mc.player.getInventory().selected);actions.add(row);
        LegacyOfTheForce.LOGGER.info("FINAL_NATIVE_ACTION {} {}",current.sequence(),current.kind());current=null;
    }
    private static void finish(Minecraft mc)throws Exception {
        var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putLong("pid",ProcessHandle.current().pid());proof.putUUID("owner",mc.player.getUUID());
        proof.putString("server",mc.getCurrentServer().ip);proof.put("actions",actions);proof.put("messages",messages);proof.put("frames",frames);
        proof.put("Inventory",mc.player.getInventory().save(new ListTag()));proof.putString("dimension",mc.level.dimension().location().toString());
        AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/final-runtime-client.nbt"),proof,2*1024*1024);
        LegacyOfTheForce.LOGGER.info("FINAL_NATIVE_CLIENT_PASS");mc.stop();
    }
    private static void fail(Minecraft mc,Exception failure) {
        failed=true;LegacyOfTheForce.LOGGER.error("FINAL_NATIVE_CLIENT_FAILED",failure);if(active)mc.stop();
    }
}
