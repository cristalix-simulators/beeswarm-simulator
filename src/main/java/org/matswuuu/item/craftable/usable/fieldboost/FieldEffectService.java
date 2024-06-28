package org.matswuuu.item.craftable.usable.fieldboost;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.val;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemService;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.event.item.UserEffectEndEvent;
import org.matswuuu.field.Field;
import org.matswuuu.world.BeeSwarmWorldService;
import org.matswuuu.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class FieldEffectService implements Manager {

    BoostItemService boostItemService;
    BeeSwarmWorldService beeSwarmWorldService;
    List<Field> fields;

    private void send(User user, FieldEffectContainer container) {
//        val name = container.getEffect().getEffectName();
//        val amount = boostItemService.getUserEffects(user).get(name).getAmount();
//        val player = user.getPlayer();
//        val playerWorld = player.getWorld();
//
//        val outData = new AdvancedModTransfer()
//                .writeString(name)
//                .writeInt(amount)
//                .writeLong(container.getStart())
//                .writeLong(container.getEnd());
//
//        for (val field : container.getFields()) {
//            outData.writeString(field.getName() + "_field");
//
//            val fieldWorld = beeSwarmWorldService.getWorldData(field.getWorld()).getWorld();
//            if (fieldWorld.equals(playerWorld)) addParticles(field, user);
//        }
//
//        outData.send("bss:add_effects", user);
    }

    public void execute(User user, List<Field> fields, FieldBoostItem fieldBoostItem) {
        val effectName = fieldBoostItem.getEffectName();

        val effects = boostItemService.getUserEffects(user);
        if (effects.containsKey(effectName)) remove(user, effects.get(effectName));

        val container = new FieldEffectContainer(fieldBoostItem, fields);
        container.setAmount((int) (fieldBoostItem.getPercent() * 100));
        effects.put(effectName, container);

        val uuid = user.getUuid();
        for (val field : fields) {
            val fieldBoost = field.getBoostPercent();
            fieldBoost.putIfAbsent(uuid, new HashMap<>());
            fieldBoost.get(uuid).put(effectName, fieldBoostItem.getPercent());
        }

        send(user, container);
    }

    public void remove(User user, EffectContainer container) {
        val fieldContainer = ((FieldEffectContainer) container);
        val effectName = fieldContainer.getEffect().getEffectName();
        val player = user.getPlayer();
        val effects = boostItemService.getUserEffects(user);

        effects.remove(effectName);

        val fields = fieldContainer.getFields();
        val uuid = user.getUuid();
        for (val field : fields) {
            val map = field.getBoostPercent().get(uuid);
            map.remove(effectName);

            new AdvancedModTransfer()
                    .writeString(effectName)
                    .send("bss:remove_effect", player);

            if (map.isEmpty()) removeParticles(field, user);
        }
    }

    @EventHandler
    public void onUserJoin(UserJoinEvent event) {
        val user = event.getUser();
        val uuid = user.getUuid();

        val effects = boostItemService.getActive().get(uuid);
        if (effects != null) {
            for (val e : effects.values())
                if (e instanceof FieldEffectContainer container)
                        send(user, container);
        }
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
//        val player = event.getPlayer();
//        val playerWorld = beeSwarmWorldService.getWorldData(player.getWorld());
//        val playerFields = fields.stream()
//                .filter(f -> f.getWorld().equals(playerWorld.getWorldName()))
//                .toList();
//
//        User user = player.getBungeePlayer();
//        val containers = boostItemService.getUserEffects(user).values().stream()
//                .filter(e -> e instanceof FieldEffectContainer)
//                .toList();
//
//        for (val container : containers) {
//            val fieldContainer = ((FieldEffectContainer) container);
//
//            for (val field : fieldContainer.getFields()) {
//                if (playerFields.contains(field)) addParticles(field, user);
//                else removeParticles(field, user);
//            }
//        }
    }

    private void addParticles(Field field, User user) {
        val aabb = field.getAabb();
        val pos1 = aabb.getMin();
        val pos2 = aabb.getMax();

        new AdvancedModTransfer()
                .writeString(field.getName())
                .writeDouble(pos1.getX())
                .writeDouble(pos1.getZ())
                .writeDouble(pos2.getX())
                .writeDouble(pos2.getZ())
                .writeDouble(pos1.getY())
                .send("bss:field_boost_add", user);
    }

    private void removeParticles(Field field, User user) {
        new AdvancedModTransfer()
                .writeString(field.getName())
                .send("bss:field_boost_rem", user);
    }

    @EventHandler
    public void onUserEffectEnds(UserEffectEndEvent event) {
        val container = event.getEffectContainer();
        if (container.getClass() != FieldEffectContainer.class) return;

        val user = event.getUser();

        remove(user, container);
    }

}
