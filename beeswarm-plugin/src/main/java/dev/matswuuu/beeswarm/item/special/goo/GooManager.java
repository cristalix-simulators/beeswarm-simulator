package dev.matswuuu.beeswarm.item.special.goo;

import dev.matswuuu.beeswarm.event.user.item.usable.RepeatableUsableItemActivateEvent;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class GooManager implements Listener {

    UserRepository userRepository;
    FieldService fieldService;

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof Gumdrops gumdrops)) return;

        var user = event.getGamePlayer();
        useGumdrops(user, gumdrops);
    }

    @EventHandler
    public void onRepeatableUsableItemActivates(RepeatableUsableItemActivateEvent event) {
        if (!(event.getItem() instanceof Gumdrops gumdrops)) return;

        var user = event.getGamePlayer();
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
