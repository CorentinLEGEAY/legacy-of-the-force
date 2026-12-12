package com.legacyoftheforce.client;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.operation.AtomicNbtFile;
import com.legacyoftheforce.rpg.SkillMenu;
import com.legacyoftheforce.planets.*;
import net.minecraft.core.*;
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
    private static int step,pointsBefore,pointCost;
    private static boolean active,failed,passed,paged,smallGuiApplied,finished;
    private static BlockPos portable;
    private static int portableBefore;
    private static int galleryPage;
    private static ListTag galleryInventory;
    private static ClientConfig.Profile galleryProfile;
    private static java.util.concurrent.CompletableFuture<Void> galleryReload;
    private static final ListTag loadSamples=new ListTag();
    private static long loadStarted;
    private static Set<UUID> loadIds;
    private static final ListTag groupSnapshots = new ListTag();
    private static final ListTag workshopSnapshots = new ListTag();
    private static final ListTag vehicleSnapshots=new ListTag(),vehicleMotion=new ListTag();
    private static final Map<UUID,Object> vehicleCachedPlans=new HashMap<>(),vehicleCachedLayouts=new HashMap<>(),vehicleCachedRenderers=new HashMap<>();
    private static final Map<UUID,CompoundTag> vehicleDesigns=new HashMap<>();
    private static java.util.concurrent.CompletableFuture<Void> vehicleReload;
    private static ClientConfig.Profile vehicleProfile;
    private static net.minecraft.client.CameraType vehicleDriveCamera;
    private static final ListTag vehicleWaits=new ListTag();
    private static String lastVehicleWait;
    private static final ListTag systemsFiles=new ListTag(),systemsSamples=new ListTag();
    private static long systemsStarted;
    private static final ListTag groupFlights = new ListTag();
    private static CompoundTag groupFlight;
    private static Set<UUID> flightIds;
    private static long flightStarted;
    private static net.minecraft.network.Connection groupCutConnection;
    private static CompoundTag groupCutProof;
    private static long groupCutArmedAt;

    private static boolean eligible(Minecraft mc) {
        return Boolean.getBoolean("lotf.validation.finalCampaign")
                && mc.gameDirectory.toPath().toAbsolutePath().normalize().getFileName().toString().startsWith("run-final-client-")
                && mc.getCurrentServer()!=null && mc.getCurrentServer().ip.equals("127.0.0.1:25589");
    }
    private static void require(boolean valid,String message) {if(!valid)throw new IllegalStateException(message);}

    @SubscribeEvent public static void feedback(ClientChatReceivedEvent.System event) {
        var mc=Minecraft.getInstance();if(!eligible(mc)||failed)return;
        String text=event.getMessage().getString();
        if(text.equals("LOTF_FINAL_ABORT")){fail(mc,new IllegalStateException("Native load observer aborted; retain server proof"));return;}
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
        var mc=Minecraft.getInstance();if(failed||finished)return;
        if(groupCutConnection!=null){
            try {
                if(!groupCutConnection.isConnected()&&groupCutConnection.getDisconnectionDetails()!=null){
                    groupCutProof.putBoolean("expectedDisconnect",true);
                    groupCutProof.putLong("disconnectedEpochMillis",System.currentTimeMillis());
                    groupCutProof.putString("reason",groupCutConnection.getDisconnectionDetails().reason().getString());
                    AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/final-runtime-client.nbt"),groupCutProof,2*1024*1024);
                    LegacyOfTheForce.LOGGER.info(Boolean.getBoolean("lotf.validation.finalWorkshop")?"FINAL_WORKSHOP_CLIENT_DISCONNECTED":"FINAL_GROUP_CLIENT_DISCONNECTED");finished=true;mc.stop();return;
                }
                require(System.nanoTime()-groupCutArmedAt<60_000_000_000L,"Expected owned group-server cut did not arrive");
                if(!eligible(mc))return;
            }catch(Exception failure){fail(mc,failure);return;}
        }
        if(active&&!eligible(mc)){fail(mc,new IllegalStateException("Original native connection ended before completion"));return;}
        if(!eligible(mc))return;ticks++;
        try {
            require((System.nanoTime()-STARTED)/1_000_000_000L<600,"Grouped client deadline exceeded");
            if(mc.player==null||mc.level==null||mc.gameMode==null||mc.getConnection()==null)return;
            if(Boolean.getBoolean("lotf.validation.smallGui")&&!smallGuiApplied){
                require(mc.getWindow().getWidth()==640&&mc.getWindow().getHeight()==360,"Small GUI fixture requires640x360 framebuffer");
                // Deliberate stress viewport below vanilla's selectable minimum height, using the native Window setter.
                mc.getWindow().setGuiScale(2d);smallGuiApplied=true;
                if(mc.screen!=null)mc.screen.resize(mc,mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight());
            }
            if(!active)LegacyOfTheForce.LOGGER.info("FINAL_NATIVE_CLIENT_BOUND profile={} server={} pid={}",mc.gameDirectory.toPath().toAbsolutePath().normalize(),mc.getCurrentServer().ip,ProcessHandle.current().pid());
            active=true;require(mc.player.isAlive(),"Original client must stay alive");
            if(current==null) {
                current=QUEUE.poll();if(current==null)return;
                step=0;paged=false;startedAt=ticks;waitUntil=ticks;
            }
            require(ticks-startedAt<2400,"Fixture action timed out: "+current.kind());
            if(ticks<waitUntil)return;
            if(current.kind().equals("learn_shield")){learnShield(mc);return;}
            if(current.kind().equals("garage")){garage(mc);return;}
            if(current.kind().equals("review_state")){reviewState(mc);return;}
            if(current.kind().startsWith("travel_")){travel(mc);return;}
            if(current.kind().equals("asset_gallery")){assetGallery(mc);return;}
            if(current.kind().equals("load_observe")){observeLoad(mc);return;}
            if(current.kind().equals("group_snapshot")){observeGroup(mc);return;}
            if(current.kind().equals("group_flight")){observeGroupFlight(mc);return;}
            if(current.kind().equals("workshop_action")){workshopAction(mc);return;}
            if(current.kind().equals("workshop_snapshot")){workshopSnapshot(mc);return;}
            if(current.kind().startsWith("vehicle_")){vehicleAction(mc);return;}
            if(current.kind().startsWith("systems_")){systemsAction(mc);return;}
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
                    case "group_arm_cut" -> {
                        require(Boolean.getBoolean("lotf.validation.finalGroups")&&!groupSnapshots.isEmpty(),"Group scope and prior held snapshot required");
                        groupCutProof=clientProof(mc);groupCutProof.putString("scope","native_group_socket_disconnection_after_held_snapshot");
                        groupCutProof.putBoolean("expectedDisconnect",false);groupCutProof.putLong("armedEpochMillis",System.currentTimeMillis());
                        groupCutConnection=mc.getConnection().getConnection();groupCutArmedAt=System.nanoTime();
                    }
                    case "inventory_arm_cut" -> {
                        require(Boolean.getBoolean("lotf.validation.finalWorkshop")&&!workshopSnapshots.isEmpty(),"Workshop scope and initial inventory observation required");
                        groupCutProof=clientProof(mc);groupCutProof.putString("scope","native_workshop_pending_action_socket_disconnect");
                        groupCutProof.putBoolean("expectedDisconnect",false);groupCutProof.putLong("armedEpochMillis",System.currentTimeMillis());
                        groupCutConnection=mc.getConnection().getConnection();groupCutArmedAt=System.nanoTime();
                    }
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
    private static void showGallery(Minecraft mc,int page){
        ClientConfig.PROFILE.set(page>=14?ClientConfig.Profile.values()[page-14]:galleryProfile);
        mc.setScreen(new V1AssetGalleryScreen(page));waitUntil=ticks+24;
    }
    private static void assetGallery(Minecraft mc){
        require(Boolean.getBoolean("lotf.validation.finalAssets"),"Explicit native asset review flag required");
        if(step==4){completed(mc);return;}
        if(step==0){galleryInventory=mc.player.getInventory().save(new ListTag());galleryProfile=ClientConfig.PROFILE.get();galleryPage=0;
            showGallery(mc,0);step=1;waitUntil=ticks+140;return;}
        if(step==2){
            if(!galleryReload.isDone())return;galleryReload.join();galleryPage=0;showGallery(mc,0);step=3;return;
        }
        require(mc.screen instanceof V1AssetGalleryScreen,"The native gallery must remain open");
        var screen=(V1AssetGalleryScreen)mc.screen;var row=screen.observed();row.putBoolean("afterReload",step==3);row.putString("profile",ClientConfig.PROFILE.get().name());actions.add(row);
        capture(mc,"assets-"+(step==3?"reload-":"page-")+galleryPage);
        galleryPage++;
        if(step==1&&galleryPage==V1AssetGalleryScreen.PAGES){
            ClientConfig.PROFILE.set(galleryProfile);mc.setScreen(null);galleryReload=mc.reloadResourcePacks();step=2;waitUntil=ticks+8;return;
        }
        if(step==3&&galleryPage==4){
            require(galleryInventory.equals(mc.player.getInventory().save(new ListTag())),"Preview/reload must not create server or client owned items");
            ClientConfig.PROFILE.set(galleryProfile);mc.setScreen(null);step=4;waitUntil=ticks+12;return;
        }
        showGallery(mc,galleryPage);
    }
    private static void useTerminal(Minecraft mc,BlockPos pos){
        require(mc.player.canInteractWithBlock(pos,0),"Terminal must be within native reach");
        mc.gameMode.useItemOn(mc.player,net.minecraft.world.InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(pos),Direction.NORTH,pos,false));
    }
    private static net.minecraft.world.phys.BlockHitResult placement(Minecraft mc){
        for(var mutable:BlockPos.betweenClosed(mc.player.blockPosition().offset(-2,-2,-2),mc.player.blockPosition().offset(2,1,2))){
            var support=mutable.immutable();if(mc.level.getBlockState(support).getCollisionShape(mc.level,support).isEmpty())continue;
            for(var face:Direction.values()){
                var pos=support.relative(face);var state=mc.level.getBlockState(pos);
                if((!state.isAir()&&!state.is(net.minecraft.world.level.block.Blocks.SNOW))||!mc.player.canInteractWithBlock(pos,0)
                        ||mc.level.players().stream().anyMatch(player->new net.minecraft.world.phys.AABB(pos).intersects(player.getBoundingBox())))continue;
                return new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(support).add(Vec3.atLowerCornerOf(face.getNormal()).scale(.5)),face,support,false);
            }
        }throw new IllegalStateException("No supported portable terminal placement in native reach");
    }
    private static void travel(Minecraft mc){
        var fields=current.value().split(" ");var planet=PlanetId.valueOf(fields[0].toUpperCase(Locale.ROOT));
        String kind=current.kind(),key="travel-"+planet.key()+"-";
        if(kind.equals("travel_decode")){
            if(step==0){require(fields.length==4,"Home terminal coordinates required");useTerminal(mc,new BlockPos(Integer.parseInt(fields[1]),Integer.parseInt(fields[2]),Integer.parseInt(fields[3])));step=1;waitUntil=ticks+16;return;}
            if(!(mc.screen instanceof GalacticTerminalScreen screen)||!(mc.player.containerMenu instanceof GalacticTerminalMenu menu))return;
            if(step==1){
                String label=Component.translatable("travel.legacyoftheforce.planet_"+planet.key()).getString();
                var destination=screen.children().stream().filter(child->child instanceof Button).map(child->(Button)child)
                        .filter(value->value.visible&&value.active&&value.getMessage().getString().contains(label)).findFirst().orElseThrow();
                clickWidget(screen,destination);step=2;waitUntil=ticks+14;return;
            }
            require(menu.selectedPlanet()==planet,"Server must select requested destination");
            if(step==2){require(!menu.known(),"Fresh undiscovered chart required");clickWidget(screen,button(screen,"travel.legacyoftheforce.decode"));step=3;waitUntil=ticks+60;return;}
            require(menu.known(),"Native chart payment must discover destination");capture(mc,key+"decoded");completed(mc);return;
        }
        if(kind.equals("travel_out")){
            if(step==2){if(!mc.level.dimension().equals(planet.dimension()))return;require(mc.player.containerMenu==mc.player.inventoryMenu,"Travel must close native terminal menu");capture(mc,key+"arrived");completed(mc);return;}
            if(!(mc.screen instanceof GalacticTerminalScreen screen)||!(mc.player.containerMenu instanceof GalacticTerminalMenu menu))return;
            require(menu.selectedPlanet()==planet&&menu.atHome()&&menu.known()&&menu.cost()==2,"Server-projected paid destination/cost required");
            if(step==0){clickWidget(screen,button(screen,"travel.legacyoftheforce.depart"));step=1;waitUntil=ticks+12;return;}
            require(mc.level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD),"First click must only request confirmation");capture(mc,key+"out-confirm");
            clickWidget(screen,button(screen,"travel.legacyoftheforce.confirm"));step=2;waitUntil=ticks+35;return;
        }
        require(kind.equals("travel_return"),"Unknown travel action");
        if(step==4){if(!mc.level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD))return;capture(mc,key+"returned");completed(mc);return;}
        require(mc.level.dimension().equals(planet.dimension()),"Actual target dimension before paid return required");
        if(step==0){
            require(mc.player.containerMenu==mc.player.inventoryMenu&&mc.player.getInventory().getItem(0).is(PlanetContent.TERMINAL_ITEM.get()),"Portable terminal fixture must still be owned");
            portableBefore=mc.player.getInventory().countItem(PlanetContent.TERMINAL_ITEM.get());mc.player.getInventory().selected=0;
            mc.getConnection().send(new ServerboundSetCarriedItemPacket(0));var hit=placement(mc);portable=hit.getBlockPos().relative(hit.getDirection());
            mc.gameMode.useItemOn(mc.player,net.minecraft.world.InteractionHand.MAIN_HAND,hit);step=1;waitUntil=ticks+16;return;
        }
        if(step==1){
            require(mc.level.getBlockState(portable).is(PlanetContent.TERMINAL.get())&&mc.player.getInventory().countItem(PlanetContent.TERMINAL_ITEM.get())==portableBefore-1,"Native placement must spend exactly one portable terminal");
            var row=new CompoundTag();row.putString("placement",planet.key());row.putIntArray("position",new int[]{portable.getX(),portable.getY(),portable.getZ()});row.putInt("countBefore",portableBefore);row.putInt("countAfter",portableBefore-1);actions.add(row);
            capture(mc,key+"portable");useTerminal(mc,portable);step=2;waitUntil=ticks+16;return;
        }
        if(!(mc.screen instanceof GalacticTerminalScreen screen)||!(mc.player.containerMenu instanceof GalacticTerminalMenu menu))return;
        require(menu.atPlanet()&&menu.credit(),"Prepaid return credit must be projected from actual planet");
        if(step==2){clickWidget(screen,button(screen,"travel.legacyoftheforce.return"));step=3;waitUntil=ticks+12;return;}
        capture(mc,key+"return-confirm");clickWidget(screen,button(screen,"travel.legacyoftheforce.confirm_return"));step=4;waitUntil=ticks+35;
    }
    private static void reviewState(Minecraft mc) {
        if(step==4){completed(mc);return;}
        if(step==0){mc.getConnection().sendCommand("lotf skill menu");step=1;waitUntil=ticks+16;return;}
        if(!(mc.screen instanceof SkillScreen screen)||!(mc.player.containerMenu instanceof SkillMenu menu))return;
        var values=current.value().split(" ");require(values.length==3,"Expected saved level, points and shield uses");
        int index=SkillMenu.IDS.indexOf("debris_shield");
        require(menu.level()==Integer.parseInt(values[0])&&menu.points()==Integer.parseInt(values[1])
                &&menu.state(index)==3&&menu.uses(index)==Integer.parseInt(values[2]),"Reconnected skill projection must match native saved state");
        if(step==1){capture(mc,"reloaded-tree");clickWidget(screen,button(screen,"profile.legacyoftheforce.title"));step=2;waitUntil=ticks+12;return;}
        require(screen.children().stream().anyMatch(child->child instanceof ReadOnlyTextPane),"Profile must open through the real mouse hitbox");
        capture(mc,"reloaded-profile");mc.player.closeContainer();step=4;waitUntil=ticks+12;
    }
    private static boolean allowedCommand(String command) {
        if(command.length()>256||!command.matches("[a-z0-9_:. -]+"))return false;
        return command.startsWith("lotf speeder plans ")||command.startsWith("lotf skill learn ")
                ||Set.of("lotf force grab","lotf force cancel","lotf force power debris_shield","lotf force status","lotf diagnostics").contains(command)
                ||Boolean.getBoolean("lotf.validation.finalLoad")&&command.equals("lotf force group")
                ||Boolean.getBoolean("lotf.validation.finalGroups")&&Set.of("lotf force group","lotf force rotate","lotf force nearer","lotf force farther","lotf force drop","lotf force throw_blocks").contains(command)
                ||Boolean.getBoolean("lotf.validation.finalVehicle")&&command.matches("lotf_vehicle_maintain (paint[0-4]|repair|recharge)")
                ||Boolean.getBoolean("lotf.validation.finalSystems")&&command.matches("lotf saber (form (basic|precision|ward|momentum|twin)|ignite main)");
    }
    private static net.minecraft.world.entity.Entity systemsEntity(Minecraft mc,String id){
        UUID identity=UUID.fromString(id);if(mc.player.getUUID().equals(identity))return mc.player;
        for(var entity:mc.level.entitiesForRendering())if(entity.getUUID().equals(identity))return entity;return null;
    }
    private static CompoundTag systemsStack(Minecraft mc,net.minecraft.world.item.ItemStack stack){return stack.isEmpty()?new CompoundTag():(CompoundTag)stack.save(mc.level.registryAccess());}
    private static void systemsSnapshot(Minecraft mc,String label)throws java.io.IOException{
        require(label.matches("[a-z0-9_-]{1,60}"),"Bounded native observation name required");
        var row=new CompoundTag();row.putString("label",label);row.putUUID("owner",mc.player.getUUID());row.putLong("gameTime",mc.level.getGameTime());row.putBoolean("renderReady",mc.screen==null&&mc.getOverlay()==null);
        row.put("Inventory",mc.player.getInventory().save(new ListTag()));row.putInt("selected",mc.player.getInventory().selected);row.putFloat("health",mc.player.getHealth());row.putFloat("absorption",mc.player.getAbsorptionAmount());row.putBoolean("speed",mc.player.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED));row.putBoolean("resistance",mc.player.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE));
        var players=new ListTag();for(var actor:mc.level.players()){
            var p=new CompoundTag();p.putUUID("owner",actor.getUUID());p.putDouble("x",actor.getX());p.putDouble("y",actor.getY());p.putDouble("z",actor.getZ());p.put("main",systemsStack(mc,actor.getMainHandItem()));p.put("offhand",systemsStack(mc,actor.getOffhandItem()));players.add(p);
        }row.put("players",players);var mobs=new ListTag();
        for(var entity:mc.level.entitiesForRendering())if(entity instanceof net.minecraft.world.entity.monster.Husk mob){
            var p=new CompoundTag();p.putUUID("UUID",mob.getUUID());p.putFloat("health",mob.getHealth());p.putDouble("x",mob.getX());p.putDouble("y",mob.getY());p.putDouble("z",mob.getZ());p.putBoolean("glowing",mob.isCurrentlyGlowing());p.putDouble("movementSpeed",mob.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED));mobs.add(p);
        }row.put("mobs",mobs);
        // Persist each finite action before acknowledging it; a late failure cannot discard the campaign.
        String file="systems/"+label+".nbt";var path=mc.gameDirectory.toPath().resolve("validation/"+file);
        require(!java.nio.file.Files.exists(path),"Preserve previous native observation: "+label);
        var shard=new CompoundTag();shard.putInt("schemaVersion",1);shard.putLong("pid",ProcessHandle.current().pid());shard.putUUID("owner",mc.player.getUUID());shard.put("snapshot",row);shard.put("samples",systemsSamples.copy());
        AtomicNbtFile.write(path,shard,2*1024*1024);
        var entry=new CompoundTag();entry.putString("label",label);entry.putString("file",file);entry.putInt("samples",systemsSamples.size());systemsFiles.add(entry);systemsSamples.clear();capture(mc,"systems-"+label);
    }
    private static void systemsAction(Minecraft mc)throws Exception{
        require(Boolean.getBoolean("lotf.validation.finalSystems"),"Exclusive native systems scope required");
        if(mc.getOverlay()!=null){waitUntil=ticks+10;return;}
        var fields=current.value().split(" ");String kind=current.kind();
        if(kind.equals("systems_ritual")){
            require(fields.length==2&&Set.of("corrupt","purify","focus").contains(fields[0]),"Bounded native ceremony required");
            if(step==0){require(mc.screen==null,"Actual inventory must be closed before opening the workshop");var pos=new BlockPos(201,65,199);NativeWalkingDriver.face(mc,Vec3.atCenterOf(pos));mc.gameMode.useItemOn(mc.player,net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false));step=1;waitUntil=ticks+16;return;}
            if(step==1){if(!(mc.screen instanceof SaberWorkshopScreen))return;step=2;waitUntil=ticks+12;return;}
            if(step==2){require(mc.screen instanceof SaberWorkshopScreen,"Real ritual workshop screen required");var widget=button(mc.screen,"workshop.legacyoftheforce."+fields[0]);clickWidget(mc.screen,widget);if(!fields[1].startsWith("wrong-"))clickWidget(mc.screen,widget);step=3;waitUntil=ticks+24;return;}
            if(step==3){mc.player.closeContainer();step=4;waitUntil=ticks+12;return;}
            require(mc.screen==null,"Workshop must close normally");systemsSnapshot(mc,fields[1]);completed(mc);return;
        }
        if(mc.screen!=null){waitUntil=ticks+10;return;}
        if(kind.equals("systems_snapshot")){if(step==0){step=1;waitUntil=ticks+30;return;}systemsSnapshot(mc,current.value());completed(mc);return;}
        if(kind.equals("systems_use")){
            int slot=Integer.parseInt(fields[0]);require(slot>=1&&slot<=4&&fields.length==2,"Bounded physical teaching slot required");
            if(step==0){mc.player.getInventory().selected=slot;mc.getConnection().send(new ServerboundSetCarriedItemPacket(slot));step=1;waitUntil=ticks+12;return;}
            if(step==1){mc.gameMode.useItem(mc.player,net.minecraft.world.InteractionHand.MAIN_HAND);step=2;waitUntil=ticks+24;return;}
            if(step==2){mc.player.getInventory().selected=0;mc.getConnection().send(new ServerboundSetCarriedItemPacket(0));step=3;waitUntil=ticks+12;return;}
            systemsSnapshot(mc,fields[1]);completed(mc);return;
        }
        if(kind.equals("systems_drop")){
            UUID crystal=UUID.fromString(fields[0]);
            if(step==0){int slot=-1;for(int i=0;i<9;i++){var data=mc.player.getInventory().getItem(i).get(com.legacyoftheforce.lightsaber.SaberContent.ASSEMBLY.get());if(data!=null&&data.crystal().flatMap(com.legacyoftheforce.lightsaber.KyberData::state).map(s->s.id().equals(crystal)).orElse(false))slot=i;}require(slot>=0,"Actual owned crystal must be in the hotbar before the native drop");mc.player.getInventory().selected=slot;mc.getConnection().send(new ServerboundSetCarriedItemPacket(slot));step=1;waitUntil=ticks+12;return;}
            if(step==1){require(mc.player.drop(false),"Actual native Q drop required");step=2;waitUntil=ticks+16;return;}
            completed(mc);return;
        }
        if(kind.equals("systems_cast")||kind.equals("systems_watch")){
            require(fields.length==5,"Bounded power observation required");String label=fields[0],power=fields[1];int duration=Integer.parseInt(fields[3]);require(duration>=20&&duration<=140,"Finite observation interval required");
            var target=systemsEntity(mc,fields[2]);var caster=systemsEntity(mc,fields[4]);if(target==null||caster==null){waitUntil=ticks+10;return;}
            NativeWalkingDriver.face(mc,target.getBoundingBox().getCenter());
            if(step==0){if(kind.equals("systems_cast"))mc.getConnection().sendCommand("lotf force cancel");step=1;waitUntil=ticks+10;return;}
            if(step==1){step=2;waitUntil=ticks+16;return;}
            if(step==2){if(kind.equals("systems_cast")){require(Set.of("sense","speed","reflexes","freeze","levitate","throw","wave","protect","heal","support","fear","dominate","choke","drain","lightning","chain_lightning").contains(power),"Known real power command required");mc.getConnection().sendCommand("lotf force power "+power);}systemsStarted=ticks;step=3;}
            long elapsed=ticks-systemsStarted;
            if(kind.equals("systems_cast")&&power.equals("speed"))mc.options.keyUp.setDown(elapsed<28);
            var sample=new CompoundTag();sample.putString("label",label);sample.putLong("gameTime",mc.level.getGameTime());sample.putUUID("target",target.getUUID());sample.putDouble("y",target.getY());sample.putDouble("casterX",caster.getX());sample.putDouble("casterZ",caster.getZ());
            if(target instanceof net.minecraft.world.entity.LivingEntity living){sample.putFloat("health",living.getHealth());sample.putDouble("movementSpeed",living.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED));}systemsSamples.add(sample);
            if(elapsed<duration)return;mc.options.keyUp.setDown(false);systemsSnapshot(mc,label);completed(mc);return;
        }
        if(kind.equals("systems_combat")){
            require(fields.length==4&&Set.of("attack","offhand","counter").contains(fields[1]),"Bounded native combat action required");var target=systemsEntity(mc,fields[2]);if(target==null){waitUntil=ticks+10;return;}NativeWalkingDriver.face(mc,target.getBoundingBox().getCenter());
            if(step==0){if(!fields[3].equals("none")){String prepare=fields[3].replace('_',' ');require(Set.of("style defensive","style balanced","style aggressive").contains(prepare),"Bounded combat preparation");mc.getConnection().sendCommand("lotf saber "+prepare);}step=1;waitUntil=ticks+20;return;}
            if(step==1){if(fields[1].equals("attack")){mc.gameMode.attack(mc.player,target);mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);}else mc.getConnection().sendCommand("lotf saber "+(fields[1].equals("counter")?"guard":"offhand"));step=2;waitUntil=ticks+(fields[1].equals("counter")?2:50);return;}
            if(step==2&&fields[1].equals("counter")){mc.getConnection().sendCommand("lotf_systems_strike");mc.getConnection().sendCommand("lotf saber counter");step=3;waitUntil=ticks+40;return;}
            if(step==3){mc.getConnection().sendCommand("lotf saber counter");step=4;waitUntil=ticks+20;return;}
            systemsSnapshot(mc,fields[0]);completed(mc);return;
        }
        if(kind.equals("systems_dodge")){
            require(fields.length==3&&Set.of("back","left","right").contains(fields[0]),"Bounded native dodge required");var target=systemsEntity(mc,fields[1]);if(target==null){waitUntil=ticks+10;return;}NativeWalkingDriver.face(mc,target.getBoundingBox().getCenter());
            if(step==0){step=1;waitUntil=ticks+20;return;}if(step==1){mc.getConnection().sendCommand("lotf saber dodge "+fields[0]);step=2;waitUntil=ticks+24;return;}systemsSnapshot(mc,fields[2]);completed(mc);return;
        }
        throw new IllegalStateException("Unknown bounded systems action: "+kind);
    }
    private static com.legacyoftheforce.speeder.SpeederEntity nativeVehicle(Minecraft mc,String id){
        UUID identity=UUID.fromString(id);com.legacyoftheforce.speeder.SpeederEntity found=null;
        for(var entity:mc.level.entitiesForRendering())if(entity.getUUID().equals(identity)){
            require(entity instanceof com.legacyoftheforce.speeder.SpeederEntity,"Expected actual native vehicle entity");found=(com.legacyoftheforce.speeder.SpeederEntity)entity;
        }
        return found;
    }
    private static Object recordValue(Object record,String name)throws ReflectiveOperationException{
        var method=record.getClass().getDeclaredMethod(name);method.setAccessible(true);return method.invoke(record);
    }
    private static void vehicleAction(Minecraft mc)throws Exception{
        require(Boolean.getBoolean("lotf.validation.finalVehicle"),"Exclusive native vehicle scope required");
        var fields=current.value().split(" ");String kind=current.kind();
        String identity=kind.equals("vehicle_snapshot")||kind.equals("vehicle_profile")?fields[1]:fields[0];
        var vehicle=nativeVehicle(mc,identity);
        if(vehicle==null||mc.getOverlay()!=null||mc.screen!=null){
            String reason=(vehicle==null?"missing_vehicle":"tracked_vehicle")+":"+(mc.screen==null?"world":mc.screen.getClass().getSimpleName())+":"+(mc.getOverlay()==null?"no_overlay":mc.getOverlay().getClass().getSimpleName());
            if(!reason.equals(lastVehicleWait)&&vehicleWaits.size()<32){
                lastVehicleWait=reason;var row=new CompoundTag();row.putString("kind",kind);row.putString("reason",reason);row.putInt("step",step);row.putLong("tick",ticks);row.putDouble("x",mc.player.getX());row.putDouble("y",mc.player.getY());row.putDouble("z",mc.player.getZ());vehicleWaits.add(row);
                LegacyOfTheForce.LOGGER.info("FINAL_VEHICLE_CLIENT_WAIT kind={} step={} reason={}",kind,step,reason);
            }
            waitUntil=ticks+10;return;
        }
        lastVehicleWait=null;
        if(!mc.player.isPassenger())NativeWalkingDriver.face(mc,vehicle.getBoundingBox().getCenter());
        if(kind.equals("vehicle_board")){
            require(fields.length==2&&Set.of("allow","deny").contains(fields[1]),"Bounded native boarding expectation required");
            if(step==0){step=1;waitUntil=ticks+20;return;}
            if(step==1){require(!mc.player.isPassenger()&&mc.player.distanceTo(vehicle)<4,"Native unmounted boarding reach required");mc.gameMode.interact(mc.player,vehicle,net.minecraft.world.InteractionHand.MAIN_HAND);step=2;waitUntil=ticks+20;return;}
            require((mc.player.getVehicle()==vehicle)==fields[1].equals("allow"),"Native boarding permission differs from expected result");completed(mc);return;
        }
        if(kind.equals("vehicle_guest")){
            require(fields.length==2,"Native guest identity required");var guest=UUID.fromString(fields[1]);
            var info=mc.getConnection().getPlayerInfo(guest);require(info!=null,"Native guest must be in the actual player list");
            if(step==0){mc.getConnection().sendCommand("lotf speeder guests allow "+info.getProfile().getName());step=1;waitUntil=ticks+20;return;}
            completed(mc);return;
        }
        if(kind.equals("vehicle_drive")){
            require(mc.player.getVehicle()==vehicle&&vehicle.getPassengers().size()==2,"Two projected native riders required");
            require(mc.getMainRenderTarget().width>=640&&mc.getMainRenderTarget().height>=360,"Keep both fleet test windows restored on display 3");
            if(step==0){vehicleDriveCamera=mc.options.getCameraType();mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);loadStarted=mc.level.getGameTime();step=1;}
            boolean pilot=vehicle.isPilotPassenger(mc.player);long elapsed=mc.level.getGameTime()-loadStarted;
            mc.player.setYRot(vehicle.getYRot()+(step>=2?45:0));mc.player.setXRot(12);
            mc.options.keyUp.setDown(step==1&&pilot);mc.options.keyDown.setDown(step==1&&!pilot);
            mc.options.keyLeft.setDown(step==1&&pilot);mc.options.keyRight.setDown(step==1&&!pilot);
            var sample=new CompoundTag();sample.putUUID("UUID",vehicle.getUUID());sample.putLong("gameTime",mc.level.getGameTime());sample.putDouble("x",vehicle.getX());sample.putDouble("y",vehicle.getY());sample.putDouble("z",vehicle.getZ());sample.putFloat("yaw",vehicle.getYRot());sample.putBoolean("pilot",pilot);sample.putInt("riders",vehicle.getPassengers().size());vehicleMotion.add(sample);
            if(step==1&&elapsed>=45){mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);capture(mc,"vehicle-two-riders");step=2;}
            if(step==2&&elapsed>=85){capture(mc,"vehicle-two-riders-quarter");step=3;}
            if(elapsed<145)return;
            mc.options.setCameraType(vehicleDriveCamera);vehicleDriveCamera=null;completed(mc);return;
        }
        if(kind.equals("vehicle_dismount")){
            if(step==0){mc.options.keyShift.setDown(true);step=1;waitUntil=ticks+10;return;}
            mc.options.keyShift.setDown(false);if(step==1){step=2;waitUntil=ticks+20;return;}
            require(!mc.player.isPassenger(),"Native sneak input must dismount the rider");completed(mc);return;
        }
        if(kind.equals("vehicle_force")){
            require(fields.length==2&&Set.of("brake","stabilize","lift_vehicle").contains(fields[1]),"Bounded real Force command required");
            if(step==0){step=1;waitUntil=ticks+20;return;}
            if(step==1){mc.getConnection().sendCommand("lotf force "+fields[1]);step=2;waitUntil=ticks+16;return;}
            completed(mc);return;
        }
        if(kind.equals("vehicle_attack")){
            if(step==0){step=1;waitUntil=ticks+20;return;}
            if(step==1){require(mc.player.distanceTo(vehicle)<4,"Actual attack reach fixture required");mc.gameMode.attack(mc.player,vehicle);mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);step=2;waitUntil=ticks+20;return;}
            completed(mc);return;
        }
        if(kind.equals("vehicle_watch")){
            if(step==0){step=1;loadStarted=mc.level.getGameTime();}
            var sample=new CompoundTag();sample.putUUID("UUID",vehicle.getUUID());sample.putLong("gameTime",mc.level.getGameTime());sample.putDouble("y",vehicle.getY());vehicleMotion.add(sample);
            if(mc.level.getGameTime()-loadStarted<85)return;
            capture(mc,"vehicle-lift-finished");completed(mc);return;
        }
        if(kind.equals("vehicle_reload")){
            if(step==0){vehicleReload=mc.reloadResourcePacks();step=1;waitUntil=ticks+20;return;}
            if(!vehicleReload.isDone())return;vehicleReload.join();vehicleReload=null;completed(mc);return;
        }
        if(kind.equals("vehicle_profile")){
            require(Set.of("vanilla","cinematic").contains(fields[0]),"Bounded graphics profile required");
            if(step==0){if(vehicleProfile==null)vehicleProfile=ClientConfig.PROFILE.get();ClientConfig.PROFILE.set(fields[0].equals("vanilla")?ClientConfig.Profile.VANILLA:ClientConfig.Profile.CINEMATIC);step=1;waitUntil=ticks+30;return;}
        }else{
            require(kind.equals("vehicle_snapshot")&&fields.length==2,"Bounded vehicle snapshot required");
            if(step==0){step=1;waitUntil=ticks+30;return;}
        }
        // Inspect only after the actual dispatcher has rendered this same tracked entity.
        var renderer=mc.getEntityRenderDispatcher().getRenderer(vehicle);require(renderer instanceof SpeederRenderer,"Actual production vehicle renderer required");
        var cache=SpeederRenderer.class.getDeclaredField("layouts");cache.setAccessible(true);Object layout=((Map<?,?>)cache.get(renderer)).get(vehicle);
        if(layout==null){waitUntil=ticks+10;return;}
        Object plan=vehicle.visualPlan().orElseThrow();require(recordValue(layout,"plan")==plan,"Renderer layout must use the current native visual plan");
        var oldDesign=vehicleDesigns.get(vehicle.getUUID());boolean changed=oldDesign!=null&&!oldDesign.equals(vehicle.design().tag());
        boolean rendererChanged=oldDesign!=null&&vehicleCachedRenderers.get(vehicle.getUUID())!=renderer;
        if(oldDesign!=null){
            require((vehicleCachedPlans.get(vehicle.getUUID())!=plan)==changed,"Native visual plan cache must invalidate exactly when the design changes");
            require((vehicleCachedLayouts.get(vehicle.getUUID())!=layout)==(changed||rendererChanged),"Rendered layout must update for a changed design or recreated renderer");
        }
        var palette=vehicle.visualPlan().orElseThrow();var cached=new ListTag();
        for(Object module:(List<?>)recordValue(layout,"modules")){
            int index=(Integer)recordValue(module,"index");String id=(String)recordValue(module,"kind");
            int part=com.legacyoftheforce.speeder.SpeederContent.index(net.minecraft.resources.ResourceLocation.parse("legacyoftheforce:"+id));
            var powered=(net.minecraft.world.item.ItemStack)recordValue(module,"powered");var off=(net.minecraft.world.item.ItemStack)recordValue(module,"unpowered");
            require(net.minecraft.world.item.ItemStack.isSameItemSameComponents(powered,SpeederColors.module(part,palette.primary(),palette.secondary(),palette.accent(),palette.lighting(),palette.pattern(),true))
                    &&net.minecraft.world.item.ItemStack.isSameItemSameComponents(off,SpeederColors.module(part,palette.primary(),palette.secondary(),palette.accent(),palette.lighting(),palette.pattern(),false)),"Actual cached stacks must match all native paint zones and powered variants");
            var row=new CompoundTag();row.putInt("index",index);row.put("powered",powered.save(mc.level.registryAccess()));row.put("unpowered",off.save(mc.level.registryAccess()));cached.add(row);
        }
        var row=new CompoundTag();row.putString("label",fields[0]);row.putUUID("UUID",vehicle.getUUID());row.put("design",vehicle.design().tag());row.putBoolean("rendererRecreated",rendererChanged);
        row.put("cachedModules",cached);row.putBoolean("renderReady",mc.getOverlay()==null&&mc.screen==null);row.putBoolean("cacheChanged",changed);
        row.putIntArray("health",java.util.stream.IntStream.range(0,palette.modules().size()).map(vehicle::moduleHealth).toArray());row.putFloat("charge",vehicle.charge());row.putString("profile",ClientConfig.PROFILE.get().name());
        row.putDouble("x",vehicle.getX());row.putDouble("y",vehicle.getY());row.putDouble("z",vehicle.getZ());row.put("Inventory",mc.player.getInventory().save(new ListTag()));vehicleSnapshots.add(row);
        vehicleDesigns.put(vehicle.getUUID(),vehicle.design().tag());vehicleCachedPlans.put(vehicle.getUUID(),plan);vehicleCachedLayouts.put(vehicle.getUUID(),layout);vehicleCachedRenderers.put(vehicle.getUUID(),renderer);
        capture(mc,"vehicle-"+row.getString("label"));completed(mc);
    }
    private static void observeGroup(Minecraft mc){
        require(Boolean.getBoolean("lotf.validation.finalGroups"),"Explicit native group fixture flag required");
        if(step==0){step=1;waitUntil=ticks+20;return;}
        var fields=current.value().split(" ");require(fields.length==2&&fields[0].matches("[a-z0-9_]{1,24}"),"Bounded snapshot label/count required");
        int expected=Integer.parseInt(fields[1]);require(expected==0||expected==3||expected==32,"Bounded native group size required");
        var entities=new ListTag();var ids=new HashSet<UUID>();
        for(var entity:mc.level.entitiesForRendering()){
            if(!(entity instanceof net.minecraft.world.entity.Display.BlockDisplay display))continue;
            require(display.getX()>=188&&display.getX()<220&&display.getY()>=65&&display.getY()<80&&display.getZ()>=188&&display.getZ()<220,"Observed native group must stay in the fixture volume");
            require(display.blockRenderState()!=null&&ids.add(display.getUUID()),"Real render state and unique display identity required");
            var row=new CompoundTag();row.putUUID("UUID",display.getUUID());row.putDouble("x",display.getX());row.putDouble("y",display.getY());row.putDouble("z",display.getZ());
            row.put("block_state",NbtUtils.writeBlockState(display.blockRenderState().blockState()));entities.add(row);
        }
        require(entities.size()==expected,"Native client projection count differs from the declared stage");
        var sample=new CompoundTag();sample.putString("label",fields[0]);sample.putLong("gameTime",mc.level.getGameTime());sample.put("displays",entities);
        sample.put("settled",groupWorld(mc,false));sample.put("sources32",groupWorld(mc,true));
        groupSnapshots.add(sample);capture(mc,"groups-"+fields[0]);completed(mc);
    }
    private static void workshopSnapshot(Minecraft mc){
        require(Boolean.getBoolean("lotf.validation.finalWorkshop")&&Set.of("before","recovered").contains(current.value()),"Bounded native workshop observation required");
        if(step==0){step=1;waitUntil=ticks+20;return;}
        var row=new CompoundTag();row.putString("label",current.value());row.putUUID("owner",mc.player.getUUID());row.put("Inventory",mc.player.getInventory().save(new ListTag()));
        workshopSnapshots.add(row);capture(mc,"workshop-"+current.value());completed(mc);
    }
    private static void workshopAction(Minecraft mc){
        require(Boolean.getBoolean("lotf.validation.finalWorkshop")&&groupCutProof!=null,"Explicit armed workshop scope required");
        int button=Integer.parseInt(current.value());require(button==0||button==2||button==3,"Bounded workshop operation required");
        if(step==0){
            var pos=new BlockPos(200,65,203);require(mc.player.distanceToSqr(Vec3.atCenterOf(pos))<25,"Actual workshop must be in native reach");
            mc.gameMode.useItemOn(mc.player,net.minecraft.world.InteractionHand.MAIN_HAND,
                    new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false));
            step=1;waitUntil=ticks+16;return;
        }
        if(step==1){
            if(!(mc.screen instanceof SaberWorkshopScreen)||!(mc.player.containerMenu instanceof com.legacyoftheforce.lightsaber.SaberWorkshopMenu))return;
            step=2;waitUntil=ticks+12;return;
        }
        if(step==2){
            require(mc.screen instanceof SaberWorkshopScreen,"The real native workshop screen must remain open");
            capture(mc,"workshop-before-action");String key=button==0?"assemble":button==2?"crystal":"bond";
            clickWidget(mc.screen,button(mc.screen,"workshop.legacyoftheforce."+key));
            groupCutProof.putInt("workshopButton",button);groupCutProof.putBoolean("nativeWorkshopButtonSent",true);step=3;
        }
        // The server is paused inside the save callback. Only an observed socket loss completes this action.
    }
    private static boolean source32(BlockPos p){return p.getX()>=208&&p.getX()<212&&p.getY()>=67&&p.getY()<69&&p.getZ()>=200&&p.getZ()<204;}
    private static ListTag groupWorld(Minecraft mc,boolean sources){
        var rows=new ListTag();
        for(int x=188;x<220;x++)for(int y=65;y<80;y++)for(int z=188;z<220;z++){
            var p=new BlockPos(x,y,z);if(source32(p)!=sources)continue;
            var state=mc.level.getBlockState(p);if(!sources&&state.isAir())continue;
            var row=new CompoundTag();row.putIntArray("pos",new int[]{x,y,z});row.put("state",NbtUtils.writeBlockState(state));rows.add(row);
        }
        return rows;
    }
    private static ListTag flightDisplays(Minecraft mc){
        var rows=new ListTag();
        for(var entity:mc.level.entitiesForRendering())if(entity instanceof net.minecraft.world.entity.Display.BlockDisplay display){
            require(display.blockRenderState()!=null,"Actual native group render state required");
            var row=new CompoundTag();row.putUUID("UUID",display.getUUID());row.putDouble("x",display.getX());row.putDouble("y",display.getY());row.putDouble("z",display.getZ());
            row.put("block_state",NbtUtils.writeBlockState(display.blockRenderState().blockState()));rows.add(row);
        }
        return rows;
    }
    private static void observeGroupFlight(Minecraft mc){
        require(Boolean.getBoolean("lotf.validation.finalGroups"),"Explicit native group fixture flag required");
        int role=Integer.parseInt(current.value());require(role==0||role==1,"Bounded group flight role required");
        if(step==0){
            var initial=flightDisplays(mc);require(initial.size()==3,"Both clients must see the regrabbed group before projection");
            flightIds=new HashSet<>();for(var tag:initial)require(flightIds.add(((CompoundTag)tag).getUUID("UUID")),"Three distinct initial flight UUIDs required");
            groupFlight=new CompoundTag();groupFlight.putInt("role",role);groupFlight.put("initial",initial);groupFlight.put("samples",new ListTag());
            groupFlights.add(groupFlight);flightStarted=ticks;step=1;capture(mc,"groups-before-flight");
        }
        long elapsed=ticks-flightStarted;
        if(elapsed==20&&role==0){mc.getConnection().sendCommand("lotf force throw_blocks");groupFlight.putBoolean("commandSent",true);groupFlight.putLong("commandGameTime",mc.level.getGameTime());}
        var displays=flightDisplays(mc);for(var tag:displays)require(flightIds.contains(((CompoundTag)tag).getUUID("UUID")),"Projection must retain its original native identities");
        var sample=new CompoundTag();sample.putLong("elapsed",elapsed);sample.putLong("gameTime",mc.level.getGameTime());sample.put("displays",displays);
        groupFlight.getList("samples",Tag.TAG_COMPOUND).add(sample);
        if(elapsed<140)return;
        require(displays.isEmpty(),"Native projection must end within its bounded flight window");capture(mc,"groups-after-flight");completed(mc);
    }
    private static void observeLoad(Minecraft mc){
        require(Boolean.getBoolean("lotf.validation.finalLoad"),"Explicit native load fixture flag required");
        int role=Integer.parseInt(current.value());require(role==0||role==1,"Bounded load role required");
        if(step==0){loadStarted=ticks+40;loadIds=null;step=1;waitUntil=loadStarted;return;}
        var displays=new ArrayList<net.minecraft.world.entity.Display.BlockDisplay>();
        for(var entity:mc.level.entitiesForRendering())if(entity instanceof net.minecraft.world.entity.Display.BlockDisplay display)displays.add(display);
        require(displays.size()==32,"Each native client must continuously see32 real block displays");
        var ids=new TreeSet<UUID>();double x=0,y=0,z=0;
        for(var display:displays){require(display.blockRenderState()!=null&&display.blockRenderState().blockState().is(net.minecraft.world.level.block.Blocks.DIRT),"Every observed projection must render actual dirt");ids.add(display.getUUID());x+=display.getX();y+=display.getY();z+=display.getZ();}
        if(loadIds==null)loadIds=Set.copyOf(ids);else require(loadIds.equals(ids),"The32 native display identities must remain stable");
        long elapsed=ticks-loadStarted;
        if(elapsed%20==0){
            var sample=new CompoundTag();sample.putLong("clientTick",ticks);sample.putLong("elapsedTicks",elapsed);sample.putLong("gameTime",mc.level.getGameTime());sample.putInt("fps",mc.getFps());sample.putInt("count",displays.size());
            sample.putDouble("centerX",x/32);sample.putDouble("centerY",y/32);sample.putDouble("centerZ",z/32);
            if(loadSamples.isEmpty()){var values=new ListTag();for(var id:ids){var raw=new CompoundTag();raw.putUUID("id",id);values.add(raw);}sample.put("ids",values);}
            loadSamples.add(sample);
            if(role==0)NativeWalkingDriver.face(mc,new Vec3(200.5+Math.sin(elapsed*.01)*1.2,68,207));else NativeWalkingDriver.face(mc,new Vec3(x/32+.5,y/32+.5,z/32+.5));
            if(elapsed==0||elapsed==600)capture(mc,"load-"+elapsed);
        }
        if(elapsed>=1280){capture(mc,"load-complete");completed(mc);}
    }
    private static void learnShield(Minecraft mc) {
        // Closing the server menu removes SkillScreen; acknowledge before requiring that screen again.
        if(step==4){completed(mc);return;}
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
            capture(mc,"tree-shield");pointsBefore=menu.points();pointCost=menu.cost(index);click(screen,node);step=3;waitUntil=ticks+12;return;
        }
        if(step==3) {
            if(menu.state(index)!=3)return;
            require(menu.points()==pointsBefore-pointCost,"Learning must consume the projected real skill point cost");
            capture(mc,"tree-learned");var row=new CompoundTag();row.putInt("index",index);row.putBoolean("paged",paged);
            row.putInt("pointsBefore",pointsBefore);row.putInt("pointsAfter",menu.points());row.putInt("pointCost",pointCost);row.putInt("state",menu.state(index));actions.add(row);
            mc.player.closeContainer();step=4;waitUntil=ticks+12;return;
        }
        completed(mc);
    }
    private static void click(SkillScreen screen,Button button) {
        clickWidget(screen,button);
    }
    private static void clickWidget(net.minecraft.client.gui.screens.Screen screen,Button button) {
        require(button.visible&&button.active,"Widget must be visible and active");
        double x=button.getX()+button.getWidth()/2d,y=button.getY()+button.getHeight()/2d;
        if(screen instanceof ResponsiveContainerScreen<?> responsive){x*=responsive.layoutScale();y*=responsive.layoutScale();}
        require(screen.mouseClicked(x,y,0),"Native screen must accept the widget click");
        screen.mouseReleased(x,y,0);
    }
    private static Button button(net.minecraft.client.gui.screens.Screen screen,String key) {
        String label=Component.translatable(key).getString();
        return screen.children().stream().filter(child->child instanceof Button).map(child->(Button)child)
                .filter(value->value.visible&&value.active&&value.getMessage().getString().equals(label)).findFirst().orElseThrow();
    }
    private static void garage(Minecraft mc) {
        if(step==0){
            var coordinates=current.value().split(" ");require(coordinates.length==3,"Garage block coordinates required");
            var pos=new net.minecraft.core.BlockPos(Integer.parseInt(coordinates[0]),Integer.parseInt(coordinates[1]),Integer.parseInt(coordinates[2]));
            require(mc.player.distanceToSqr(Vec3.atCenterOf(pos))<25,"Fixture garage must be in native reach");
            mc.gameMode.useItemOn(mc.player,net.minecraft.world.InteractionHand.MAIN_HAND,
                    new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(pos),net.minecraft.core.Direction.UP,pos,false));
            step=1;waitUntil=ticks+16;return;
        }
        if(step==1){
            if(!(mc.screen instanceof SpeederGarageScreen screen))return;
            var library=button(screen,"library.legacyoftheforce.open");var preview=button(screen,"preview.legacyoftheforce.open");
            require(library.getX()+library.getWidth()<=preview.getX()||preview.getX()+preview.getWidth()<=library.getX()
                    ||library.getY()+library.getHeight()<=preview.getY()||preview.getY()+preview.getHeight()<=library.getY(),"Plans and Preview hitboxes must not overlap");
            capture(mc,"garage-controls");clickWidget(screen,preview);step=2;waitUntil=ticks+12;return;
        }
        if(step==2){
            require(mc.screen instanceof SpeederGarageScreen screen&&screen.previewOpen(),"Mouse must open the real 3D preview");
            capture(mc,"garage-preview");clickWidget(mc.screen,button(mc.screen,"preview.legacyoftheforce.back"));step=3;waitUntil=ticks+12;return;
        }
        if(step==3){
            require(mc.screen instanceof SpeederGarageScreen screen&&!screen.previewOpen(),"Mouse must return to the same garage menu");
            clickWidget(mc.screen,button(mc.screen,"library.legacyoftheforce.open"));step=4;waitUntil=ticks+24;return;
        }
        if(step==4){
            require(mc.screen==null&&mc.player.containerMenu==mc.player.inventoryMenu,"Plans must close the garage through the real server action");
            completed(mc);
        }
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
        mc.getConnection().sendCommand("lotf_final_ack "+row.getLong("sequence"));
    }
    private static CompoundTag clientProof(Minecraft mc) {
        var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putLong("pid",ProcessHandle.current().pid());proof.putUUID("owner",mc.player.getUUID());
        proof.putBoolean("passed",true);proof.putString("server",mc.getCurrentServer().ip);proof.put("actions",actions);proof.put("messages",messages);proof.put("frames",frames);
        proof.putString("language",mc.getLanguageManager().getSelected());proof.putInt("guiWidth",mc.getWindow().getGuiScaledWidth());proof.putInt("guiHeight",mc.getWindow().getGuiScaledHeight());
        proof.putBoolean("forcedSmallGui",smallGuiApplied);
        proof.put("Inventory",mc.player.getInventory().save(new ListTag()));proof.putString("dimension",mc.level.dimension().location().toString());
        if(Boolean.getBoolean("lotf.validation.finalLoad"))proof.put("loadSamples",loadSamples);
        if(Boolean.getBoolean("lotf.validation.finalGroups")){proof.put("groupSnapshots",groupSnapshots);proof.put("groupFlights",groupFlights);}
        if(Boolean.getBoolean("lotf.validation.finalWorkshop"))proof.put("workshopSnapshots",workshopSnapshots);
        if(Boolean.getBoolean("lotf.validation.finalVehicle")){proof.put("vehicleSnapshots",vehicleSnapshots);proof.put("vehicleMotion",vehicleMotion);proof.put("vehicleWaits",vehicleWaits);
            proof.putString("currentAction",current==null?"":current.kind());proof.putInt("currentStep",step);proof.putString("screen",mc.screen==null?"world":mc.screen.getClass().getSimpleName());}
        if(Boolean.getBoolean("lotf.validation.finalSystems"))proof.put("systemsFiles",systemsFiles);
        return proof;
    }
    private static void finish(Minecraft mc)throws Exception {
        if(vehicleProfile!=null)ClientConfig.PROFILE.set(vehicleProfile);
        var proof=clientProof(mc);
        AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/final-runtime-client.nbt"),proof,2*1024*1024);
        LegacyOfTheForce.LOGGER.info("FINAL_NATIVE_CLIENT_PASS");finished=true;mc.stop();
    }
    private static void fail(Minecraft mc,Exception failure) {
        mc.options.keyUp.setDown(false);
        mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keyShift.setDown(false);
        if(vehicleDriveCamera!=null)mc.options.setCameraType(vehicleDriveCamera);
        if(vehicleProfile!=null)ClientConfig.PROFILE.set(vehicleProfile);
        if(galleryProfile!=null)ClientConfig.PROFILE.set(galleryProfile);
        failed=true;LegacyOfTheForce.LOGGER.error("FINAL_NATIVE_CLIENT_FAILED",failure);
        try {
            var proof=mc.player!=null&&mc.level!=null&&mc.getCurrentServer()!=null?clientProof(mc):new CompoundTag();proof.putInt("schemaVersion",1);proof.putBoolean("passed",false);proof.putLong("pid",ProcessHandle.current().pid());
            proof.putString("error",failure.toString());proof.put("actions",actions);proof.put("messages",messages);proof.put("frames",frames);
            if(Boolean.getBoolean("lotf.validation.finalSystems"))proof.put("systemsFiles",systemsFiles);
            if(mc.player!=null){proof.putUUID("owner",mc.player.getUUID());proof.put("Inventory",mc.player.getInventory().save(new ListTag()));}
            AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/final-runtime-client-failed.nbt"),proof,2*1024*1024);
        }catch(Exception evidenceFailure){LegacyOfTheForce.LOGGER.error("FINAL_NATIVE_CLIENT_FAILURE_PROOF_UNAVAILABLE",evidenceFailure);}
        if(active)mc.stop();
    }
}
