package org.matswuuu.item.craftable.usable.glitter;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.val;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.effect.Effect;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.effect.EffectManager;
import org.matswuuu.effect.EffectManagerImpl;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.Arrays;
import java.util.stream.Collectors;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class FieldEffectManager implements EffectManager {
    WorldsManager worldsManager;
    FieldManager fieldManager;
    EffectManagerImpl effectManager;

    @Override
    public void execute(User user, Effect effect) {
        effectManager.execute(user, effect);
    }

    @Override
    public EffectContainer update(EffectContainer container, User user) {
        return container;
    }

    @Override
    public void remove(User user, Effect effect) {
        val name = effect.getName();
        user.getEffects().remove(name);

        val player = user.getPlayer();
        new ModTransfer()
                .writeString(name)
                .send("bss:remove_effect", player);

        val container = (FieldEffectContainer) user.getEffects().get(name);
        val field = container.getField();

        val area = field.getArea();
        for (val fb : area)
            fb.setBoostPercent(0);

        val pos1 = field.getPos1();
        new ModTransfer()
                .writeInt(pos1[0])
                .writeInt(pos1[1])
                .writeInt(pos1[2])
                .send("bss:field_boost_rem", player);
    }

    public void controlParticles(Player player, FieldEffectContainer effectContainer) {
        val pWorld = worldsManager.getLocationWorld(player.getWorld());
        val fields = fieldManager.getFields().values().stream()
                .filter(f -> f.getWorld().equals(pWorld))
                .toList();

        val field = effectContainer.getField();
        val pos1 = field.getPos1();
        val pos2 = field.getPos2();

        if (fields.contains(field))
            new ModTransfer()
                    .writeInt(pos1[0])
                    .writeInt(pos1[2])
                    .writeInt(pos2[0])
                    .writeInt(pos2[2])
                    .writeInt(pos1[1])
                    .send("bss:field_boost_add", player);
        else
            new ModTransfer()
                    .writeInt(pos1[0])
                    .writeInt(pos1[1])
                    .writeInt(pos1[2])
                    .send("bss:field_boost_rem", player);
    }
}
