package dev.matswuuu.beeswarm.field.flower.state;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.usable.Gumdrops;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.field.flower.FlowerStateHandler;
import dev.matswuuu.beeswarm.field.flower.data.FlowerStateData;
import dev.matswuuu.beeswarm.field.flower.data.GooStateData;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.game.sound.SoundManager;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GooService implements FlowerStateHandler<GooStateData> {

    SoundManager soundManager;
    FieldService fieldService;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<Gumdrops> event) {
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

    public void setGoo(long time, Collection<Location> locations) {
        var flowerBlocks = locations.stream()
                .map(fieldService::getFlowerBlock)
                .filter(Objects::nonNull)
                .toArray(FlowerBlock[]::new);
        setGoo(time, flowerBlocks);
    }

    public void setGoo(long millis, FlowerBlock... blocks) {
        var removeTime = System.currentTimeMillis() + millis;
        for (var block : blocks) {
            var id = GooStateData.IDS[RandomUtils.nextInt(0, GooStateData.IDS.length)];
            var gooData = new GooStateData(removeTime, id);
            block.setState(gooData);
        }
    }

    @Override
    public Class<? extends FlowerStateData> getTargetClass() {
        return GooStateData.class;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void removeState(FlowerBlock flowerBlock, GooStateData stateData) {
        var block = flowerBlock.getUnderBlock();
        flowerBlock.removeUnderBlockState(block.getType(), block.getData());
    }

}
