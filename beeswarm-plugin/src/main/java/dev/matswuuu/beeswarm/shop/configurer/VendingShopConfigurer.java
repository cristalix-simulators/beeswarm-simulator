package dev.matswuuu.beeswarm.shop.configurer;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.shop.ShopMenu;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.vending.VendingShop;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.structure.data.Structure;
import gg.cristalix.wada.math.V3;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class VendingShopConfigurer<T extends Shop<?> & VendingShop> implements ShopConfigurer<T> {

    ShopMenu shopMenu;
    GameWorldService gameWorldService;
    Wada wada;

    @Override
    public boolean supports(Shop<?> shop) {
        return shop instanceof VendingShop;
    }

    @Override
    public void configure(T shop) {
        var shopName = shop.getName();
        var location = gameWorldService.getUniquePointLocation(shopName).add(0.5, 4.5, 0.5);

        var structure = Structure.builder()
                .fillColor(Palette.YELLOW_LIGHT.alpha(0.15))
                .location(location)
                .size(shop.getVector())
                .label(I18N.BEESWARM_SHOP_SMALL_VENDING_OPEN)
                .labelOffset(new V3(0, 8, 0))
                .alignYawToPlayer(true)
                .onPlayerInteract((player, _, _) -> {
                    var gamePlayer = GamePlayerUtil.getGamePlayer(player);
                    shopMenu.open(gamePlayer, shop);
                })
                .build();
        wada.getStructureManager().add(structure);
    }

}
