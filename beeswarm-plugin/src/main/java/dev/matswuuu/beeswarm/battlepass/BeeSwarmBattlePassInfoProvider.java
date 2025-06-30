package dev.matswuuu.beeswarm.battlepass;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.sprukkit.core.donate.DonateService;
import dev.matswuuu.wada.menu.battlepass.BattlePassInfoProvider;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;

@Component("infoProvider")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSwarmBattlePassInfoProvider implements BattlePassInfoProvider {

    DonateService donateService;

    @Override
    public String getBuyModalText(Player player) {
        var price = donateService.getDiscountPrice(player.getUniqueId(), "donate-battle-pass", 1);
        return I18n.of(I18N.BEESWARM_BATTLE_PASS_MENU_BUY_MODAL_INFO_TEXT, price);
    }

    @Override
    public String getGiftModalText(Player player) {
        var price = donateService.getDiscountPrice(player.getUniqueId(), "gift-donate-battle-pass", 1);
        return I18n.of(I18N.BEESWARM_BATTLE_PASS_MENU_GIFT_MODAL_INFO_TEXT, price);
    }

    @Override
    public String getSkipLevelModalText(Player player, int levels) {
        var originalPrice = 0;
        var price = 0;
        var discount = 0;

        if (levels > 0) {
            var donateProperties = donateService.getDonateItem("skip-battle-pass-level");
            originalPrice = donateProperties.getPrice(1) * levels;
            price = donateProperties.getPrice(levels);
            discount = ((originalPrice - price) / originalPrice) * 100;
        }

        return I18n.of(I18N.BEESWARM_BATTLE_PASS_MENU_SKIP_LEVEL_MODAL_INFO_TEXT, levels, originalPrice, discount, price);
    }

}
