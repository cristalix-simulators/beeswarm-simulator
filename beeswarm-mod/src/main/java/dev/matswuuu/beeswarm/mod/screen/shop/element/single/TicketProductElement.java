package dev.matswuuu.beeswarm.mod.screen.shop.element.single;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.shop.ItemElement;
import dev.matswuuu.beeswarm.mod.screen.shop.configuration.ClientTicketShop;
import dev.matswuuu.beeswarm.mod.screen.shop.small.SingleItemElement;
import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.beeswarm.shop.configuration.TicketShop;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import ru.cristalix.i18n.I18n;

@Accessors(chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PROTECTED)
@RequiredArgsConstructor
public class TicketProductElement extends SingleItemElement {

    ClientTicketShop shop;

    @Override
    protected void updateButton() {
        super.updateButton();

        val honey = shop.getHoneyPrice(shop.getPurchased(), selected);
        buyButton.setText(I18n.of(I18N.BEESWARM_SHOP_BUTTON_BUY_FOR, NumberFormatter.formatNumber(honey)));
        ElementUtil.updateButtonSize(buyButton);
    }


}
