package com.legacyoftheforce.speeder;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class SpeederGarageMenu extends AbstractContainerMenu implements com.legacyoftheforce.core.api.PlayerInventoryOnlyMenu {
    public enum Status { EDITING, SAVED, HOLD_BLUEPRINT, READ_ONLY, CHANGED, TOO_FAR, COOLDOWN,
        BUILD_BUILT, BUILD_INVALID, BUILD_SAVE_FIRST, BUILD_CLEAR_CURSOR, BUILD_MISSING, BUILD_SPACE, BUILD_PERMISSION, BUILD_BUSY, BUILD_UNAVAILABLE, BUILD_PENDING, NAME_CHANGED, NAME_INVALID, NAME_DENIED, SAVE_UNAVAILABLE, SAVE_PENDING, LIBRARY_FULL, LIBRARY_UNAVAILABLE, LIBRARY_CONFIRM }
    private final Inventory inventory;
    private final ContainerLevelAccess access;
    private SpeederBlueprint draft,savedBlueprint;
    private SpeederBlueprint spatialDraft;
    private Map<net.minecraft.resources.ResourceLocation,SpeederModule> spatialCatalog;
    private Map<SpeederBlueprint.Cell,Integer> spatialIssues=Map.of();
    private boolean spatialReady;
    private final UUID nameSession;
    private final DataSlot[] nameSessionWords=new DataSlot[8],nameCharacters=new DataSlot[40];
    private final DataSlot nameLength=DataSlot.standalone();
    private final UUID originalId;
    private final boolean readOnly;
    private long nextAction,lastNameSequence=-1;
    private long libraryOpenUntil;
    private SpeederBlueprint libraryConfirmedDraft;
    private boolean assemblyAttemptClosed;
    private UUID inspectedVehicle;
    private long nextInspection;
    private long recycleUntil;
    private UUID recycleTarget;
    private final DataSlot recycleArmed = DataSlot.standalone();
    private final DataSlot rechargeStatus = DataSlot.standalone();
    private final DataSlot diagnostic = DataSlot.standalone(), diagnosticStatus = DataSlot.standalone(), integrity = DataSlot.standalone(), damaged = DataSlot.standalone(), modules = DataSlot.standalone();
    private final DataSlot[] vehicleId = new DataSlot[8];
    private final ProjectedFloat instanceEnergy = new ProjectedFloat(), instanceCapacity = new ProjectedFloat();
    private final DataSlot chosenPattern=DataSlot.standalone(),draftPattern=DataSlot.standalone(),instancePattern=DataSlot.standalone();
    private final ProjectedColor draftAccent=new ProjectedColor(),draftLighting=new ProjectedColor(),instanceAccent=new ProjectedColor(),instanceLighting=new ProjectedColor();
    private final DataSlot paintDye = DataSlot.standalone(), paintZone = DataSlot.standalone(), dyeCost = DataSlot.standalone();
    private final ProjectedColor draftPrimary = new ProjectedColor(), draftSecondary = new ProjectedColor(), instancePrimary = new ProjectedColor(), instanceSecondary = new ProjectedColor();
    private final DataSlot[] cells = new DataSlot[420], owned = new DataSlot[SpeederContent.PART_NAMES.size()];
    private final DataSlot gridWidth=DataSlot.standalone(),gridHeight=DataSlot.standalone(),gridDepth=DataSlot.standalone(),vehicleClass=DataSlot.standalone(),seats=DataSlot.standalone();
    private final DataSlot selected = DataSlot.standalone(), rotation = DataSlot.standalone(), status = DataSlot.standalone(), error = DataSlot.standalone();
    private final DataSlot centerReady=DataSlot.standalone();
    private final ProjectedFloat centerX=new ProjectedFloat(),centerY=new ProjectedFloat(),centerZ=new ProjectedFloat();
    private final ProjectedFloat handlingResponse=new ProjectedFloat(),handlingTrim=new ProjectedFloat();
    private final ProjectedFloat mass = new ProjectedFloat(), thrust = new ProjectedFloat(), lift = new ProjectedFloat(), capacity = new ProjectedFloat(), stability = new ProjectedFloat();
    private final class ProjectedFloat {
        private final DataSlot high = DataSlot.standalone(), low = DataSlot.standalone();
        private ProjectedFloat() { addDataSlot(high); addDataSlot(low); }
        private void set(double value) { int bits = Float.floatToIntBits((float) value); high.set((short) (bits >>> 16)); low.set((short) bits); }
        private float get() { return Float.intBitsToFloat((high.get() & 0xffff) << 16 | low.get() & 0xffff); }
    }
    private final class ProjectedColor {
        private final DataSlot high = DataSlot.standalone(), low = DataSlot.standalone();
        private ProjectedColor() { addDataSlot(high); addDataSlot(low); }
        private void set(int value) { high.set(value >>> 16 & 255); low.set((short)value); }
        private int get() { return (high.get() & 255) << 16 | low.get() & 0xffff; }
    }
    public SpeederGarageMenu(int id, Inventory inventory) { this(id, inventory, ContainerLevelAccess.NULL); }
    public SpeederGarageMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(SpeederContent.MENU.get(), id); this.inventory = inventory; this.access = access;
        nameSession=inventory.player instanceof ServerPlayer?UUID.randomUUID():new UUID(0,0);
        var held = inventory.getSelected(); if (inventory.player instanceof ServerPlayer actor) BlueprintItem.identify(held, actor);
        var data = held.is(SpeederContent.BLUEPRINT_ITEM.get()) && held.getCount() == 1 ? held.get(SpeederContent.BLUEPRINT.get()) : null;
        originalId = data != null && data.plan().isPresent() ? data.plan().get().id() : null;
        readOnly = data != null && (data.plan().isEmpty() || data.plan().get().modules().stream().anyMatch(module -> SpeederContent.index(module.kind()) < 0));
        draft = data != null && !readOnly ? data : SpeederBlueprint.blank(UUID.randomUUID(), inventory.player.getUUID());
        savedBlueprint=data;
        for (int i = 0; i < cells.length; i++) { cells[i] = DataSlot.standalone(); addDataSlot(cells[i]); }
        for (int i = 0; i < owned.length; i++) { owned[i] = DataSlot.standalone(); addDataSlot(owned[i]); }
        for(var projection:List.of(gridWidth,gridHeight,gridDepth,vehicleClass,seats))addDataSlot(projection);
        addDataSlot(selected); addDataSlot(rotation); addDataSlot(status); addDataSlot(error);
        for (var projection : List.of(diagnostic, diagnosticStatus, integrity, damaged, modules, rechargeStatus)) addDataSlot(projection);
        addDataSlot(paintDye); addDataSlot(paintZone); addDataSlot(dyeCost);addDataSlot(chosenPattern);addDataSlot(draftPattern);addDataSlot(instancePattern);
        addDataSlot(recycleArmed);addDataSlot(centerReady);
        for (int i = 0; i < vehicleId.length; i++) { vehicleId[i] = DataSlot.standalone(); addDataSlot(vehicleId[i]); }
        addDataSlot(nameLength);for(int i=0;i<40;i++){nameCharacters[i]=DataSlot.standalone();addDataSlot(nameCharacters[i]);}
        for(int i=0;i<8;i++){nameSessionWords[i]=DataSlot.standalone();addDataSlot(nameSessionWords[i]);nameSessionWords[i].set((short)((i<4?nameSession.getMostSignificantBits():nameSession.getLeastSignificantBits())>>>(48-(i%4)*16)));}
        status.set((readOnly ? Status.READ_ONLY : originalId == null ? Status.HOLD_BLUEPRINT : Status.EDITING).ordinal());
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 47 + col * 18, 142 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 47 + col * 18, 200));
    }
    public String draftName(){int length=Math.clamp(nameLength.get(),0,40);var text=new StringBuilder(length);for(int i=0;i<length;i++)text.append((char)(nameCharacters[i].get()&65535));return text.toString();}
    public UUID nameSession(){long high=0,low=0;for(int i=0;i<4;i++){high=high<<16|(nameSessionWords[i].get()&65535L);low=low<<16|(nameSessionWords[i+4].get()&65535L);}return new UUID(high,low);}
    private boolean mayEdit(ServerPlayer actor){return actor.server.isSameThread()&&actor.containerMenu==this&&inventory.player==actor&&stillValid(actor)&&!diagnostic()&&!readOnly&&!assemblyAttemptClosed&&originalId!=null&&com.legacyoftheforce.core.api.PlayerInventoryHooks.ready(actor)&&access.evaluate((level,pos)->new com.legacyoftheforce.core.security.VanillaProtectedWorldService().mayUseContainer(actor,(net.minecraft.server.level.ServerLevel)level,pos),false);}
    private boolean sourceUnchanged(ServerPlayer actor){var held=actor.getMainHandItem();var data=held.get(SpeederContent.BLUEPRINT.get());return held.is(SpeederContent.BLUEPRINT_ITEM.get())&&held.getCount()==1&&savedBlueprint!=null&&savedBlueprint.equals(data)&&data.plan().map(plan->originalId.equals(plan.id())).orElse(false);}
    public void renameDraft(ServerPlayer actor,UUID session,long sequence,String name){
        if(!actor.server.isSameThread()||actor.containerMenu!=this||inventory.player!=actor||!nameSession.equals(session)||sequence<0||sequence<=lastNameSequence)return;lastNameSequence=sequence;if(!mayEdit(actor)){if(actor.containerMenu==this&&inventory.player==actor){status.set(Status.NAME_DENIED.ordinal());broadcastChanges();}return;}long now=actor.server.overworld().getGameTime();if(now<nextAction){status.set(Status.COOLDOWN.ordinal());broadcastChanges();return;}nextAction=now+10;
        if(!sourceUnchanged(actor)){status.set(Status.CHANGED.ordinal());broadcastChanges();return;}
        if(!SpeederBlueprint.validName(name)){status.set(Status.NAME_INVALID.ordinal());broadcastChanges();return;}
        draft=draft.withName(name);status.set(Status.NAME_CHANGED.ordinal());broadcastChanges();
    }
    private boolean saveDraft(ServerPlayer actor){
        if(!mayEdit(actor)||!sourceUnchanged(actor)){status.set(Status.CHANGED.ordinal());broadcastChanges();return false;}
        if(!BlueprintValidator.inspect(draft,SpeederCatalog.definitions(),SpeederConfig.limits()).valid()){status.set(Status.EDITING.ordinal());broadcastChanges();return false;}
        var archive=BlueprintLibraryService.candidate(actor,draft);
        if(archive.data()==null){status.set((archive.result()==BlueprintLibraryService.Result.FULL?Status.LIBRARY_FULL:Status.LIBRARY_UNAVAILABLE).ordinal());broadcastChanges();return false;}
        nextAction=actor.server.overworld().getGameTime()+10;
        try{com.legacyoftheforce.core.operation.NativeOwnedItems.capture(actor);if(!BlueprintLibraryService.fitsPlayerSave(actor,archive.data(),draft)){status.set(Status.LIBRARY_FULL.ordinal());broadcastChanges();return false;}}catch(RuntimeException invalid){status.set(Status.SAVE_UNAVAILABLE.ordinal());broadcastChanges();return false;}
        actor.setData(SpeederContent.BLUEPRINT_LIBRARY.get(),archive.data());
        actor.getMainHandItem().set(SpeederContent.BLUEPRINT.get(),draft);inventory.setChanged();
        try{
            var expected=com.legacyoftheforce.core.operation.NativeOwnedItems.capture(actor);var saved=new com.legacyoftheforce.core.operation.VerifiedPlayerSaveBarrier().persist(actor);
            if(!com.legacyoftheforce.core.operation.NativeOwnedItems.read(saved).equals(expected)||!com.legacyoftheforce.core.operation.NativeOwnedItems.capture(actor).equals(expected)
                    ||!BlueprintLibraryService.savedMatches(actor,saved,archive.data()))throw new java.io.IOException("Native blueprint aggregate differs");
            savedBlueprint=draft;status.set(Status.SAVED.ordinal());actor.inventoryMenu.broadcastChanges();broadcastChanges();return true;
        }catch(java.io.IOException|RuntimeException failure){status.set(Status.SAVE_PENDING.ordinal());com.legacyoftheforce.LegacyOfTheForce.LOGGER.error("Blueprint save uncertain; retaining live items for native recovery",failure);actor.connection.disconnect(net.minecraft.network.chat.Component.translatable("speeder.legacyoftheforce.save_pending"));return false;}
    }
    public int moduleAt(int cell) { return cell>=0&&cell<45 ? gridModuleAt(cell%5,cell/15,cell/5%3) : -1; }
    public boolean previewCenterReady(){return !diagnostic()&&centerReady.get()==1;}
    public float previewCenterX(){return finite(centerX.get(),12);}
    public float previewCenterY(){return finite(centerY.get(),7);}
    public float previewCenterZ(){return finite(centerZ.get(),5);}
    private static float finite(float value,int max){return Float.isFinite(value)?Math.clamp(value,0,max):0;}
    public boolean gridHasThrust(int x,int y,int z){return x>=0&&x<12&&y>=0&&y<7&&z>=0&&z<5&&(cells[x+12*(z+5*y)].get()&1024)!=0;}
    /** Bits11–14 are hints and bit15 marks availability. Masking also handles signed-short transport. */
    public int gridIssuesAt(int x,int y,int z){return x>=0&&x<12&&y>=0&&y<7&&z>=0&&z<5?cells[x+12*(z+5*y)].get()>>>11&15:0;}
    public boolean gridDiagnosticsReadyAt(int x,int y,int z){return x>=0&&x<12&&y>=0&&y<7&&z>=0&&z<5&&(cells[x+12*(z+5*y)].get()&0x8000)!=0;}
    public int rotationAt(int cell) { return cell>=0&&cell<45 ? gridRotationAt(cell%5,cell/15,cell/5%3) : 0; }
    public int gridModuleAt(int x,int y,int z) { return x>=0&&x<12&&y>=0&&y<7&&z>=0&&z<5 ? (cells[x+12*(z+5*y)].get()&255)-1 : -1; }
    public int gridRotationAt(int x,int y,int z) { return x>=0&&x<12&&y>=0&&y<7&&z>=0&&z<5 ? cells[x+12*(z+5*y)].get()>>>8&3 : 0; }
    public int gridWidth(){return Math.clamp(gridWidth.get(),1,12);}
    public int gridHeight(){return Math.clamp(gridHeight.get(),1,7);}
    public int gridDepth(){return Math.clamp(gridDepth.get(),1,5);}
    public SpeederClass vehicleClass(){return SpeederClass.values()[Math.clamp(vehicleClass.get(),0,2)];}
    public int seats(){return seats.get();}
    public int selected() { return selected.get(); }
    public int rotation() { return rotation.get(); }
    public boolean diagnostic() { return diagnostic.get() != 0; }
    public GarageDiagnostics.Status diagnosticStatus() { return GarageDiagnostics.Status.values()[Math.clamp(diagnosticStatus.get(), 0, GarageDiagnostics.Status.values().length - 1)]; }
    public float instanceEnergy() { return instanceEnergy.get(); }
    public float instanceCapacity() { return instanceCapacity.get(); }
    public int integrity() { return integrity.get(); }
    public int damaged() { return damaged.get(); }
    public int modules() { return modules.get(); }
    public int primaryColor() { return diagnostic() ? instancePrimary.get() : draftPrimary.get(); }
    public int secondaryColor() { return diagnostic() ? instanceSecondary.get() : draftSecondary.get(); }
    public net.minecraft.world.item.DyeColor paintDye() { return net.minecraft.world.item.DyeColor.byId(Math.clamp(paintDye.get(), 0, 15)); }
    public int paintZone(){return Math.clamp(paintZone.get(),0,4);}
    public int chosenPattern(){return Math.clamp(chosenPattern.get(),0,3);}
    public int pattern(){return Math.clamp(diagnostic()?instancePattern.get():draftPattern.get(),0,3);}
    public int accentColor(){return diagnostic()?instanceAccent.get():draftAccent.get();}
    public int lightingColor(){return diagnostic()?instanceLighting.get():draftLighting.get();}
    public float handlingResponse(){return handlingResponse.get();}
    public float handlingTrim(){return handlingTrim.get();}
    public boolean primaryZone() { return paintZone.get() == 0; }
    public int dyeCost() { return dyeCost.get(); }
    public boolean recycleArmed() { return recycleArmed.get() != 0; }
    public SpeederRechargeService.Result rechargeStatus() { return SpeederRechargeService.Result.values()[Math.clamp(rechargeStatus.get(), 0, SpeederRechargeService.Result.values().length - 1)]; }
    public UUID inspectedVehicle() {
        long high = 0, low = 0;
        for (int i = 0; i < 4; i++) { high = high << 16 | vehicleId[i].get() & 0xffffL; low = low << 16 | vehicleId[i + 4].get() & 0xffffL; }
        return new UUID(high, low);
    }
    public int owned(int part) { return owned[part].get(); }
    public int required(int part) { int count = 0; for (var cell:cells) if ((cell.get()&255)-1 == part) count++; return count; }
    public float mass() { return mass.get(); } public float thrust() { return thrust.get(); }
    public float lift() { return lift.get(); } public float capacity() { return capacity.get(); } public float stability() { return stability.get(); }
    public Status status() { return Status.values()[Math.clamp(status.get(), 0, Status.values().length - 1)]; }
    public BlueprintValidator.Error error() { return BlueprintValidator.Error.values()[Math.clamp(error.get(), 0, BlueprintValidator.Error.values().length - 1)]; }
    @Override public void broadcastChanges() {
        if (!inventory.player.level().isClientSide()) {
            if (recycleTarget != null && inventory.player.level().getGameTime() > recycleUntil) {
                recycleTarget = null;
                if (rechargeStatus() == SpeederRechargeService.Result.CONFIRM_RECYCLE) rechargeStatus.set(SpeederRechargeService.Result.NONE.ordinal());
            }
            recycleArmed.set(recycleTarget != null && inventory.player.level().getGameTime() <= recycleUntil ? 1 : 0);
            var name=draft.plan().map(SpeederBlueprint.Plan::name).orElse("");nameLength.set(name.length());for(int i=0;i<40;i++)nameCharacters[i].set(i<name.length()?(short)name.charAt(i):0);
            dyeCost.set(SpeederConfig.PAINT_DYE_COST.get());
            draftAccent.set(draft.plan().map(SpeederBlueprint.Plan::accent).orElse(0));draftLighting.set(draft.plan().map(SpeederBlueprint.Plan::lighting).orElse(0));draftPattern.set(draft.plan().map(SpeederBlueprint.Plan::pattern).orElse(0));
            draftPrimary.set(draft.plan().map(SpeederBlueprint.Plan::primary).orElse(0)); draftSecondary.set(draft.plan().map(SpeederBlueprint.Plan::secondary).orElse(0));
            if (diagnostic() && inventory.player instanceof ServerPlayer actor && actor.server.overworld().getGameTime() >= nextInspection) {
                var report = access.evaluate((level, pos) -> GarageDiagnostics.inspect(actor, pos, inspectedVehicle,
                        new com.legacyoftheforce.core.security.VanillaProtectedWorldService()), GarageDiagnostics.Report.unavailable(GarageDiagnostics.Status.DENIED));
                if (inspectedVehicle == null && report.vehicle() != null) inspectedVehicle = report.vehicle();
                diagnosticStatus.set(report.status().ordinal()); instanceEnergy.set(report.energy()); instanceCapacity.set(report.capacity());
                integrity.set(report.integrity()); damaged.set(report.damaged()); modules.set(report.modules());
                instancePrimary.set(report.primary()); instanceSecondary.set(report.secondary());instanceAccent.set(report.accent());instanceLighting.set(report.lighting());instancePattern.set(report.pattern());handlingResponse.set(report.turnResponse());handlingTrim.set(report.thrustTrim());
                var id = report.vehicle() == null ? new UUID(0, 0) : report.vehicle();
                for (int i = 0; i < 4; i++) { vehicleId[i].set((short)(id.getMostSignificantBits() >>> (48 - i * 16))); vehicleId[i + 4].set((short)(id.getLeastSignificantBits() >>> (48 - i * 16))); }
                nextInspection = actor.server.overworld().getGameTime() + 10;
            }
            var catalog=SpeederCatalog.definitions();
            if(spatialDraft!=draft||spatialCatalog!=catalog){spatialDraft=draft;spatialCatalog=catalog;spatialReady=draft.plan().map(plan->BlueprintDiagnostics.available(plan,catalog)).orElse(false);spatialIssues=draft.plan().map(plan->BlueprintDiagnostics.inspect(plan,catalog)).orElse(Map.of());}
            for (var cell : cells) cell.set(0);
            draft.plan().ifPresent(plan->{gridWidth.set(plan.width());gridHeight.set(plan.height());gridDepth.set(plan.depth());});
            draft.plan().ifPresent(plan -> plan.modules().forEach(module -> {
                var at = module.at(); int index = at.x() + 12 * (at.z() + 5 * at.y()); int kind = SpeederContent.index(module.kind());
                if (at.x() >= 0 && at.x() < 12 && at.y() >= 0 && at.y() < 7 && at.z() >= 0 && at.z() < 5 && kind >= 0)
                    cells[index].set(kind + 1 | module.rotation() << 8 | (SpeederCatalog.definitions().containsKey(module.kind())&&SpeederCatalog.definitions().get(module.kind()).thrust()>0?1024:0) | (spatialIssues.getOrDefault(at,0)&15)<<11 | (spatialReady?0x8000:0));
            }));
            for (int part = 0; part < owned.length; part++) { int count = 0; for (int slot = 0; slot < inventory.getContainerSize(); slot++) if (inventory.getItem(slot).is(SpeederContent.part(part))) count += inventory.getItem(slot).getCount(); owned[part].set(count); }
            var result = BlueprintValidator.inspect(draft, SpeederCatalog.definitions(), SpeederConfig.limits()); error.set(result.error().ordinal());
            if(result.valid()) {var plan=draft.plan().orElseThrow();vehicleClass.set(SpeederClass.of(plan,result.stats().mass(),SpeederCatalog.definitions()).ordinal());seats.set((int)plan.modules().stream().filter(p->{var family=SpeederCatalog.definitions().get(p.kind()).family();return family==SpeederModule.Family.PILOT||family==SpeederModule.Family.PASSENGER;}).count());} else seats.set(0);
            if(!diagnostic()){
                if(result.valid()){var handling=SpeederHandling.draft(draft.plan().orElseThrow(),SpeederCatalog.definitions(),SpeederConfig.handling());handlingResponse.set(handling.response());handlingTrim.set(handling.thrustTrim());centerX.set(handling.centerX()*2);centerZ.set(handling.centerZ()*2);double sum=0,weightedY=0;for(var part:draft.plan().orElseThrow().modules()){double m=SpeederCatalog.definitions().get(part.kind()).mass();sum+=m;weightedY+=m*part.at().y();}centerY.set(sum>0?weightedY/sum:0);centerReady.set(1);}
                else {handlingResponse.set(1);handlingTrim.set(0);centerReady.set(0);}
            }
            mass.set(result.stats().mass()); thrust.set(result.stats().thrust()); lift.set(result.stats().lift()); capacity.set(result.stats().capacity()); stability.set(result.stats().stability());
        }
        super.broadcastChanges();
    }
    @Override public boolean clickMenuButton(Player player, int button) {
        if (!(player instanceof ServerPlayer actor) || actor.isFakePlayer() || !actor.server.isSameThread() || actor.containerMenu != this || inventory.player != actor) return false;
        if (!stillValid(actor)) { status.set(Status.TOO_FAR.ordinal()); return false; }
        if (!(button >= 0 && button < 45) && !(button >= 50 && button <= SpeederDesigns.CARGO_ACTION)
                && !(button>=1000&&button<1420) && !(button>=2000&&button<=2002)
                && !(button >= 2100 && button <= 2100 + SpeederContent.PART_NAMES.size())) return false;
        long tick = actor.server.overworld().getGameTime();
        if (tick < nextAction) { status.set(Status.COOLDOWN.ordinal()); return false; }
        if (button == 67) {
            if (!com.legacyoftheforce.core.api.PlayerInventoryHooks.ready(actor)
                    || !access.evaluate((level,pos)->new com.legacyoftheforce.core.security.VanillaProtectedWorldService().mayUseContainer(actor,(net.minecraft.server.level.ServerLevel)level,pos),false)) return false;
            nextAction=tick+10;
            if (!readOnly && !draft.equals(savedBlueprint) && (tick>libraryOpenUntil || !draft.equals(libraryConfirmedDraft))) {
                libraryConfirmedDraft=draft;libraryOpenUntil=tick+SpeederConfig.LIBRARY_CONFIRMATION.get();
                status.set(Status.LIBRARY_CONFIRM.ordinal());broadcastChanges();return true;
            }
            actor.closeContainer();BlueprintLibraryCommands.list(actor,1);return true;
        }
        if (button == 66) {
            if (!diagnostic() || inspectedVehicle == null) return false;
            if (!inspectedVehicle.equals(recycleTarget) || tick > recycleUntil) {
                recycleTarget = inspectedVehicle; recycleUntil = tick + 100; nextAction = tick + 10;
                rechargeStatus.set(SpeederRechargeService.Result.CONFIRM_RECYCLE.ordinal()); broadcastChanges(); return true;
            }
            var target = recycleTarget; recycleTarget = null;
            var result = access.evaluate((level, pos) -> SpeederAssemblyLifecycle.recycle(actor, pos, target), SpeederRechargeService.Result.UNAVAILABLE);
            rechargeStatus.set(result.ordinal()); nextAction = tick + 10; nextInspection = 0; broadcastChanges();
            return result == SpeederRechargeService.Result.RECYCLED;
        }
        recycleTarget = null;
        if (button == 62 || button == 63) {
            if (button == 62) {if(paintZone()==4)chosenPattern.set((chosenPattern.get()+1)%4);else paintDye.set((paintDye.get() + 1) % 16);} else paintZone.set((paintZone()+1)%5);
            nextAction = tick + 2; broadcastChanges(); return true;
        }
        if (button == 59) {
            diagnostic.set(diagnostic() ? 0 : 1); inspectedVehicle = null; nextInspection = 0; nextAction = tick + 10; rechargeStatus.set(0);
            broadcastChanges(); return true;
        }
        if (button == 60 || button == 61 || button == 65) {
            if (!diagnostic() || inspectedVehicle == null) return false;
            var result = access.evaluate((level, pos) -> button == 60 ? SpeederAssemblyLifecycle.recharge(actor, pos, inspectedVehicle)
                    : button == 61 ? SpeederAssemblyLifecycle.repair(actor, pos, inspectedVehicle)
                    : SpeederAssemblyLifecycle.paint(actor, pos, inspectedVehicle, paintZone(),chosenPattern(), paintDye()), SpeederRechargeService.Result.UNAVAILABLE);
            rechargeStatus.set(result.ordinal()); nextAction = tick + 10; nextInspection = 0; broadcastChanges();
            return result == SpeederRechargeService.Result.CHARGED || result == SpeederRechargeService.Result.REPAIRED || result == SpeederRechargeService.Result.PAINTED;
        }
        if (diagnostic()) return false;
        if (readOnly) { status.set(Status.READ_ONLY.ordinal()); return false; }
        if(button>=SpeederDesigns.COURIER_ACTION&&button<=SpeederDesigns.CARGO_ACTION){
            if(!getCarried().isEmpty()){status.set(Status.BUILD_CLEAR_CURSOR.ordinal());return false;}
            var candidate=SpeederDesigns.fromAction(draft,button);
            if(!BlueprintValidator.inspect(candidate,SpeederCatalog.definitions(),SpeederConfig.limits()).valid()){
                status.set(Status.BUILD_INVALID.ordinal());nextAction=tick+5;broadcastChanges();return false;
            }
            draft=candidate;selected.set(0);rotation.set(0);nextAction=tick+5;
            status.set(Status.EDITING.ordinal());broadcastChanges();return true;
        }
        if(button>=2000&&button<=2002) {
            int[][] grids={{5,3,3},{9,5,4},{12,7,5}};var size=grids[button-2000];
            try {draft=draft.withGrid(size[0],size[1],size[2]);}catch(IllegalArgumentException refused){status.set(Status.BUILD_INVALID.ordinal());return false;}
            nextAction=tick+5;status.set(Status.EDITING.ordinal());broadcastChanges();return true;
        }
        if (button == 64) {
            if (originalId == null) { status.set(Status.HOLD_BLUEPRINT.ordinal()); return false; }
            var plan = draft.plan().orElseThrow(); int color = paintDye().getTextureDiffuseColor() & 0xffffff;
            draft = paintZone()==4?draft.withPattern(chosenPattern()):draft.withColorZone(paintZone(),color);
            status.set(Status.EDITING.ordinal()); nextAction = tick + 2; broadcastChanges(); return true;
        }
        if (button == 58) {
            if (assemblyAttemptClosed) return false;
            var held = actor.getMainHandItem(); var current = held.get(SpeederContent.BLUEPRINT.get());
            if (originalId == null || current == null || current.plan().isEmpty() || !originalId.equals(current.plan().get().id())) { status.set(Status.CHANGED.ordinal()); return false; }
            var result = access.evaluate((level, pos) -> SpeederAssemblyLifecycle.build(actor, pos, draft), SpeederAssemblyService.Result.UNAVAILABLE);
            assemblyAttemptClosed = result == SpeederAssemblyService.Result.BUILT || result == SpeederAssemblyService.Result.PENDING;
            status.set(Status.valueOf("BUILD_" + result.name()).ordinal()); nextAction = tick + 10; broadcastChanges();
            return result == SpeederAssemblyService.Result.BUILT;
        }
        if (button == 56) {nextAction=tick+10;return saveDraft(actor);}
        if (button == 57) { draft = SpeederDesigns.basic(draft); selected.set(0); rotation.set(0); }
        else if (button >= 50 && button <= 54) selected.set(button == 54 ? SpeederContent.PART_NAMES.size() : button - 50);
        else if (button >= 2100) selected.set(button - 2100);
        else if (button == 55) rotation.set((rotation.get() + 1) % 4);
        else {
            int cell=button>=1000 ? button-1000 : -1;
            var at = cell>=0 ? new SpeederBlueprint.Cell(cell%12,cell/60,cell/12%5) : new SpeederBlueprint.Cell(button % 5, button / 15, button / 5 % 3);
            var plan=draft.plan().orElseThrow();if(at.x()>=plan.width()||at.y()>=plan.height()||at.z()>=plan.depth())return false;
            var parts = new ArrayList<>(draft.plan().orElseThrow().modules()); parts.removeIf(part -> part.at().equals(at));
            if(selected.get()<SpeederContent.PART_NAMES.size()&&parts.size()>=128)return false;
            if (selected.get() >= 0 && selected.get() < SpeederContent.PART_NAMES.size()) parts.add(new SpeederBlueprint.PlacedModule(SpeederContent.id(SpeederContent.PART_NAMES.get(selected.get())), at, rotation.get()));
            draft = draft.withModules(parts);
        }
        nextAction = tick + 1; status.set(Status.EDITING.ordinal()); broadcastChanges(); return true;
    }
    @Override public boolean stillValid(Player player) {
        return inventory.player == player && player.isAlive() && !player.isSpectator()
                && access.evaluate((level, pos) -> player.level() == level && level.getBlockState(pos).is(SpeederContent.GARAGE.get())
                    && player.canInteractWithBlock(pos, 4) && level.mayInteract(player, pos), player.level().isClientSide());
    }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size() || !stillValid(player)) return ItemStack.EMPTY;
        var slot = slots.get(index); if (!slot.hasItem()) return ItemStack.EMPTY;
        var stack = slot.getItem(); var copy = stack.copy();
        if (!moveItemStackTo(stack, index < 27 ? 27 : 0, index < 27 ? 36 : 27, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged(); slot.onTake(player, stack); return copy;
    }
}
