package org.matswuuu.item.craftable.usable.fieldboost;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.val;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.effect.Effect;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.effect.EffectManager;
import org.matswuuu.event.item.UserEffectEndsEvent;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class FieldEffectManager implements EffectManager, Listener {

    WorldsManager worldsManager;
    FieldManager fieldManager;

    @Override
    public void execute(User user, Effect effect) {}

    @Override
    public EffectContainer update(User user, EffectContainer container) {
        return container;
    }

    @Override
    public void remove(User user, EffectContainer container) {
        val fieldContainer = ((FieldEffectContainer) container);
        val effectName = fieldContainer.getEffect().getEffectName();
        val player = user.getPlayer();
        val effects = user.getEffects();

        effects.remove(effectName);

        val field = fieldContainer.getField();
        field.getBoostPercent().remove(user.getUuid());

        new UserModTransfer()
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

        new UserModTransfer()
                .writeString(fieldBoostItem.getEffectName())
                .writeString(field.getName() + "_field")
                .writeInt((int) (percent * 100))
                .writeDouble(duration)
                .send("bss:add_effect", user);

        val player = user.getPlayer();
        val fieldWorld = Bukkit.getWorld(field.getWorld());
        val playerWorld = player.getWorld();

        if (fieldWorld.equals(playerWorld))
            addParticles(field, user);
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();
        val pWorld = worldsManager.getWorld(player.getWorld());
        val fields = fieldManager.getFields().values().stream()
                .filter(f -> f.getWorld().equals(pWorld.getWorldName()))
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
        val pos1 = field.getPos1();
        val pos2 = field.getPos2();

        new UserModTransfer()
                .writeString(field.getName())
                .writeInt(pos1[0])
                .writeInt(pos1[2])
                .writeInt(pos2[0])
                .writeInt(pos2[2])
                .writeInt(pos1[1])
                .send("bss:field_boost_add", user);
    }

    private void removeParticles(Field field, User user) {
        new UserModTransfer()
                .writeString(field.getName())
                .send("bss:field_boost_rem", user);
    }

    @EventHandler
    public void onUserEffectEnds(UserEffectEndsEvent event) {
        val container = event.getEffectContainer();
        if (container.getClass() != FieldEffectContainer.class) return;

        val user = event.getUser();

        remove(user, container);
    }

}
