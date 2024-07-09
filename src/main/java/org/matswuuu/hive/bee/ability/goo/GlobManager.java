package org.matswuuu.hive.bee.ability.goo;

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
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.item.special.goo.GooManager;
import org.matswuuu.utils.Utils;

import java.lang.reflect.Type;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class GlobManager implements Manager, JsonDeserializer<Glob> {

    GooManager gooManager;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof Glob)) return;

        var user = event.getUser();
        var player = user.getPlayer();
        var radius = 3;
        var loc = player.getLocation().clone().subtract(0, 1, 0);
        var pos1 = loc.clone().add(radius, 0, radius);
        var pos2 = loc.clone().add(-radius, 0, -radius);

        var blocks = Utils.getVolume(pos1, pos2);
        blocks.removeFirst();
        blocks.remove(radius * 2 - 1);
        blocks.removeLast();
        blocks.remove(blocks.size() - radius * 2);

        gooManager.setGoo(blocks.stream()
                .map(Location::getBlock).toArray(Block[]::new));
    }

    @Override
    public Glob deserialize(JsonElement json, Type type,
                            JsonDeserializationContext context) {
        var jsonObject = json.getAsJsonObject();

        var name = jsonObject.get("name").getAsString();
        var localizedName = jsonObject.get("localizedName").getAsString();
        var description = jsonObject.get("description").getAsString();

        return new Glob(name, localizedName, description);
    }

}