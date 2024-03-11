package org.matswuuu.item.craftable.usable.glitter;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.apache.commons.io.IOUtils;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.usable.FieldEffect;
import org.matswuuu.item.craftable.usable.dice.DiceItem;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GlitterManager {
    public static final String EFFECT_NAME = "FIELD_BOOST";
    private static final double duration = 60 * 15;

    UserManager userManager;
    ItemManager itemManager;
    FieldManager fieldManager;

    @Inject
    public GlitterManager(UserManager userManager, ItemManager itemManager,
                           FieldManager fieldManager) {
        this.userManager = userManager;
        this.itemManager = itemManager;
        this.fieldManager = fieldManager;
//
//        try (val is = new FileInputStream(new File(CONFIG_PATH,"craftable/usable/glitter.json"))) {
//            val json = IOUtils.toString(is, StandardCharsets.UTF_8);
//            val gson = new GsonBuilder()
//                    .registerTypeAdapter(Glitter.class, new Glitter.Deserializer())
//                    .create();
//            val array = (JsonArray) gson.fromJson(json, JsonArray.class);
//
//            for (val l : array) {
//                val item = gson.fromJson(l, Glitter.class);
//                itemManager.addItem(item);
//            }
//        } catch (IOException ignore) {}

        ModTransfer.registerChannel(DiceItem.CHANNEL, (p, data) ->
                use(itemManager.getItem(data.readString()), p));
    }

    public void use(User user, Field field, double percent) {
        val player = user.getPlayer();

        val buffs = new HashMap<Stats, Double>(){{
            put(Stats.POLLEN, percent);
        }};

        val effects = user.getEffects();
        if (effects.containsKey(EFFECT_NAME)) effects.get(EFFECT_NAME).remove(user);
//        effects.put(EFFECT_NAME,
//                new FieldEffect(EFFECT_NAME, buffs, duration, 0, field, player));

        val area = field.getArea();
        for (val fb : area)
            fb.setBoostPercent(percent);

        new ModTransfer()
                .writeString(EFFECT_NAME)
                .writeString(field.getName() + "_field")
                .writeInt((int) (percent * 100))
                .writeDouble(duration)
                .send("bss:add_effect", player);
    }

    private void use(AbstractItem item, Player player) {
        val glitter = (Glitter) item;
        val user = userManager.getUser(player);
        val location = player.getLocation().clone().subtract(0, 1, 0);

        val field = fieldManager.getField(location.getBlock());
        if (field == null) {
            Anime.killboardMessage(player, "§cВы должны находиться на поле!");
            return;
        }

        use(user, field, glitter.getPercent());
        userManager.removeItem(user, item, 1);
    }
}
