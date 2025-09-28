package dev.matswuuu.beeswarm.amulet.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.AmuletEntity;
import dev.matswuuu.beeswarm.amulet.AmuletService;
import dev.matswuuu.beeswarm.payload.amulet.AmuletEquipPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Items;
import gg.cristalix.enginex.Enginex;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletEquipPayloadListener implements PayloadListener<AmuletEquipPayload> {

    AmuletService amuletService;

    @Override
    public Class<AmuletEquipPayload> getObjectType() {
        return AmuletEquipPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.AMULET_EQUIP;
    }

    @Override
    public void onMessageReceived(AmuletEquipPayload payload) {
        for (val amulet : payload.getAmulets()) {
            val texture = ItemBuilder.builder(Items.CLAY_BALL)
                    .tagInfo("beeswarm", amulet.getName())
                    .get();
            val entity = AmuletEntity.builder()
                    .type(amulet.getType())
                    .name(amulet.getName())
                    .texture(texture)
                    .build();

            amuletService.updateAmulet(entity);
        }
    }

}
