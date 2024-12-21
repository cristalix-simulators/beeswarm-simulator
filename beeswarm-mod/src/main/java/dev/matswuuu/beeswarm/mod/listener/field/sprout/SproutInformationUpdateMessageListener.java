package dev.matswuuu.beeswarm.mod.listener.field.sprout;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.service.field.FieldService;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.beeswarm.util.TimeUtil;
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
        val field = object.readString();
        val damage = object.readInt();
        val totalDamage = object.readInt();
        boolean reward;
        val sprout = fieldService.getField(field).getSprout();

        sprout.updateText(I18N.BEESWARM_FIELD_SPROUT_INFO_DAMAGE,
                getColor(reward) + NumberFormatter.formatNumber(damage),
                getColor(reward) + String.format("%.0f", (double) damage / sprout.getHealth() * 100));
        sprout.updateText(I18N.BEESWARM_FIELD_SPROUT_INFO_TOTAL_DAMAGE,
                NumberFormatter.formatNumber(totalDamage));
        sprout.updateText(I18N.BEESWARM_FIELD_SPROUT_INFO_HEALTH,
                NumberFormatter.formatNumber(sprout.getHealth()));

        val timeLeft = (sprout.getTimeRemove() - TimeUtil.now()) / 1_000;
        val minutes = timeLeft / 60;
        val seconds = timeLeft % 60;
        sprout.updateText(I18N.BEESWARM_FIELD_SPROUT_INFO_TIME_LEFT,
                String.format("%02d:%02d", minutes, seconds));

        ModTransferManager.get().sendToMod("w2:wtext_update",
                (byte) 1,
                sprout.getWorldTextId(),
                String.format("%s/%s",
                        NumberFormatter.formatNumber(totalDamage),
                        NumberFormatter.formatNumber(sprout.getHealth())
                )
        );
    }

}
