package dev.matswuuu.beeswarm.mod.entity.mob.enemy.antchallenge;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.enemy.ant.Ant;
import dev.matswuuu.beeswarm.mod.data.entity.enemy.ant.Lawnmower;
import dev.matswuuu.beeswarm.mod.element.entity.enemy.ant.LawnmowerPath;
import dev.matswuuu.beeswarm.mod.element.entity.enemy.ant.AntChallengeTextInfo;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.block.BlockRightClick;
import dev.xdark.clientapi.util.ActionResult;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.renderer.contexts.WorldContext;

import java.util.Collection;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AntChallengeManager implements Manager {

    AntChallengeTextInfo info = new AntChallengeTextInfo();
    @AutowiredBean
    BeeService beeService;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntitySpawnEvent.class, event -> {
            val mob = event.getEntity();
            if (mob instanceof Ant)
                beeService.getTargetMobs().add((Ant) mob);
        });
        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
            val mob = event.getEntity();
            if (mob instanceof Ant)
                beeService.getTargetMobs().remove(mob);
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
                ModTransferChannel.ANT_CHALLENGE_ANTS_SPAWN,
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
                ModTransferChannel.ANT_CHALLENGE_DATA_UPDATE,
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
