package dev.matswuuu.beeswarm.mod.utils;

import dev.matswuuu.beeswarm.mod.player.PlayerService;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Text;

@UtilityClass
public class VipUtil {

    public static final String VIP = "§r\uE36A";

    public boolean isVip() {
        return BeanInjector.getInstance().get(PlayerService.class).getGamePlayer().isVip();
    }

    public <T> T get(T ifVip, T ifNotVip) {
        return isVip() ? ifVip : ifNotVip;
    }

    public void execute(Runnable ifVip, Runnable ifNotVip) {
        get(ifVip, ifNotVip).run();
    }

    public void setVipTooltip(AbstractElement<?> element) {
        if (!isVip()) {
            element.setTooltip("available with vip subscription");

            if (element instanceof Text) {
                val text = (Text) element;
                val i18n = Enginex.getClientApi().languageManager().getCurrentLocale().formatMessage(text.getValue());
                text.setValue("§6" + i18n);
            }
        }
    }

}
