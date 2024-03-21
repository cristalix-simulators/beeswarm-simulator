package org.matswuuu.structures.booster;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.events.structure.PlayerPressStructureEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.user.User;

import java.util.Random;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class BoosterManager implements StructureManager, Listener {
    FieldManager fieldManager;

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
                .toArray();

        val field = fields[random.nextInt(fields.length)];
        //Glitter.use(user, field, 1);
    }
}
