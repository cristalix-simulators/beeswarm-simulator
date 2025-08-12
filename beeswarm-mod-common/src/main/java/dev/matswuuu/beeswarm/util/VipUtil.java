package dev.matswuuu.beeswarm.util;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.util.TextUtil;
import lombok.experimental.UtilityClass;
import lombok.val;

@UtilityClass
public class VipUtil {

    public static final String VIP = "§r\uE36A";

    public String get(boolean vip, Object ifVip) {
        return vip ? String.valueOf(ifVip) : VIP;
    }

    public void setVipTooltip(AbstractElement<?> element) {
        element.setTooltip(I18N.BEESWARM_VIP_AVAILABLE);
        if (element instanceof Text) {
            val text = (Text) element;
            val i18n = TextUtil.getLocalizedText(text.getValue());
            text.setValue("§6" + i18n);
        }
    }

}
