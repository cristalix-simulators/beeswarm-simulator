package dev.matswuuu.beeswarm.shop.listener;

import dev.matswuuu.beeswarm.event.user.shop.UserPreOpenShopEvent;
import dev.matswuuu.beeswarm.shop.ShopService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRightClickNpcShopEventListener {

    ShopService shopService;

    @GenericEventHandler
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        if (event.getMouseButton() != MouseButton.RIGHT) return;

        var npc = event.getNpc();
        var shopName = npc.getMetadata("shop");
        if (shopName != null) {
            var shop = shopService.getShop((String) shopName);
            var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
            new UserPreOpenShopEvent<>(gamePlayer, shop).callEvent();
        }
    }

}
