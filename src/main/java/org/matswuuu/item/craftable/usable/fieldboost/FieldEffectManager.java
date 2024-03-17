package org.matswuuu.item.craftable.usable.fieldboost;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.val;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.matswuuu.BeeSwarm;
import org.matswuuu.annotations.Manager;
import org.matswuuu.effect.Effect;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.effect.EffectManager;
import org.matswuuu.effect.EffectTimer;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.craftable.usable.fieldboost.glitter.Glitter;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class FieldEffectManager implements EffectManager, Listener {
    BeeSwarm beeSwarm;
    UserManager userManager;
    WorldsManager worldsManager;
    FieldManager fieldManager;

    @Inject
    public FieldEffectManager(BeeSwarm beeSwarm, UserManager userManager,
                              WorldsManager worldsManager, FieldManager fieldManager) {
        this.beeSwarm = beeSwarm;
        this.userManager = userManager;
        this.worldsManager = worldsManager;
        this.fieldManager = fieldManager;

        new EffectTimer(userManager, this::remove)
                .runTaskTimer(beeSwarm, 0, 20);
    }

    @Override
    public void execute(User user, Effect effect) {}

    @Override
    public EffectContainer update(EffectContainer container, User user) {
        return container;
    }

    @Override
    public void remove(EffectContainer container, User user) {
        val fContainer = ((FieldEffectContainer) container);
        val effectName = fContainer.getEffect().getEffectName();
        val player = user.getPlayer();
        val effects = user.getEffects();

        effects.remove(effectName);

        val field = fContainer.getField();
        field.getBoostPercent().remove(user.getUuid());

        new ModTransfer()
                .writeString(effectName)
                .send("bss:remove_effect", player);

        removeParticles(field, player);
    }

    public void execute(User user, Field field, FieldBoostItem fieldBoostItem) {
        val player = user.getPlayer();
        val percent = fieldBoostItem.getPercent();
        val duration = fieldBoostItem.getDuration();
        val effectName = fieldBoostItem.getEffectName();

        val effects = user.getEffects();
        val container = effects.get(effectName);
        if (container != null)
            remove(container, user);

        effects.put(effectName, new FieldEffectContainer(fieldBoostItem, field));

        field.getBoostPercent().put(user.getUuid(), percent);

        new ModTransfer()
                .writeString(fieldBoostItem.getEffectName())
                .writeString(field.getName() + "_field")
                .writeInt((int) (percent * 100))
                .writeDouble(duration)
                .send("bss:add_effect", player);

        val fWorld = worldsManager.getLocationWorld(
                field.getWorld()).getWorld();
        val pWorld = player.getWorld();

        if (fWorld.equals(pWorld))
            addParticles(field, player);
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        val player = event.getPlayer();
        val user = userManager.getUser(player);
        val pWorld = worldsManager.getLocationWorld(player.getWorld());
        val fields = fieldManager.getFields().values().stream()
                .filter(f -> f.getWorld().equals(pWorld.getWorldName()))
                .toList();

        val containers = user.getEffects().values().stream()
                .filter(e -> e instanceof FieldEffectContainer)
                .toList();

        for (val container : containers) {
            val field = ((FieldEffectContainer) container).getField();

            if (fields.contains(field)) addParticles(field, player);
            else removeParticles(field, player);
        }
    }

    private void addParticles(Field field, Player player) {
        val pos1 = field.getPos1();
        val pos2 = field.getPos2();

        new ModTransfer()
                .writeString(field.getName())
                .writeInt(pos1[0])
                .writeInt(pos1[2])
                .writeInt(pos2[0])
                .writeInt(pos2[2])
                .writeInt(pos1[1])
                .send("bss:field_boost_add", player);
    }

    private void removeParticles(Field field, Player player) {
        new ModTransfer()
                .writeString(field.getName())
                .send("bss:field_boost_rem", player);
    }
}
