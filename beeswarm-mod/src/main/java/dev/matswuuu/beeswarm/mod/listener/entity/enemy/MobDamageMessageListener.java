package dev.matswuuu.beeswarm.mod.listener.entity.enemy;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.text.MobDamageText;
import dev.matswuuu.beeswarm.mod.entity.mob.enemy.EnemyMobManager;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.simple.SimpleAnimation;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.math.MathUtil;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

import java.util.Collection;
import java.util.HashMap;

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
        return ModTransferChannel.MOB_DAMAGE;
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
            val entity = beeService.getBee(beeIndex).getEntity();
            val text = damage <= 0 ? I18N.BEESWARM_MOB_MISS : String.format("§c%s", damage);
            WorldContext.add(new MobDamageText(text, entity));
        }

    }

}
