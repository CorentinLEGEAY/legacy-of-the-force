package com.legacyoftheforce.speeder;

import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.neoforged.neoforge.common.util.INBTSerializable;

/** Personal design knowledge, never items, vehicle instances, energy or cargo. */
public final class BlueprintLibraryData implements INBTSerializable<Tag> {
    public static final int MAX_ENTRIES = 64, MAX_BYTES = 524288;
    private Tag raw;
    private Map<UUID, SpeederBlueprint> entries = Map.of();
    private boolean supported;

    public BlueprintLibraryData() {
        var empty = new CompoundTag(); empty.putInt("schemaVersion", 1); empty.put("entries", new ListTag()); decode(empty);
    }
    private BlueprintLibraryData(CompoundTag tag) { decode(tag); }
    public boolean supported() { return supported; }
    public int size() { return entries.size(); }
    public Tag tag() { return raw.copy(); }
    public Optional<SpeederBlueprint> find(UUID id) { return supported ? Optional.ofNullable(entries.get(id)) : Optional.empty(); }
    public List<SpeederBlueprint> plans() {
        return entries.values().stream().sorted(Comparator.comparing((SpeederBlueprint value) -> value.plan().orElseThrow().name(), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(value -> value.plan().orElseThrow().id().toString())).toList();
    }
    public Optional<BlueprintLibraryData> with(SpeederBlueprint blueprint, int limit) {
        if (!supported || blueprint.plan().isEmpty() || limit < 1 || limit > MAX_ENTRIES) return Optional.empty();
        var id = blueprint.plan().orElseThrow().id();
        if (!entries.containsKey(id) && entries.size() >= limit) return Optional.empty();
        var next = new LinkedHashMap<>(entries); next.put(id, blueprint); return changed(next);
    }
    public Optional<BlueprintLibraryData> without(UUID id) {
        if (!supported || !entries.containsKey(id)) return Optional.empty();
        var next = new LinkedHashMap<>(entries); next.remove(id); return changed(next);
    }
    private Optional<BlueprintLibraryData> changed(Map<UUID, SpeederBlueprint> next) {
        var tag = ((CompoundTag)raw).copy(); var list = new ListTag(); next.values().forEach(value -> list.add(value.tag())); tag.put("entries", list);
        var result = new BlueprintLibraryData(tag); return result.supported ? Optional.of(result) : Optional.empty();
    }
    private void decode(Tag payload) {
        raw = payload.copy(); supported = false; entries = Map.of();
        if (!(payload instanceof CompoundTag tag)) return;
        if (!tag.contains("schemaVersion", Tag.TAG_INT) || tag.getInt("schemaVersion") != 1 || !tag.contains("entries", Tag.TAG_LIST) || tag.sizeInBytes() > MAX_BYTES) return;
        var list = tag.getList("entries", Tag.TAG_COMPOUND);
        if (!list.equals(tag.get("entries")) || list.size() > MAX_ENTRIES) return;
        var parsed = new LinkedHashMap<UUID, SpeederBlueprint>();
        for (var value : list) {
            var blueprint = new SpeederBlueprint((CompoundTag)value); var plan = blueprint.plan();
            if (plan.isEmpty() || parsed.putIfAbsent(plan.get().id(), blueprint) != null) return;
        }
        entries = Collections.unmodifiableMap(parsed); supported = true;
    }
    @Override public Tag serializeNBT(HolderLookup.Provider provider) { return tag(); }
    @Override public void deserializeNBT(HolderLookup.Provider provider, Tag tag) { decode(tag); }
}
