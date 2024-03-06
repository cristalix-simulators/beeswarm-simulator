package org.matswuuu.structures.booster;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.field.FieldManager;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

import java.nio.channels.Channel;
import java.util.Arrays;
import java.util.Random;
import java.util.stream.Collectors;

@Manager
@Singleton
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class BoosterManager implements StructureManager {
    private final UserManager userManager;
    private final FieldManager fieldManager;

    @Override
    public void press(Player player, Structure structure) {
        val booster = (Booster) structure;
        val user = userManager.getUser(player);

        StructureManager.super.press(user, structure.getKey());

        val random = new Random();
        val fields = fieldManager.getFields().values().stream()
                .filter(f -> f.getFieldColor().equals(booster.getColor()))
                .toArray();

        val field = fields[random.nextInt(fields.length)];
        //Glitter.use(user, field, 1);
    }
}
