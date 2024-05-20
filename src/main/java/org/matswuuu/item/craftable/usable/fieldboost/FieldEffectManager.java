package org.matswuuu.item.craftable.usable.fieldboost;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.val;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.event.item.UserEffectEndEvent;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.world.WorldManager;
import org.matswuuu.user.User;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class FieldEffectManager implements Manager {

    WorldManager worldManager;
    FieldManager fieldManager;

    public void remove(User user, EffectContainer container) {
        val fieldContainer = ((FieldEffectContainer) container);
        val effectName = fieldContainer.getEffect().getEffectName();
        val player = user.getPlayer();
        val effects = user.getEffects();

        effects.remove(effectName);

        val field = fieldContainer.getField();
        field.getBoostPercent().remove(user.getUuid());

        new AdvancedModTransfer()
                .writeString(effectName)
                .send("bss:remove_effect", player);

        removeParticles(field, user);
    }

    public void execute(User user, Field field, FieldBoostItem fieldBoostItem) {
        val percent = fieldBoostItem.getPercent();
        val duration = fieldBoostItem.getDuration();
        val effectName = fieldBoostItem.getEffectName();

        val effects = user.getEffects();
        val container = effects.get(effectName);
        if (container != null)
            remove(user, container);

        effects.put(effectName, new FieldEffectContainer(fieldBoostItem, field));

        field.getBoostPercent().put(user.getUuid(), percent);

        new AdvancedModTransfer()
                .writeString(fieldBoostItem.getEffectName())
                .writeString(field.getName() + "_field")
                .writeInt((int) (percent * 100))
                .writeDouble(duration)
                .send("bss:add_effect", user);

        val player = user.getPlayer();
        val fieldWorld = worldManager.getWorldData(field.getWorld()).getWorld();
        val playerWorld = player.getWorld();

        if (fieldWorld.equals(playerWorld))
            addParticles(field, user);
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();
        val pWorld = worldManager.getWorldData(player.getWorld());
        val fields = fieldManager.getFields().values().stream()
                .filter(f -> f.getWorld().equals(pWorld.worldName()))
                .toList();

        val containers = user.getEffects().values().stream()
                .filter(e -> e instanceof FieldEffectContainer)
                .toList();

        for (val container : containers) {
            val field = ((FieldEffectContainer) container).getField();

            if (fields.contains(field))
                addParticles(field, user);
            else
                removeParticles(field, user);
        }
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
