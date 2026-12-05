package com.legacyoftheforce.lightsaber;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.api.*;
import com.legacyoftheforce.core.operation.*;
import com.legacyoftheforce.content.PlanetaryMaterials;
import com.legacyoftheforce.rpg.*;
import com.mojang.brigadier.arguments.LongArgumentType;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.*;
import java.util.function.BooleanSupplier;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.*;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Finite advanced-systems campaign. Fixture history is never presented as naturally earned progression. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class FinalSystemsValidation {
    private static final Map<MinecraftServer,Session> SESSIONS=new IdentityHashMap<>();
    private static final BlockPos STATION=new BlockPos(201,65,199);
    private static final List<String> POWERS=List.of("sense","speed","reflexes","freeze","levitate","throw","wave","protect","heal","support","fear","dominate","choke","drain","lightning","chain_lightning");
    @FunctionalInterface private interface Work {void run()throws Exception;}
    private record Step(String name,boolean independent,Work enter,BooleanSupplier ready,Work verify){}
    private static final class Session {
        final MinecraftServer server;final Path root;final boolean recovery;final long started;
        final List<ServerPlayer> actors=new ArrayList<>();final List<Mob> targets=new ArrayList<>();final List<Step> steps=new ArrayList<>();
        final Map<Long,UUID> pending=new LinkedHashMap<>();final ListTag cases=new ListTag();final CompoundTag proof=new CompoundTag();
        CompoundTag old,current;ListTag hits;long sequence,entered,commandTick;int index,role,commands;String power;boolean begun,finished,anyFailure,injected;
        UUID darkCrystal,handoff;double minimumEndurance,maxRise,maxTravel,minMobSpeed;
        Session(MinecraftServer server,Path root,boolean recovery){this.server=server;this.root=root;this.recovery=recovery;started=now();}
        long now(){return server.overworld().getGameTime();}
        ServerPlayer actor(){return actors.get(role);}
        void action(int role,String kind,String value){long id=++sequence;pending.put(id,actors.get(role).getUUID());actors.get(role).sendSystemMessage(Component.literal("LOTF_FINAL_ACTION "+id+" "+kind+" "+value));}
        void both(String kind,String value){for(int role=0;role<2;role++)action(role,kind,value);}
    }
    private static boolean enabled(){return Boolean.getBoolean("lotf.validation.finalSystems");}
    private static void require(boolean value,String reason){if(!value)throw new IllegalStateException(reason);}
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){
        if(!enabled())return;
        event.getDispatcher().register(Commands.literal("lotf_final_ack").then(Commands.argument("sequence",LongArgumentType.longArg(1,10000)).executes(ctx->{
            var actor=ctx.getSource().getPlayerOrException();var s=SESSIONS.get(actor.server);long id=LongArgumentType.getLong(ctx,"sequence");
            if(s==null||!actor.getUUID().equals(s.pending.get(id)))return 0;s.pending.remove(id);return 1;
        })));
        event.getDispatcher().register(Commands.literal("lotf_systems_strike").executes(ctx->{
            var actor=ctx.getSource().getPlayerOrException();var s=SESSIONS.get(actor.server);
            if(s==null||s.finished||s.current==null||!s.current.getString("name").equals("counter")||actor!=s.actor()||s.injected)return 0;
            s.injected=true;s.current.putBoolean("injectedCounterStrike",true);actor.hurt(actor.damageSources().mobAttack(s.targets.getFirst()),4);return 1;
        }));
    }
    @SubscribeEvent public static void start(ServerStartedEvent event)throws Exception{
        if(!enabled())return;var server=event.getServer();var root=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        require(server.isDedicatedServer()&&server.getPort()==25589&&root.getParent().getFileName().toString().startsWith("run-final-")&&!Boolean.getBoolean("lotf.validation.finalCampaign"),"Exclusive isolated systems scope required");
        boolean recovery=!System.getProperty("lotf.validation.systemsRecoveryFrom","").isEmpty();var s=new Session(server,root,recovery);
        if(recovery){s.old=AtomicNbtFile.read(root.resolve("validation/final-systems-server.nbt"),4*1024*1024);require(s.old.getBoolean("passed"),"Successful original scope required");}
        require(!Files.exists(root.resolve("validation/"+(recovery?"final-systems-recovery.nbt":"final-systems-server.nbt"))),"Preserve previous proof");
        server.overworld().getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);server.overworld().getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false,server);server.overworld().setDayTime(6000);
        s.proof.putInt("schemaVersion",1);s.proof.putLong("pid",ProcessHandle.current().pid());s.proof.putBoolean("recovery",recovery);s.proof.putString("source",System.getProperty("lotf.validation.source",""));
        s.proof.putString("scope","two_native_sockets_declared_levels_knowledge_history_targets_injuries_materials_real_power_inputs_teaching_combat_and_rituals");SESSIONS.put(server,s);
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){SESSIONS.remove(event.getServer());}
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        var s=SESSIONS.get(event.getServer());if(s==null||s.finished)return;
        try{
            require(s.now()-s.started<18000,"Finite systems campaign deadline exceeded");
            if(s.actors.isEmpty()){
                if(!PlayerInventoryHooks.ready(s.server.getPlayerList().getPlayerByName("FinalOne"))||!PlayerInventoryHooks.ready(s.server.getPlayerList().getPlayerByName("FinalTwo")))return;
                bind(s);if(s.recovery)recover(s);else initialize(s);return;
            }
            require(s.actors.stream().allMatch(a->a.isAlive()&&!a.hasDisconnected()),"Original native clients must remain alive and connected");
            if(!s.actors.stream().allMatch(PlayerInventoryHooks::ready))return;
            if(s.current!=null){
                s.minimumEndurance=Math.min(s.minimumEndurance,s.actor().getData(SaberContent.ENDURANCE).energy());
                if(s.current.contains("startX"))s.maxTravel=Math.max(s.maxTravel,s.actor().position().distanceTo(new Vec3(s.current.getDouble("startX"),65,s.current.getDouble("startZ"))));
                if(!s.targets.isEmpty())s.maxRise=Math.max(s.maxRise,s.targets.getFirst().getY()-65);
                if(!s.targets.isEmpty()&&s.targets.getFirst().hasEffect(MobEffects.MOVEMENT_SLOWDOWN))s.current.putBoolean("sawSlowness",true);
                if(s.commands>0&&s.current.contains("movementAttributeBefore"))s.minMobSpeed=Math.min(s.minMobSpeed,s.targets.getFirst().getAttributeValue(Attributes.MOVEMENT_SPEED));
                if(s.commands>0&&s.power!=null&&Set.of("protect","reflexes").contains(s.power)&&!s.injected&&s.now()-s.commandTick>=10){
                    s.injected=true;s.current.putBoolean("injectedResistanceStrike",true);s.current.putFloat("healthBeforeStrike",s.actor().getHealth());
                    s.actor().hurt(s.actor().damageSources().mobAttack(s.targets.getFirst()),4);s.current.putFloat("healthAfterStrike",s.actor().getHealth());
                }
            }
            if(s.index==s.steps.size()){finish(s);return;}var step=s.steps.get(s.index);
            if(!s.begun){s.begun=true;s.entered=s.now();s.current=new CompoundTag();s.current.putString("name",step.name());s.hits=new ListTag();s.commands=0;s.power=null;s.injected=false;s.maxRise=s.maxTravel=0;s.minMobSpeed=Double.MAX_VALUE;
                LegacyOfTheForce.LOGGER.info("FINAL_SYSTEMS_STEP {}",step.name());step.enter().run();return;}
            require(s.now()-s.entered<1600,"Systems step deadline exceeded: "+step.name());if(!s.pending.isEmpty()||!step.ready().getAsBoolean())return;
            try{step.verify().run();s.current.putBoolean("passed",true);}
            catch(Exception failure){if(!step.independent())throw failure;s.anyFailure=true;s.current.putBoolean("passed",false);s.current.putString("error",failure.toString());LegacyOfTheForce.LOGGER.error("FINAL_SYSTEMS_CASE_FAILED {}",step.name(),failure);}
            s.current.put("hits",s.hits);s.current.putInt("commands",s.commands);s.current.putDouble("minimumEndurance",s.minimumEndurance);s.current.putDouble("maxTravel",s.maxTravel);s.current.putDouble("maxRise",s.maxRise);if(s.minMobSpeed!=Double.MAX_VALUE)s.current.putDouble("minimumMobSpeed",s.minMobSpeed);s.cases.add(s.current);s.index++;s.begun=false;s.current=null;
        }catch(Exception failure){fail(s,failure);}
    }
    private static void bind(Session s){
        require(s.server.getPlayerCount()==2,"Exactly two native clients required");var sockets=new ListTag();
        for(var name:List.of("FinalOne","FinalTwo")){
            var actor=s.server.getPlayerList().getPlayerByName(name);var connection=actor.connection.getConnection();
            require(!connection.isMemoryConnection()&&connection.getRemoteAddress() instanceof InetSocketAddress a&&a.getAddress().isLoopbackAddress()&&!s.server.getPlayerList().isOp(actor.getGameProfile())&&actor.gameMode.getGameModeForPlayer()==GameType.SURVIVAL,"Native non-OP survival socket required");
            s.actors.add(actor);var row=new CompoundTag();row.putUUID("owner",actor.getUUID());row.putString("remote",connection.getRemoteAddress().toString());row.putBoolean("memory",false);row.putBoolean("operator",false);sockets.add(row);
        }
        require(!sockets.getCompound(0).getString("remote").equals(sockets.getCompound(1).getString("remote")),"Distinct native sockets required");s.proof.put("sockets",sockets);
    }
    private static KyberData history(int level,long points,long tick){
        var tag=KyberBond.awaken(KyberItem.freshBlue(),tick).tag();tag.putInt("bondLevel",level);tag.putLong("bondProgress",points);
        var practice=tag.getCompound("bondPractice");practice.putLong("nextAction",0);practice.putString("specialization",level==3?"defense":"none");
        var activities=new ListTag();for(var kind:List.of("COMBAT","FORCE","SANCTUARY","BOSS"))activities.add(StringTag.valueOf(kind));practice.put("activities",activities);
        var result=new KyberData(tag);require(result.state().isPresent(),"Supported declared crystal history required");return result;
    }
    private static ItemStack saber(KyberData crystal){var stack=new ItemStack(SaberContent.SABER.get());stack.set(SaberContent.ASSEMBLY.get(),SaberData.create(UUID.randomUUID(),SaberContent.plan(0)).withCrystal(crystal).withActive(true));return stack;}
    private static void profile(ServerPlayer actor,int level){
        var progress=actor.getData(ProgressAttachments.PLAYER_PROGRESS);var tag=progress.serializeNBT(actor.registryAccess());tag.putInt("level",level);tag.putInt("skillPoints",level-1);progress.deserializeNBT(actor.registryAccess(),tag);ProgressEvents.sync(actor);
    }
    private static void initialize(Session s)throws Exception{
        var world=s.server.overworld();for(int x=188;x<=220;x++)for(int z=188;z<=220;z++){
            var at=new BlockPos(x,64,z);world.getChunkAt(at);world.setBlockAndUpdate(at,Blocks.BEDROCK.defaultBlockState());for(int y=1;y<=8;y++)world.setBlockAndUpdate(at.above(y),Blocks.AIR.defaultBlockState());
        }
        world.setBlockAndUpdate(STATION,SaberContent.WORKSHOP.get().defaultBlockState());var team=s.server.getScoreboard().addPlayerTeam("lotf_systems");team.setAllowFriendlyFire(false);
        var initial=new ListTag();
        for(int role=0;role<2;role++){
            var actor=s.actors.get(role);require(actor.getInventory().isEmpty(),"Fresh input fixture required");s.server.getScoreboard().addPlayerToTeam(actor.getScoreboardName(),team);
            var progress=actor.getData(ProgressAttachments.PLAYER_PROGRESS);var tag=progress.serializeNBT(actor.registryAccess());tag.putInt("level",100);tag.putInt("skillPoints",99);tag.putInt("alignmentTenths",role==0?-800:800);tag.putDouble("maxForceEnergy",1000);tag.putDouble("forceEnergy",1000);progress.deserializeNBT(actor.registryAccess(),tag);
            for(var def:PowerCatalog.all())actor.getData(ProgressAttachments.LEARNED_POWERS).learn(def.id());
            var crystal=history(role==0?3:2,role==0?179:90,s.now());if(role==0)s.darkCrystal=crystal.state().orElseThrow().id();actor.getInventory().setItem(0,saber(crystal));
            actor.getInventory().setItem(40,saber(KyberBond.awaken(KyberItem.freshBlue(),s.now())));
            int slot=1;for(var form:List.of("precision","ward","momentum","twin"))actor.getInventory().setItem(slot++,SaberContent.holocron(form));
            actor.getInventory().setItem(5,new ItemStack(PlanetaryMaterials.item("mustafar_slag"),SaberConfig.CORRUPT_REAGENT.get()+1));actor.getInventory().setItem(6,new ItemStack(Items.BLAZE_POWDER,SaberConfig.CORRUPT_BLAZE.get()+1));
            actor.getInventory().setItem(7,new ItemStack(PlanetaryMaterials.item("jedha_relic_dust"),SaberConfig.PURIFY_REAGENT.get()+1));actor.getInventory().setItem(8,new ItemStack(Items.AMETHYST_SHARD,SaberConfig.PURIFY_AMETHYST.get()+1));
            actor.getInventory().setItem(9,new ItemStack(PlanetaryMaterials.item("dagobah_essence"),SaberConfig.FOCUS_REAGENT.get()+1));actor.getInventory().setChanged();initial.add(new VerifiedPlayerSaveBarrier().persist(actor));ProgressEvents.sync(actor);
        }
        s.proof.put("initialPlayers",initial);s.proof.putUUID("darkCrystal",s.darkCrystal);frame(s);
        power(s,"blocked-lightning-level","lightning",0,54,false);power(s,"blocked-chain-level","chain_lightning",0,79,false);power(s,"blocked-lightning-side","lightning",1,100,false);
        for(var key:POWERS){var def=PowerCatalog.get("legacyoftheforce:"+key).orElseThrow();power(s,key,key,def.branch().equals("light")?1:0,100,true);}
        for(int role=0;role<2;role++)for(int i=0;i<4;i++)teach(s,role,i+1,SaberForm.values()[i+1]);
        for(var form:List.of(SaberForm.PRECISION,SaberForm.WARD,SaberForm.MOMENTUM,SaberForm.TWIN,SaberForm.BASIC))form(s,form);
        for(var style:List.of("defensive","balanced","aggressive"))attack(s,"style-"+style,"style "+style,"attack");
        form(s,SaberForm.TWIN);attack(s,"second-lame",null,"offhand");form(s,SaberForm.BASIC);attack(s,"counter","style balanced","counter");
        for(var direction:List.of("back","left","right"))dodge(s,direction,false);dodge(s,"back",true);
        ritual(s,"corrupt",0,"corrupt",true);ritual(s,"wrong-purify",0,"purify",false);ritual(s,"wrong-corrupt",1,"corrupt",false);
        handoff(s,0,1);ritual(s,"purify",1,"purify",true);handoff(s,1,0);ritual(s,"focus",1,"focus",true);
        snapshot(s,"final");
    }
    private static void frame(Session s){for(int role=0;role<2;role++){var a=s.actors.get(role);a.teleportTo(s.server.overworld(),200.5+3*role,65,200.5,Set.of(),0,0);a.setDeltaMovement(Vec3.ZERO);a.resetFallDistance();}}
    private static void clearTargets(Session s){for(var mob:s.targets)mob.discard();s.targets.clear();}
    private static void targetFixture(Session s,int role,double distance,int count){
        clearTargets(s);frame(s);s.role=role;for(var actor:s.actors){profile(actor,100);actor.removeAllEffects();actor.setAbsorptionAmount(0);actor.setHealth(20);actor.invulnerableTime=0;}
        for(int i=0;i<count;i++){
            var mob=EntityType.HUSK.create(s.server.overworld());require(mob!=null,"Native husk fixture required");mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);mob.setHealth(200);mob.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);mob.setPersistenceRequired();
            mob.setPos(s.actor().getX()+(i==0?0:i==1?1.5:i==2?-1.5:3),65,s.actor().getZ()+distance);mob.setTarget(s.actor());require(s.server.overworld().addFreshEntity(mob),"Native AI fixture publication required");s.targets.add(mob);
        }
        s.current.putDouble("startX",s.actor().getX());s.current.putDouble("startZ",s.actor().getZ());s.minimumEndurance=s.actor().getData(SaberContent.ENDURANCE).energy();
    }
    private static CompoundTag actorState(ServerPlayer actor){
        var row=NativeOwnedItems.capture(actor);row.putUUID("owner",actor.getUUID());row.putFloat("health",actor.getHealth());row.putFloat("absorption",actor.getAbsorptionAmount());
        row.putDouble("energy",actor.getData(ProgressAttachments.PLAYER_PROGRESS).snapshot().forceEnergy());row.putInt("level",actor.getData(ProgressAttachments.PLAYER_PROGRESS).snapshot().level());row.putDouble("endurance",actor.getData(SaberContent.ENDURANCE).energy());
        row.put("discipline",actor.getData(SaberContent.DISCIPLINE).serializeNBT(actor.registryAccess()));row.putString("form",SaberForms.active(actor).form().key());row.putString("style",actor.getData(SaberContent.ENDURANCE).style().name());row.putDouble("attackDamage",actor.getAttributeValue(Attributes.ATTACK_DAMAGE));
        var stats=SaberCombat.profile(actor.getMainHandItem());if(stats.isPresent())row.putDouble("expectedAttackDamage",Math.clamp(stats.get().damage()*SaberForms.active(actor).damage()*actor.getData(SaberContent.ENDURANCE).style().damage(),1,SaberConfig.MELEE_DAMAGE_CAP.get()));
        row.putBoolean("speed",actor.hasEffect(MobEffects.MOVEMENT_SPEED));row.putBoolean("resistance",actor.hasEffect(MobEffects.DAMAGE_RESISTANCE));return row;
    }
    private static ListTag targets(Session s){var rows=new ListTag();for(var mob:s.targets){var row=new CompoundTag();row.putUUID("UUID",mob.getUUID());row.putFloat("health",mob.getHealth());row.putDouble("x",mob.getX());row.putDouble("y",mob.getY());row.putDouble("z",mob.getZ());row.putBoolean("noAI",mob.isNoAi());row.putBoolean("glowing",mob.hasEffect(MobEffects.GLOWING));row.putBoolean("slow",mob.hasEffect(MobEffects.MOVEMENT_SLOWDOWN));row.putBoolean("weak",mob.hasEffect(MobEffects.WEAKNESS));rows.add(row);}return rows;}
    private static void power(Session s,String label,String key,int role,int level,boolean accepted){
        s.steps.add(new Step(label,true,()->{
            targetFixture(s,role,4.5,4);profile(s.actor(),level);s.power=key;
            if(key.equals("heal")||key.equals("drain"))s.actor().setHealth(12);
            s.current.putString("power",key);s.current.putInt("role",role);s.current.putBoolean("expectedAccepted",accepted);s.current.put("before",actorState(s.actor()));s.current.put("beforeTargets",targets(s));
            int wait=key.equals("levitate")?70:Set.of("lightning","chain_lightning","drain","choke").contains(key)?PowerCatalog.get("legacyoftheforce:"+key).orElseThrow().duration()+20:40;
            String value=label+" "+key+" "+s.targets.getFirst().getUUID()+" "+wait+" "+s.actor().getUUID();s.action(role,"systems_cast",value);s.action(1-role,"systems_watch",value);
        },()->!s.actor().getData(ProgressAttachments.PLAYER_PROGRESS).isChanneling(),()->{
            var after=actorState(s.actor());s.current.put("after",after);s.current.put("afterTargets",targets(s));s.current.putFloat("allyAbsorption",s.actors.get(1-role).getAbsorptionAmount());
            require(s.commands==1,"Exactly one actual native power command required");double before=s.current.getCompound("before").getDouble("energy"),energy=after.getDouble("energy");
            if(!accepted){require(before==energy&&s.targets.stream().allMatch(m->m.getHealth()==200),"Locked power must preserve energy and target health");return;}
            require(energy<before,"Actual power debit required: "+key);var primary=s.targets.getFirst();
            switch(key){
                case "sense"->{require(s.targets.stream().allMatch(m->m.hasEffect(MobEffects.GLOWING)),"Native perception effect required");boolean legendary=s.actor().getMainHandItem().get(SaberContent.ASSEMBLY.get()).crystal().orElseThrow().state().orElseThrow().bondLevel()==4;s.current.putBoolean("legendaryFromDeclaredHistory",legendary);require(legendary,"A paid actual use must complete the declared 3/179 history");}
                case "speed"->require(s.actor().hasEffect(MobEffects.MOVEMENT_SPEED)&&s.maxTravel>=3,"Native speed effect and travel required");
                case "reflexes","protect"->require(s.actor().hasEffect(MobEffects.DAMAGE_RESISTANCE)&&s.injected&&s.current.getFloat("healthBeforeStrike")-s.current.getFloat("healthAfterStrike")<4,"Actual resistance must reduce the declared strike");
                case "heal","drain"->require(s.actor().getHealth()>12&&s.actor().getHealth()<=20,"Actual bounded healing required");
                case "support"->require(s.actor().getAbsorptionAmount()>0&&s.actors.get(1-role).getAbsorptionAmount()>0,"Actual ally absorption required");
                case "freeze","dominate","choke"->require(s.current.getBoolean("sawSlowness")&&s.minMobSpeed<s.current.getDouble("movementAttributeBefore"),"Actual control must reduce the native movement attribute before expiration");
                case "levitate"->require(s.maxRise>=.8,"Native mob suspension must rise");
                case "throw","wave","fear"->require(primary.position().distanceTo(new Vec3(s.current.getList("beforeTargets",Tag.TAG_COMPOUND).getCompound(0).getDouble("x"),65,s.current.getList("beforeTargets",Tag.TAG_COMPOUND).getCompound(0).getDouble("z")))>.15,"Actual native mob displacement required");
                case "lightning","chain_lightning"->require(primary.getHealth()<200&&!s.hits.isEmpty(),"Actual attributed channel damage required");
            }
            if(key.equals("chain_lightning")){
                var pulses=new HashMap<Long,Set<UUID>>();
                for(var raw:s.hits){var hit=(CompoundTag)raw;pulses.computeIfAbsent(hit.getLong("tick"),ignored->new HashSet<>()).add(hit.getUUID("target"));}
                int cap=com.legacyoftheforce.force.ForceConfig.CHAIN_TARGETS.get();
                require(!pulses.isEmpty()&&pulses.values().stream().allMatch(targets->targets.size()<=cap)
                        &&pulses.values().stream().anyMatch(targets->targets.size()==cap),"Each actual chain pulse must respect and exercise the configured target cap; secondary targets may change between pulses");
            }
        }));
    }
    private static void nativeDisciplineProof(Session s,ServerPlayer actor)throws Exception{
        var raw=new VerifiedPlayerSaveBarrier().read(actor);require(NativeOwnedItems.read(raw).equals(NativeOwnedItems.capture(actor))&&raw.getCompound("neoforge:attachments").getCompound("legacyoftheforce:saber_discipline").equals(actor.getData(SaberContent.DISCIPLINE).serializeNBT(actor.registryAccess())),"Producer must already have persisted objects and discipline before the observer writes anything");s.current.put("producerNative",raw);
    }
    private static void teach(Session s,int role,int slot,SaberForm form){s.steps.add(new Step("teach-"+role+"-"+form.key(),false,()->{
        clearTargets(s);frame(s);s.role=role;s.current.put("before",actorState(s.actor()));s.action(role,"systems_use",slot+" teach-"+role+"-"+form.key());
    },()->true,()->{require(s.actor().getData(SaberContent.DISCIPLINE).knows(form)&&s.actor().getInventory().getItem(slot).isEmpty(),"One physical holocron must be consumed to teach the form");nativeDisciplineProof(s,s.actor());s.current.put("after",actorState(s.actor()));}));}
    private static void form(Session s,SaberForm form){s.steps.add(new Step("form-"+form.key()+"-"+s.steps.size(),false,()->{
        frame(s);s.role=0;s.current.put("before",actorState(s.actor()));s.action(0,"command","lotf saber form "+form.key());
    },()->s.now()-s.entered>=90,()->{require(s.actor().getData(SaberContent.DISCIPLINE).selected()==form&&SaberForms.active(s.actor()).form()==form,"Actual eligible selected form required");nativeDisciplineProof(s,s.actor());var after=actorState(s.actor());require(Math.abs(after.getDouble("attackDamage")-after.getDouble("expectedAttackDamage"))<1e-6,"Selected form must change the actual native attack attribute");s.current.put("after",after);}));}
    private static void attack(Session s,String label,String prepare,String action){s.steps.add(new Step(label,false,()->{
        targetFixture(s,0,2.4,1);s.current.put("before",actorState(s.actor()));String value=label+" "+action+" "+s.targets.getFirst().getUUID()+" "+(prepare==null?"none":prepare.replace(' ','_'));s.action(0,"systems_combat",value);s.action(1,"systems_watch",label+" combat "+s.targets.getFirst().getUUID()+" 90 "+s.actor().getUUID());
    },()->true,()->{require(s.targets.getFirst().getHealth()<200&&!s.hits.isEmpty()&&s.minimumEndurance<s.current.getCompound("before").getDouble("endurance"),"Actual native paid attributed saber hit required");if(action.equals("counter"))require(s.injected&&s.commands==2&&s.hits.size()==1,"One counter hit and two native requests required");s.current.put("after",actorState(s.actor()));s.current.put("afterTargets",targets(s));}));}
    private static void dodge(Session s,String direction,boolean wall){s.steps.add(new Step("dodge-"+(wall?"wall":direction),false,()->{
        targetFixture(s,0,2.4,1);if(wall){s.server.overworld().setBlockAndUpdate(new BlockPos(200,65,199),Blocks.STONE.defaultBlockState());s.server.overworld().setBlockAndUpdate(new BlockPos(200,66,199),Blocks.STONE.defaultBlockState());}
        s.current.put("before",actorState(s.actor()));s.action(0,"systems_dodge",direction+" "+s.targets.getFirst().getUUID()+" "+(wall?"dodge-wall":"dodge-"+direction));
    },()->true,()->{if(wall){require(s.maxTravel<.05,"Blocked dodge cannot move the player");s.server.overworld().setBlockAndUpdate(new BlockPos(200,65,199),Blocks.AIR.defaultBlockState());s.server.overworld().setBlockAndUpdate(new BlockPos(200,66,199),Blocks.AIR.defaultBlockState());}
        else require(s.maxTravel>.2&&s.minimumEndurance<s.current.getCompound("before").getDouble("endurance"),"Actual paid native dodge required");s.current.put("after",actorState(s.actor()));}));}
    private static void ritual(Session s,String label,int role,String ceremony,boolean accepted){s.steps.add(new Step(label,false,()->{
        clearTargets(s);frame(s);s.role=role;s.current.put("before",actorState(s.actor()));s.current.putBoolean("expectedAccepted",accepted);if(ceremony.equals("focus"))s.action(role,"slot","0");s.action(role,"systems_ritual",ceremony+" "+label);
    },()->true,()->{
        var before=s.current.getCompound("before");var after=actorState(s.actor());s.current.put("after",after);
        if(!accepted){require(before.get("Inventory").equals(after.get("Inventory")),"Wrong-side ritual cannot consume or transform anything");return;}
        var crystal=s.actor().getMainHandItem().get(SaberContent.ASSEMBLY.get()).crystal().orElseThrow();
        require(ceremony.equals("corrupt")?crystal.tag().getString("state").equals("corrupted"):ceremony.equals("purify")?crystal.tag().getString("state").equals("purified"):KyberBond.specialization(crystal).equals("focus")&&crystal.state().orElseThrow().bondLevel()==3,"Actual ritual result required");
        require(NativeOwnedItems.read(new VerifiedPlayerSaveBarrier().read(s.actor())).equals(NativeOwnedItems.capture(s.actor())),"Ritual producer must already have saved the owned item aggregate");
    }));if(accepted)s.steps.add(new Step("ignite-"+label,false,()->{s.role=role;s.action(role,"command","lotf saber ignite main");},()->true,()->require(s.actor().getMainHandItem().get(SaberContent.ASSEMBLY.get()).active(),"Actual ritual blade reactivation required")));snapshot(s,"after-"+label);}
    private static ItemStack heldByCrystal(ServerPlayer actor,UUID crystal){for(int slot=0;slot<36;slot++)if(CrystalIdentityAccess.identified(actor.getInventory().getItem(slot)).filter(crystal::equals).isPresent())return actor.getInventory().getItem(slot);return ItemStack.EMPTY;}
    private static void handoff(Session s,int donor,int collector){
        s.steps.add(new Step("drop-"+donor+"-to-"+collector,false,()->{
            frame(s);s.role=donor;s.action(donor,"systems_drop",s.darkCrystal.toString());
        },()->s.server.overworld().getEntitiesOfClass(ItemEntity.class,new AABB(188,64,188,220,74,220),item->CrystalIdentityAccess.identified(item.getItem()).filter(s.darkCrystal::equals).isPresent()).size()==1,()->{
            var item=s.server.overworld().getEntitiesOfClass(ItemEntity.class,new AABB(188,64,188,220,74,220),e->CrystalIdentityAccess.identified(e.getItem()).filter(s.darkCrystal::equals).isPresent()).getFirst();s.handoff=item.getUUID();
            require(heldByCrystal(s.actors.get(donor),s.darkCrystal).isEmpty(),"Actual source item must leave donor inventory");s.actors.get(donor).teleportTo(s.server.overworld(),194.5,65,194.5,Set.of(),0,0);s.actors.get(collector).teleportTo(s.server.overworld(),item.getX(),65,item.getZ(),Set.of(),0,0);s.current.putUUID("itemEntity",s.handoff);
        }));
        s.steps.add(new Step("pickup-"+collector,false,()->{},()->!heldByCrystal(s.actors.get(collector),s.darkCrystal).isEmpty()&&s.server.overworld().getEntity(s.handoff)==null,()->{
            require(heldByCrystal(s.actors.get(donor),s.darkCrystal).isEmpty(),"No remaining donor copy allowed");int slot=-1;for(int i=0;i<9;i++)if(CrystalIdentityAccess.identified(s.actors.get(collector).getInventory().getItem(i)).filter(s.darkCrystal::equals).isPresent())slot=i;
            require(slot>=0,"Received item must be in the actual free hotbar slot");s.action(collector,"slot",Integer.toString(slot));s.current.put("recipient",actorState(s.actors.get(collector)));
        }));
        // A separate acknowledged selection step avoids closing the proof before the native slot packet arrives.
        s.steps.add(new Step("received-"+collector,false,()->{},()->true,()->require(CrystalIdentityAccess.identified(s.actors.get(collector).getMainHandItem()).filter(s.darkCrystal::equals).isPresent(),"Received same crystal must really be held")));
    }
    private static void snapshot(Session s,String label){s.steps.add(new Step("snapshot-"+label,false,()->s.both("systems_snapshot",label),()->true,()->{}));}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void commandObserved(CommandEvent event){
        if(!enabled()||!(event.getParseResults().getContext().getSource().getEntity() instanceof ServerPlayer actor))return;var s=SESSIONS.get(actor.server);if(s==null||s.finished||s.current==null||actor!=s.actor())return;
        String text=event.getParseResults().getReader().getString();if(s.power!=null&&text.equals("lotf force power "+s.power)||s.current.getString("name").equals("counter")&&text.equals("lotf saber counter")||s.current.getString("name").startsWith("dodge-")&&text.startsWith("lotf saber dodge ")){
            if(s.power!=null&&Set.of("freeze","dominate","choke").contains(s.power)&&s.commands==0){s.targets.getFirst().getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(.23);s.current.putDouble("movementAttributeBefore",.23);s.current.putBoolean("declaredMovementSeedAtCommand",true);}
            s.commands++;s.commandTick=s.now();
        }
    }
    @SubscribeEvent public static void damage(LivingDamageEvent.Post event){
        if(!enabled()||!(event.getEntity() instanceof Mob mob)||!(event.getSource().getEntity() instanceof ServerPlayer actor))return;var s=SESSIONS.get(actor.server);
        if(s==null||s.finished||s.current==null||!s.targets.contains(mob)||actor!=s.actor()||event.getNewDamage()<=0)return;
        var row=new CompoundTag();row.putUUID("target",mob.getUUID());row.putUUID("actor",actor.getUUID());row.putFloat("damage",event.getNewDamage());row.putString("source",event.getSource().getMsgId());row.putString("hand",SaberCombat.strikeHand(actor,mob.getUUID()).name());row.putLong("tick",s.now());s.hits.add(row);
    }
    private static CompoundTag stable(CompoundTag raw){var out=NativeOwnedItems.read(raw);var attachments=raw.getCompound("neoforge:attachments");for(var key:List.of("player_progress","learned_powers","power_mastery","saber_discipline")){String id="legacyoftheforce:"+key;if(attachments.contains(id))out.put(id,attachments.get(id).copy());}return out;}
    private static void recover(Session s)throws Exception{
        require(s.old.getLong("pid")!=ProcessHandle.current().pid(),"Separate native recovery JVM required");var sockets=s.old.getList("sockets",Tag.TAG_COMPOUND);var players=s.old.getList("players",Tag.TAG_COMPOUND);
        for(int role=0;role<2;role++)require(s.actors.get(role).getUUID().equals(sockets.getCompound(role).getUUID("owner"))&&stable(players.getCompound(role)).equals(stable(new VerifiedPlayerSaveBarrier().persist(s.actors.get(role)))),"Original native objects, knowledge and progression required");
        s.proof.putLong("originalPid",s.old.getLong("pid"));s.proof.putString("sourceRun",System.getProperty("lotf.validation.systemsRecoveryFrom",""));snapshot(s,"recovered");
    }
    private static void finish(Session s)throws Exception{
        clearTargets(s);var players=new ListTag();for(var actor:s.actors)players.add(new VerifiedPlayerSaveBarrier().persist(actor));s.server.saveEverything(true,true,true);s.proof.put("players",players);s.proof.put("cases",s.cases);s.proof.putBoolean("passed",!s.anyFailure);
        AtomicNbtFile.write(s.root.resolve("validation/"+(s.recovery?"final-systems-recovery.nbt":"final-systems-server.nbt")),s.proof,4*1024*1024);s.finished=true;
        if(s.anyFailure){LegacyOfTheForce.LOGGER.error("FINAL_SYSTEMS_SERVER_FAILED collected independent case failures");for(var actor:s.actors)actor.sendSystemMessage(Component.literal("LOTF_FINAL_ABORT"));return;}
        LegacyOfTheForce.LOGGER.info("FINAL_SYSTEMS_SERVER_PASS");for(var actor:s.actors)actor.sendSystemMessage(Component.literal("LOTF_FINAL_PASS"));s.both("finish","");
    }
    private static void fail(Session s,Exception failure){s.finished=true;s.proof.putBoolean("passed",false);s.proof.put("cases",s.cases);if(s.current!=null)s.proof.put("failedCase",s.current);s.proof.putString("error",failure.toString());try{AtomicNbtFile.write(s.root.resolve("validation/final-systems-failed.nbt"),s.proof,4*1024*1024);}catch(Exception extra){failure.addSuppressed(extra);}LegacyOfTheForce.LOGGER.error("FINAL_SYSTEMS_SERVER_FAILED",failure);for(var actor:s.actors)actor.sendSystemMessage(Component.literal("LOTF_FINAL_ABORT"));}
    private FinalSystemsValidation(){}
}
