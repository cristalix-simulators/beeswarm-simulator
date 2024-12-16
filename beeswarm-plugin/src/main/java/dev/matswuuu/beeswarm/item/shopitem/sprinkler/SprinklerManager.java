package dev.matswuuu.beeswarm.item.shopitem.sprinkler;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.data.world.construction.sprinkler.SprinklerConstruction;
import dev.matswuuu.beeswarm.event.construction.ConstructionCreatedEvent;
import dev.matswuuu.beeswarm.event.construction.ConstructionRemovedEvent;
import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.BlockUtil;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.util.boundingbox.AxisAlignedBB;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.util.Vector;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SprinklerManager {

    FieldService fieldService;
    Map<String, BoundingBox> uniqueBoundingBoxes;

    public void place(User user) {
        var sprinkler = (Sprinkler) user.getEquipment().get(Equipment.SPRINKLER);

        if (sprinkler == null) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_FIELD_SPRINKLER_NO_SPRINKLER);
            return;
        }

        var player = user.getPlayer();
        var playerMid = player.getLocation();

        var field = fieldService.getField(user);
        var flowerBlock = fieldService.getFlowerBlock(playerMid);

        if (field == null || flowerBlock == null) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_FIELD_NOTIFICATION_MUST_BE_ON_THE_FIELD);
            return;
        }

        if (field.getFieldColor() == Field.FieldColor.INFINITIVE) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_FIELD_NOTIFICATION_CAN_NOT_USE_HERE);
            return;
        }


        var constructions = sprinkler.getConstructions();
        if (checkDistance(sprinkler, playerMid)) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_FIELD_SPRINKLER_TOO_CLOSE);
            return;
        }

        player.teleport(playerMid.clone().add(playerMid.getDirection().setY(0).multiply(5)));

        var blocks = copyBlocks(flowerBlock, sprinkler);
        var construction =  new SprinklerConstruction(
                    flowerBlock.getBlock().getWorld(), blocks, user.getId(), flowerBlock);
        new ConstructionCreatedEvent(construction).callEvent();

        constructions.add(construction);
// todo: send updated sprinkler stats to client

        var userStats = user.getStats();
        if (constructions.size() > userStats.get(Stats.SPRINKLER_COUNT)) {
            new ConstructionRemovedEvent(constructions.removeFirst(),
                    ConstructionRemovedEvent.RemoveCause.CUSTOM).callEvent();
        }

        ModTransferManager.get().send(ModTransferChannel.PLACE_SPRINKLER, user,
            field.getWorld(),
            (double) playerMid.getBlockX(),
            (double) playerMid.getBlockY(),
            (double) playerMid.getBlockZ(),
            userStats.get(Stats.SPRINKLER_RATE).intValue()
        );
    }

    private boolean checkDistance(Sprinkler sprinkler, Location sprinklerLocation) {
        for (var sprinklerBlock : sprinkler.getConstructions()) {
            var loc1 = sprinklerBlock.getFlowerBlock().getLocation();
            if (loc1.getWorld().equals(sprinklerLocation.getWorld()) &&
                    loc1.distanceSquared(sprinklerLocation) < 49)
                return true;
        }

        return false;
    }

    private Collection<Block> copyBlocks(FlowerBlock flowerBlock, Sprinkler sprinkler) {
        var boundingBox = (AxisAlignedBB) uniqueBoundingBoxes.get(
                sprinkler.getName().replace("-sprinkler", "-spr"));
        var location = flowerBlock.getLocation();
        return BlockUtil.copyBlocks(
                location.clone().add(0, 1, 0),
                boundingBox.getCenter(),
                location.getWorld(),
                boundingBox.getBlocks()
        );
    }

    private void removeBlocks(SprinklerConstruction construction) {
        var blocks = construction.getBlocks();
        var materials = construction.getMaterials();
        for (int i = 0; i < blocks.size(); i++) {
            var block = blocks.get(i);
            if (block.getType() == materials.get(i)) block.setType(Material.AIR);
        }
    }

    public void removeConstruction(User user, SprinklerConstruction construction) {
        removeBlocks(construction);

        var location = construction.getFlowerBlock().getLocation();
        var field = fieldService.getField(location);
        ModTransferManager.get().send(ModTransferChannel.DESTROY_SPRINKLER, user,
                field.getWorld(),
                location.getBlockX(),
                location.getBlockY(),
                location.getBlockZ()
        );
    }

    private void removeAll(Sprinkler sprinkler) {
        for (var construction : sprinkler.getConstructions())
            new ConstructionRemovedEvent(construction,
                    ConstructionRemovedEvent.RemoveCause.CUSTOM).callEvent();;
    }

    @GenericEventHandler
    public void onUserEquipShopItem(UserEquipShopItemEvent<Sprinkler> event) {
        var previous = event.getPreviousItem();
        if (previous != null) removeAll(previous);
    }

    @GenericEventHandler
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        var user = event.getGamePlayer();
        var sprinkler = user.getEquipment().get(Equipment.SPRINKLER);
        if (sprinkler != null) removeAll((Sprinkler) sprinkler);
    }

}
