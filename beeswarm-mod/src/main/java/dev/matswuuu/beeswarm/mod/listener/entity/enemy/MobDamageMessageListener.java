package dev.matswuuu.beeswarm.mod.listener.entity.enemy;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.element.text.MobDamageText;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.beeswarm.mod.bee.BeeService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.render.context.type.WorldContext;
import gg.cristalix.enginex.color.palette.Palette;

import java.util.Collection;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MobDamageMessageListener implements MessageListener<AdvancedByteBuf> {

    private static final String KEY = "enable-mob-damage-text";

    SettingsService settingsService;
    BeeService beeService;

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.MOB_DAMAGE;
    }

    @Override
    public boolean isCollectionListener() {
        return true;
    }

    @Override
    public void onCollectionReceived(ByteBufHandlerService context,
                                     Collection<AdvancedByteBuf> object) {
        if (!settingsService.getBoolean(KEY)) return;

        for (val data : object) {
            val beeIndex  = data.readInt();
            val damage = data.readInt();
            val crit = data.readBoolean();
            val entity = beeService.getBee(beeIndex).getEntity();
            val text = damage <= 0 ? I18N.BEESWARM_MOB_MISS : String.valueOf(damage);

            val textElement = new MobDamageText(text, entity);
            textElement.setTextColor(crit ? Palette.PURPLE : Palette.RED_LIGHT_62);
            WorldContext.add(textElement);
        }

    }

}
