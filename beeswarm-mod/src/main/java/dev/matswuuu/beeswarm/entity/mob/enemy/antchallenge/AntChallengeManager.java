package dev.matswuuu.beeswarm.entity.mob.enemy.antchallenge;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.block.BlockRightClick;
import dev.xdark.clientapi.util.ActionResult;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.Mask;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.time.Duration;
import java.util.Collection;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AntChallengeManager implements Manager {

    TextInfo info = new TextInfo();
    BeeManager beeManager;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntitySpawnEvent.class, event -> {
            val mob = event.getEntity();
            if (mob instanceof Ant)
                beeManager.getTargetMobs().add((Ant) mob);
        });
        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
            val mob = event.getEntity();
            if (mob instanceof Ant)
                beeManager.getTargetMobs().remove(mob);
        });

        Enginex.registerEvent(BlockRightClick.class, event -> {
            val position = event.getPosition();
            val block = Enginex.getWorld().getBlockState(
                    position.getX(), position.getY() + 1, position.getZ());
            event.setResult(block.getBlock().getId() == 51 ? ActionResult.FAIL : event.getResult());
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerCollectionChannel(
                ModTransferChannel.ANT_CHALLENGE_SPAWN_ANTS,
                Ant.class, this::spawnAnts
        );
        modTransferManager.registerChannel(
                ModTransferChannel.ANT_CHALLENGE_START,
                long.class, info::start
        );
        modTransferManager.registerChannel(
                ModTransferChannel.ANT_CHALLENGE_END,
                __ -> Overlay.remove(info)
        );
        modTransferManager.registerChannel(
                ModTransferChannel.ANT_CHALLENGE_NEW_ROUND,
                data -> info.startNewRound(data.readInt(), data.readLong())
        );
        modTransferManager.registerChannel(
                ModTransferChannel.ANT_CHALLENGE_UPDATE_DATA,
                data -> info.update(data.readInt(), data.readLong())
        );
        modTransferManager.registerChannel(
                ModTransferChannel.ANT_CHALLENGE_LAWNMOWER_PATH,
                this::createLawnmowerPath
        );
        modTransferManager.registerChannel(
                ModTransferChannel.ANT_CHALLENGE_LAWNMOWER_SPAWN,
                Lawnmower.class, lawnmower -> new EntitySpawnEvent<>(lawnmower).call()
        );
    }

    private void spawnAnts(Collection<Ant> ants) {
        for (val ant : ants)
            new EntitySpawnEvent<>(ant).call();
    }

    private void createLawnmowerPath(AdvancedByteBuf data) {
        val path = new LawnmowerPath(data.readV3().add(0, 1, 0), data.readV3().add(0, 1, 0));
        WorldContext.add(path);
        path.appear(data.readDouble());
    }

}
