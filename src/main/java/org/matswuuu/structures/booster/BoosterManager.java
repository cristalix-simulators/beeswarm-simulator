package org.matswuuu.structures.booster;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.item.craftable.usable.fieldboost.FieldBoostItem;
import org.matswuuu.item.craftable.usable.fieldboost.FieldEffectManager;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.events.structure.PlayerPressStructureEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.user.User;

import java.util.HashMap;
import java.util.Random;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class BoosterManager implements StructureManager, Listener {
    FieldManager fieldManager;
    FieldEffectManager fieldEffectManager;

    @EventHandler
    public void onPlayerPressStructure(PlayerPressStructureEvent event) {
        val player = event.getPlayer();
        val structure = event.getStructure();

        if (!(structure instanceof Booster booster)) return;

        User user = player.getBungeePlayer();

        StructureManager.super.press(user, structure.getKey());

        val random = new Random();
        val fields = fieldManager.getFields().values().stream()
                .filter(f -> f.getFieldColor().equals(booster.getColor()))
                .toList();

        val field = fields.get(random.nextInt(fields.size()));
        val boost = new FieldBoostItem("", "", "", "", new HashMap<>(), 60 * 15, 1, 1);
        fieldEffectManager.execute(user, field, boost);
    }
}
