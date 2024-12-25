package dev.matswuuu.beeswarm.mod.listener.field.sprout;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.service.field.FieldService;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutInformationUpdateMessageListener implements MessageListener<AdvancedByteBuf> {

    @AutowiredBean
    FieldService fieldService;

    private String getColor(boolean reward) {
        return reward ? "§a" : "§c";
    }

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.SPROUT_INFORMATION_UPDATE;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        val fieldName = object.readString();
        val field = fieldService.getField(fieldName);
        if (field == null) return;
        val sprout = field.getSprout();
        if (sprout == null) return;

        val damage = object.readInt();
        val total = Math.min(object.readInt(), sprout.getHealth());
        val reward = object.readBoolean();

        val damagePercent = String.format("%.0f",
                Math.min(100, (double) damage / sprout.getHealth() * 100));

        val textInfo = sprout.getTextInfo();
        textInfo.updateText(I18N.BEESWARM_FIELD_SPROUT_INFO_DAMAGE,
                getColor(reward) + NumberFormatter.formatNumber(damage),
                getColor(reward) + damagePercent);
        textInfo.updateText(I18N.BEESWARM_FIELD_SPROUT_INFO_TOTAL_DAMAGE,
                NumberFormatter.formatNumber(total));
        textInfo.updateText(I18N.BEESWARM_FIELD_SPROUT_INFO_HEALTH,
                NumberFormatter.formatNumber(sprout.getHealth()));

        ModTransferManager.get().sendToMod("w2:wtext_update",
                (byte) 1,
                sprout.getId(),
                String.format("%s/%s",
                        NumberFormatter.formatNumber(total),
                        NumberFormatter.formatNumber(sprout.getHealth())
                )
        );
    }

}
