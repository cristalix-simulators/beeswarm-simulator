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
import org.bukkit.event.Listener;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.event.item.RepeatableUsableItemActivatesEvent;
import org.matswuuu.field.FieldService;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public final class GooManager implements Listener {

    UserRepository userRepository;
    FieldService fieldService;

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof Gumdrops gumdrops)) return;

        var user = event.getUser();
        useGumdrops(user, gumdrops);
    }

    @EventHandler
    public void onRepeatableUsableItemActivates(RepeatableUsableItemActivatesEvent event) {
        if (!(event.getItem() instanceof Gumdrops gumdrops)) return;

        var user = event.getUser();
        useGumdrops(user, gumdrops);
    }

    private void useGumdrops(User user, Gumdrops gumdrops) {
        if (gumdrop(user, 10, 10)) userRepository.changeItemAmount(user, gumdrops, -1);
    }

    public boolean gumdrop(User user, int radius, int amount) {
        if (fieldService.isOnField(user)) return false;

        var player = user.getPlayer();
        var loc = player.getLocation().clone().subtract(0, 1, 0);
        var blocks = Utils.getRelativeBlocks(loc.getBlock(), radius, amount, true, false, true);
        for (var b : blocks) {
            setGoo(b, b.getRelative(BlockFace.NORTH), b.getRelative(BlockFace.SOUTH),
                    b.getRelative(BlockFace.EAST), b.getRelative(BlockFace.WEST));
        }

        return true;
    }

    public void setGoo(Block... blocks) {
        for (var b : blocks) {
            var fb = fieldService.getFlowerBlock(b);
            if (fb != null) fb.setGoo();
        }
    }

}
