package dev.matswuuu.beeswarm.item.special.goo;

import dev.matswuuu.beeswarm.event.user.item.usable.RepeatableUsableItemActivateEvent;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.game.sound.SoundManager;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class GooManager {

    byte[] blockIds = new byte[]{2, 5, 10};
    SoundManager soundManager;
    FieldService fieldService;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<Gumdrops> event) {
        if (!gumdrop(event.getGamePlayer(), 10, 10)) event.setAmount(0);
    }

    @GenericEventHandler
    public void onRepeatableUsableItemActivates(RepeatableUsableItemActivateEvent<Gumdrops> event) {
        if (!gumdrop(event.getGamePlayer(), 10, 10)) event.setAmount(0);
    }

    public boolean gumdrop(User user, int radius, int amount) {
        if (fieldService.verifyOnField(user) == null) return false;
        var player = user.getPlayer();

        soundManager.playSound(player, "gumdrop");

        var loc = player.getLocation();
        var blocks = Utils.getRelativeBlocks(loc.getBlock(), radius, amount, true, false, true);
        for (var b : blocks) {
            setGoo(b, b.getRelative(BlockFace.NORTH), b.getRelative(BlockFace.SOUTH),
                    b.getRelative(BlockFace.EAST), b.getRelative(BlockFace.WEST));
        }

        return true;
    }

    public void setGoo(Block... blocks) {
        var random = new Random();
        for (var b : blocks) {
            var id = blockIds[random.nextInt(blockIds.length)];
            var fb = fieldService.getFlowerBlock(b);
            if (fb != null) fb.setGoo(id);
        }
    }

}
