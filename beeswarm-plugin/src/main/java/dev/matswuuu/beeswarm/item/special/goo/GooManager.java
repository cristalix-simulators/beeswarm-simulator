package dev.matswuuu.beeswarm.item.special.goo;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.usable.Gumdrops;
import dev.matswuuu.beeswarm.event.user.item.usable.RepeatableUsableItemActivateEvent;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.game.sound.SoundManager;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Objects;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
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

        var vectors = blocks.stream()
                .map(b -> new Vector(b.getX(), b.getY() + RandomUtils.nextInt(4, 7), b.getZ()))
                .toList();
        ModTransferManager.get().send(MessageChannel.ITEM_GUMDROP_SPAWN, user, vectors);

        for (var b : blocks) {
            setGoo(4_000,
                    b,
                    b.getRelative(BlockFace.NORTH),
                    b.getRelative(BlockFace.SOUTH),
                    b.getRelative(BlockFace.EAST),
                    b.getRelative(BlockFace.WEST)
            );
        }

        return true;
    }

    public void setGoo(long time, Block... blocks) {
        var flowerBlocks = Arrays.stream(blocks)
                .map(fieldService::getFlowerBlock)
                .filter(Objects::nonNull)
                .toArray(FlowerBlock[]::new);
        setGoo(time, flowerBlocks);
    }

    public void setGoo(long time, FlowerBlock... blocks) {
        for (var block : blocks) {
            var id = blockIds[RandomUtils.nextInt(0, blockIds.length)];
            block.setGoo(id, time);
        }
    }

}
