package org.matswuuu.item.special.goo;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.event.item.RepeatableUsableItemActivatesEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;

@GsonDeserializer(clazz = Gumdrops.class, files = {"gumdrops"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class GooManager implements Manager, JsonDeserializer<Gumdrops> {

    UserRepository userRepository;
    FieldManager fieldManager;

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof Gumdrops gumdrops)) return;

        val user = event.getUser();
        useGumdrops(user, gumdrops);
    }

    @EventHandler
    public void onRepeatableUsableItemActivates(RepeatableUsableItemActivatesEvent event) {
        if (!(event.getItem() instanceof Gumdrops gumdrops)) return;

        val user = event.getUser();
        useGumdrops(user, gumdrops);
    }

    private void useGumdrops(User user, Gumdrops gumdrops) {
        if (gumdrop(user, 10, 10)) userRepository.changeItemAmount(user, gumdrops, -1);
    }

    public boolean gumdrop(User user, int radius, int amount) {
        if (fieldManager.isOnField(user)) return false;

        val player = user.getPlayer();
        val loc = player.getLocation().clone().subtract(0, 1, 0);
        val blocks = Utils.getRelativeBlocks(loc.getBlock(), radius, amount, true, false, true);
        for (val b : blocks) {
            setGoo(b, b.getRelative(BlockFace.NORTH), b.getRelative(BlockFace.SOUTH),
                    b.getRelative(BlockFace.EAST), b.getRelative(BlockFace.WEST));
        }

        return true;
    }

    public void setGoo(Block... blocks) {
        for (val b : blocks) {
            val fb = fieldManager.getFlowerBlock(b);
            if (fb != null) fb.setGoo();
        }
    }

    @Override
    public Gumdrops deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = jsonObject.get("description").getAsString();

        return new Gumdrops(name, localizedName, description);
    }

}
