package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost;

import dev.matswuuu.beeswarm.effect.EffectContainer;
import dev.matswuuu.beeswarm.event.user.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.item.craftable.usable.boostitem.BoostItemManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class FieldEffectManager implements Listener {

    BoostItemManager boostItemManager;
    BeeSwarmWorldService beeSwarmWorldService;
    List<Field> fields;

    private void send(User user, FieldEffectContainer container) {
//        var name = container.getEffect().getEffectName();
//        var amount = boostItemService.getUserEffects(user).get(name).getAmount();
//        var player = user.getPlayer();
//        var playerWorld = player.getWorld();
//
//        var outData = new AdvancedModTransfer()
//                .writeString(name)
//                .writeInt(amount)
//                .writeLong(container.getStart())
//                .writeLong(container.getEnd());
//
//        for (var field : container.getFields()) {
//            outData.writeString(field.getName() + "_field");
//
//            var fieldWorld = beeSwarmWorldService.getWorldData(field.getWorld()).getWorld();
//            if (fieldWorld.equals(playerWorld)) addParticles(field, user);
//        }
//
//        outData.send("bss:add_effects", user);
    }

    public void execute(User user, List<Field> fields, FieldBoostItem fieldBoostItem) {
        var effectName = fieldBoostItem.getEffectName();

        var effects = boostItemManager.getUserEffects(user);
        if (effects.containsKey(effectName)) remove(user, effects.get(effectName));

        var container = new FieldEffectContainer(fieldBoostItem, fields);
        container.setAmount((int) (fieldBoostItem.getPercent() * 100));
        effects.put(effectName, container);

        var uuid = user.getId();
        for (var field : fields) {
            var fieldBoost = field.getBoostPercent();
            fieldBoost.putIfAbsent(uuid, new HashMap<>());
            fieldBoost.get(uuid).put(effectName, fieldBoostItem.getPercent());
        }

        send(user, container);
    }

    public void remove(User user, EffectContainer container) {
        var fieldContainer = ((FieldEffectContainer) container);
        var effectName = fieldContainer.getEffect().getEffectName();
        var player = user.getPlayer();
        var effects = boostItemManager.getUserEffects(user);

        effects.remove(effectName);

        var fields = fieldContainer.getFields();
        var uuid = user.getId();
        for (var field : fields) {
            var map = field.getBoostPercent().get(uuid);
            map.remove(effectName);

            new AdvancedModTransfer()
                    .writeString(effectName)
                    .send("bss:remove_effect", player);

            if (map.isEmpty()) removeParticles(field, user);
        }
    }

    @EventHandler
    public void onUserJoin(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var uuid = user.getId();

        var effects = boostItemManager.getActive().get(uuid);
        if (effects != null) {
            for (var e : effects.values())
                if (e instanceof FieldEffectContainer container)
                        send(user, container);
        }
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
//        var player = event.getPlayer();
//        var playerWorld = beeSwarmWorldService.getWorldData(player.getWorld());
//        var playerFields = fields.stream()
//                .filter(f -> f.getWorld().equals(playerWorld.getWorldName()))
//                .toList();
//
//        User user = player.getBungeePlayer();
//        var containers = boostItemService.getUserEffects(user).values().stream()
//                .filter(e -> e instanceof FieldEffectContainer)
//                .toList();
//
//        for (var container : containers) {
//            var fieldContainer = ((FieldEffectContainer) container);
//
//            for (var field : fieldContainer.getFields()) {
//                if (playerFields.contains(field)) addParticles(field, user);
//                else removeParticles(field, user);
//            }
//        }
    }

    private void addParticles(Field field, User user) {
        var aabb = field.getBb();
//        var pos1 = aabb.getMin();
//        var pos2 = aabb.getMax();
//
//        new AdvancedModTransfer()
//                .writeString(field.getName())
//                .writeDouble(pos1.getX())
//                .writeDouble(pos1.getZ())
//                .writeDouble(pos2.getX())
//                .writeDouble(pos2.getZ())
//                .writeDouble(pos1.getY())
//                .send("bss:field_boost_add", user);
    }

    private void removeParticles(Field field, User user) {
        new AdvancedModTransfer()
                .writeString(field.getName())
                .send("bss:field_boost_rem", user);
    }

    @EventHandler
    public void onUserEffectEnds(UserEffectEndEvent event) {
        var container = event.getEffectContainer();
        if (container.getClass() != FieldEffectContainer.class) return;

        var user = event.getGamePlayer();

        remove(user, container);
    }

}
