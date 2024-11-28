package dev.matswuuu.beeswarm.mod.listener.bee.entity;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.bee.Bee;
import dev.matswuuu.beeswarm.mod.event.entity.EntityMoveEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.hive.slot.HiveSlotService;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

@SuppressWarnings("rawtypes")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeEntityMoveListener implements EventListener<EntityMoveEvent> {

    private static final String SETTINGS_KEY = "hide-bees";

    @AutowiredBean
    BeeService beeService;
    @AutowiredBean
    HiveSlotService hiveSlotService;
    @AutowiredBean
    SettingsService settingsService;

    @Override
    public Class<EntityMoveEvent> getEventClass() {
        return EntityMoveEvent.class;
    }

    @Override
    public void onEvent(EntityMoveEvent event) {
        val e = event.getEntity();
        if (!(e instanceof Bee)) return;

        val entity = e.getEntity();

        if (settingsService.getBoolean(SETTINGS_KEY)) {
            entity.teleport(0, 0, 0);
            return;
        }

        val bee = (Bee) e;
        val tokens = beeService.getTokens();
        val token = tokens.get(bee);

        if (hiveSlotService.isConverting()) hiveSlotService.convertPollen(bee);
        else if (token != null) {
            if (bee.moveTo(token.getLocation().getV3())) {
                tokens.remove(bee);
                token.setTimeCreated(System.currentTimeMillis());
                ModTransferManager.get().send(
                        ModTransferChannel.HIVE_BEE_TOKEN_AVAILABLE_FOR_COLLECTION, token.getUuid());

                Enginex.getMinecraft().execute(() -> new EntitySpawnEvent<>(token).call());
            }
        } else if (!beeService.getTargetMobs().isEmpty()) beeService.attackMob(bee);
        else if (bee.getGatheringBlock() != null) beeService.gather(bee);
        else bee.followPlayer();
    }

}
