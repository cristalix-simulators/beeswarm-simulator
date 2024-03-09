package org.matswuuu.structures.booster;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.shopitem.sprinkler.Sprinkler;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.structures.StructureManagerImpl;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.Badge;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

import java.lang.reflect.Type;
import java.nio.channels.Channel;
import java.util.Arrays;
import java.util.Random;
import java.util.stream.Collectors;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BoosterManager implements StructureManager {
    WorldsManager worldsManager;
    StructureManagerImpl structureManager;
    UserManager userManager;
    FieldManager fieldManager;

    @Inject
    public BoosterManager(WorldsManager worldsManager, FieldManager fieldManager,
                          StructureManagerImpl structureManager, UserManager userManager) {
        this.worldsManager = worldsManager;
        this.structureManager = structureManager;
        this.userManager = userManager;
        this.fieldManager = fieldManager;

        ModTransfer.registerChannel("bss:press_booster", (p, data) ->
                press(p, worldsManager.getStructure(data.readUUID())));
    }


    @Override
    public void press(Player player, Structure structure) {
        if (structureManager.checkCooldown(player, structure)) return;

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
