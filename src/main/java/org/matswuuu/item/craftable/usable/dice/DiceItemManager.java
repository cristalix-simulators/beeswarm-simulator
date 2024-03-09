package org.matswuuu.item.craftable.usable.dice;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.IOUtils;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.usable.boostitem.BoostItem;
import org.matswuuu.item.craftable.usable.glitter.GlitterManager;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Random;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class DiceItemManager {
    UserManager userManager;
    ItemManager itemManager;
    FieldManager fieldManager;
    GlitterManager glitterManager;

    @Inject
    public DiceItemManager(UserManager userManager, ItemManager itemManager,
                           FieldManager fieldManager, GlitterManager glitterManager) {
        this.userManager = userManager;
        this.itemManager = itemManager;
        this.fieldManager = fieldManager;
        this.glitterManager = glitterManager;

        try (val is = new FileInputStream(new File(CONFIG_PATH,"craftable/usable/diceItem.json"))) {
            val json = IOUtils.toString(is, StandardCharsets.UTF_8);
            val gson = new GsonBuilder()
                    .registerTypeAdapter(DiceItem.class, new DiceItem.Deserializer())
                    .create();
            val array = (JsonArray) gson.fromJson(json, JsonArray.class);

            for (val l : array) {
                val item = gson.fromJson(l, DiceItem.class);
                itemManager.addItem(item);
            }
        } catch (IOException ignore) {}

        ModTransfer.registerChannel(DiceItem.CHANNEL, (p, data) ->
                use(itemManager.getItem(data.readString()), p));
    }

    public void use(AbstractItem usableItem, Player player) {
        val user = userManager.getUser(player);
        val diceItem = (DiceItem) usableItem;
        val random = new Random();
        val fields = fieldManager.getFields().values().toArray();
        val field = (Field) fields[random.nextInt(fields.length)];

        glitterManager.use(user, field, diceItem.getPercent());
        userManager.removeItem(user, usableItem, 1);
    }
}