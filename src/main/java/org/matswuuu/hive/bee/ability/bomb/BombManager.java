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
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemService;
import org.matswuuu.user.data.Stats;
import org.matswuuu.user.UserService;
import org.matswuuu.utils.Utils;
import org.matswuuu.field.FieldService;
import ru.cristalix.core.i18n.I18n;

import java.lang.reflect.Type;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class BombManager implements Manager, JsonDeserializer<Bomb> {

    UserService userService;
    FieldService fieldService;
    BeeService beeService;
    BoostItemService boostItemService;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof Bomb bomb)) return;

        var user = event.getUser();
        var mid = event.getFlowerBlock().getLocation();
        if (mid == null) return;
        var bombColor = bomb.getColor();

        var radius = (int) (Math.sqrt(bomb.getPollenBlocks()) / 2);
        var world = mid.getWorld();
        var x = mid.getX();
        var y = mid.getY();
        var z = mid.getZ();
        var loc1 = new Location(world, x + radius, y, z + radius);
        var loc2 = new Location(world, x - radius, y, z - radius);

        var collected = user.getStats().get(Stats.BOMB_POLLEN) *
                (bomb.getPollenAmount() * beeService.getAverage(user));
        for (var l : Utils.getVolume(loc1, loc2)) {
            var fb = fieldService.getFlowerBlock(l.getBlock());
            if (fb == null) continue;

            fb.decrease();
            if ((bombColor == Field.FlowerColor.ANY) || (bombColor == fb.getColor()))
                userService.collectPollen(user, fb, collected);
        }

        boostItemService.execute(user, bomb);
    }

    @Override
    public Bomb deserialize(JsonElement json, Type type,
                            JsonDeserializationContext context) {
        var jsonObject = json.getAsJsonObject();

        var name = jsonObject.get("name").getAsString();
        var localizedName = jsonObject.get("localizedName").getAsString();
        var pollenAmount = jsonObject.get("pollenAmount").getAsInt();
        var pollenBlocks = jsonObject.get("pollenBlocks").getAsInt();
        var description = I18n.of(jsonObject.get("description").getAsString(), pollenAmount, pollenBlocks);
        var color = Field.FlowerColor.valueOf(
                jsonObject.get("color").getAsString());

        return new Bomb(name, localizedName, description, pollenAmount, pollenBlocks, color);
    }

}
