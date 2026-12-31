package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.simulator.beeswarm.blender.BlenderCraft;
import dev.matswuuu.simulator.beeswarm.buff.Buff;
import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.mob.Mob;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbilityHolder;
import dev.matswuuu.simulator.beeswarm.player.persistent.BeeSwarmPlayerDocument;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.player.SimulatorPlayerSettings;
import dev.matswuuu.simulator.player.persistence.SimulatorPlayerDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
public class BeeSwarmPlayer extends SimulatorPlayer implements PassiveAbilityHolder {

    private final Map<EquipmentType, Equipment> equipment = new EnumMap<>(EquipmentType.class);
    private final Map<Integer, HiveSlot> hiveSlots = new HashMap<>();
    /**
     * key = buff name, in the order the player got them. Runtime only.
     */
    private final Map<String, Buff> buffs = new LinkedHashMap<>();
    /**
     * key = mob id. The player's own copies of the mobs. Until
     * {@link dev.matswuuu.simulator.beeswarm.mob.MobService#initMobs} runs, only the id and health
     * loaded from the database are set.
     */
    private final Map<String, Mob> mobs = new HashMap<>();
    /**
     * The mobs a minigame summoned for the player, see
     * {@link dev.matswuuu.simulator.beeswarm.mob.MobService#summon}. Runtime only.
     */
    private final List<Mob> summonedMobs = new ArrayList<>();
    /**
     * The name of the field the player stands on, or {@code null} if none. Runtime only.
     */
    @EqualsAndHashCode.Exclude
    private @Nullable String standingField;
    /**
     * key = converter zone id, value = epoch millis until which the player cannot convert at that
     * zone, see {@link dev.matswuuu.simulator.beeswarm.instantconverter.InstantConverterService}. Saved.
     */
    private final Map<String, Long> instantConverterCooldownEnds = new HashMap<>();
    /**
     * The running blender craft, or {@code null} if the blender is free, see
     * {@link dev.matswuuu.simulator.beeswarm.blender.BlenderService}. Saved.
     */
    private @Nullable BlenderCraft blenderCraft;

    public BeeSwarmPlayer(UUID id) {
        super(id);

        registerStatProvider(() ->
                equipment.values().stream()
                        .flatMap(item -> item.getStats().stream())
                        .toList()
        );
        registerStatProvider(() ->
                buffs.values().stream()
                        .filter(buff -> buff.isActive(this))
                        .flatMap(buff -> buff.stats().stream())
                        .toList()
        );
    }

    /**
     * Sets the field the player stands on. When it changes, the stats are recalculated if the
     * player has a buff with a condition, as it may read the field.
     *
     * @param standingField the name of the field, or {@code null} if the player stands on none
     */
    public void setStandingField(@Nullable String standingField) {
        if (Objects.equals(this.standingField, standingField)) return;

        this.standingField = standingField;
        if (buffs.values().stream().anyMatch(Buff::isConditional)) {
            invalidateStatCache();
        }
    }

    public Optional<Buff> getBuff(String name) {
        return Optional.ofNullable(buffs.get(name));
    }

    /**
     * Puts the buff under its name, replacing the one the player had, and recalculates the stats.
     */
    public void putBuff(String name, Buff buff) {
        buffs.put(name, buff);
        invalidateStatCache();
    }

    /**
     * Removes the buff with the name and recalculates the stats if the player had it.
     */
    public void removeBuff(String name) {
        if (buffs.remove(name) != null) {
            invalidateStatCache();
        }
    }

    /**
     * Removes the buffs that ended by the given time and recalculates the stats if any did.
     */
    public void removeExpiredBuffs(long now) {
        if (buffs.values().removeIf(buff -> buff.isExpired(now))) {
            invalidateStatCache();
        }
    }

    /**
     * Drops every buff without recalculating the stats, as when the player leaves the server.
     */
    public void clearBuffs() {
        buffs.clear();
    }

    @SuppressWarnings("unchecked")
    public <T extends Equipment> Optional<T> getEquipment(EquipmentType type) {
        return Optional.ofNullable((T) equipment.get(type));
    }

    /**
     * Puts the equipment into its slot and marks it selected, unmarking the piece it replaces.
     */
    public void setEquipment(Equipment equipment) {
        Equipment previous = this.equipment.put(equipment.getEquipmentType(), equipment);
        if (previous != null && previous != equipment) {
            previous.setSelected(false);
        }
        equipment.setSelected(true);
        invalidateStatCache();
    }

    /**
     * Empties the slot and unmarks the piece that was in it.
     */
    public Optional<Equipment> removeEquipment(EquipmentType type) {
        Equipment removed = equipment.remove(type);
        if (removed != null) {
            removed.setSelected(false);
            invalidateStatCache();
        }
        return Optional.ofNullable(removed);
    }

    /**
     * Looks the ability up among the passive abilities of every worn piece of equipment.
     */
    @Override
    public Optional<PassiveAbility> getPassiveAbility(String abilityName) {
        return equipment.values().stream()
                .flatMap(item -> item.getPassiveAbilities().stream())
                .filter(ability -> ability.getName().equals(abilityName))
                .findFirst();
    }

    /**
     * @return the passive abilities of the given type of every worn piece of equipment
     */
    public <T extends PassiveAbility> List<T> getPassiveAbilities(Class<T> type) {
        return equipment.values().stream()
                .flatMap(item -> item.getPassiveAbilities().stream())
                .filter(type::isInstance)
                .map(type::cast)
                .toList();
    }

    public Optional<HiveSlot> getHiveSlot(int slotId) {
        return Optional.ofNullable(hiveSlots.get(slotId));
    }

    public Optional<Mob> getMob(String id) {
        return Optional.ofNullable(mobs.get(id));
    }

    /**
     * @return a snapshot of the player's own copies of the world's mobs followed by the mobs
     * summoned for them, safe to iterate while either changes
     */
    public List<Mob> getAllMobs() {
        List<Mob> all = new ArrayList<>(mobs.size() + summonedMobs.size());
        all.addAll(mobs.values());
        all.addAll(summonedMobs);
        return all;
    }

    @Override
    public SimulatorPlayerInventory createInventory() {
        return new BeeSwarmInventory();
    }

    @Override
    public SimulatorPlayerSettings createSettings() {
        return new BeeSwarmPlayerSettings();
    }

    @Override
    public SimulatorPlayerDocument<? extends SimulatorPlayer> toDocument() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.write(this);
        return document;
    }

}
