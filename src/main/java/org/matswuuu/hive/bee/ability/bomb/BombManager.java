package org.matswuuu.hive.bee.ability.bomb;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.Utils;
import org.matswuuu.field.FieldManager;
import org.matswuuu.utils.annotations.GsonDeserializer;
import ru.cristalix.core.i18n.I18n;

import java.lang.reflect.Type;

@GsonDeserializer(clazz = Bomb.class, files = {"bomb"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class BombManager implements Manager, JsonDeserializer<Bomb> {

    UserManager userManager;
    FieldManager fieldManager;
    BeeManager beeManager;
    BoostItemManager boostItemManager;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof Bomb bomb)) return;

        val user = event.getUser();
        val mid = event.getFlowerBlock();
        if (mid == null) return;
        val bombColor = bomb.getColor();

        val radius = (int) (Math.sqrt(bomb.getPollenBlocks()) / 2);
        val x = mid.getX();
        val y = mid.getY();
        val z = mid.getZ();
        val loc1 = new Location(mid.getWorld(), x + radius, y, z + radius);
        val loc2 = new Location(mid.getWorld(), x - radius, y, z - radius);

        val collected = user.getStats().get(Stats.BOMB_POLLEN) *
                (bomb.getPollenAmount() * beeManager.getAverage(user));
        for (val l : Utils.getVolume(loc1, loc2)) {
            val fb = fieldManager.getFlowerBlock(l.getBlock());
            if (fb == null) continue;

            fb.decrease();
            if ((bombColor == Field.FlowerColor.ANY) || (bombColor == fb.getColor()))
                userManager.collectPollen(user, fb, collected);
        }

        boostItemManager.execute(user, bomb);
    }

    @Override
    public Bomb deserialize(JsonElement json, Type type,
                            JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val pollenAmount = jsonObject.get("pollenAmount").getAsInt();
        val pollenBlocks = jsonObject.get("pollenBlocks").getAsInt();
        val description = I18n.of(jsonObject.get("description").getAsString(), pollenAmount, pollenBlocks);
        val color = Field.FlowerColor.valueOf(
                jsonObject.get("color").getAsString());

        return new Bomb(name, localizedName, description, pollenAmount, pollenBlocks, color);
    }

}
