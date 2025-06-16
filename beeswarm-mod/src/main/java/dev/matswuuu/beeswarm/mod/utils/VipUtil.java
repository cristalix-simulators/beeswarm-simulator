package dev.matswuuu.beeswarm.mod.utils;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.player.PlayerService;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import gg.cristalix.enginex.util.TextUtil;
import lombok.experimental.UtilityClass;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Text;

@UtilityClass
public class VipUtil {

    public static final String VIP = "§r\uE36A";

    public long getVipUntil() {
        val gamePlayer = BeanInjector.getInstance().get(PlayerService.class).getGamePlayer();
        return gamePlayer.getVipUntil();
    }

    public boolean isVip() {
        return getVipUntil() > TimeUtil.millis();
    }

    public <T> T get(T ifVip, T ifNotVip) {
        return isVip() ? ifVip : ifNotVip;
    }

    public void execute(Runnable ifVip, Runnable ifNotVip) {
        get(ifVip, ifNotVip).run();
    }

    public void setVipTooltip(AbstractElement<?> element) {
        if (isVip()) return;

        element.setTooltip(I18N.BEESWARM_VIP_AVAILABLE);

        if (element instanceof Text) {
            val text = (Text) element;
            val i18n = TextUtil.getLocalizedText(text.getValue());
            text.setValue("§6" + i18n);
        }
    }

}
