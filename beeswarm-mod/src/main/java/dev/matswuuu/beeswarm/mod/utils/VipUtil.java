package dev.matswuuu.beeswarm.mod.utils;

import dev.matswuuu.beeswarm.mod.player.PlayerService;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import lombok.experimental.UtilityClass;
import ru.cristalix.enginex.element.AbstractElement;

import java.util.function.Consumer;

@UtilityClass
public class VipUtil {

    public boolean isVip() {
        return BeanInjector.getInstance().get(PlayerService.class).getPlayerData().isVip();
    }

    public <T> T get(T ifVip, T ifNotVip) {
        return isVip() ? ifVip : ifNotVip;
    }

    public void execute(Runnable ifVip, Runnable ifNotVip) {
        get(ifVip, ifNotVip).run();
    }

    public void setVipTooltip(AbstractElement<?> element) {
        if (!isVip()) element.setTooltip("available with vip subscription");
    }

}
