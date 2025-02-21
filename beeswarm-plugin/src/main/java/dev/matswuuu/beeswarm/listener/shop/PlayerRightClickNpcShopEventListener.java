package dev.matswuuu.beeswarm.listener.shop;

import dev.matswuuu.beeswarm.event.user.shop.UserPreOpenShopEvent;
import dev.matswuuu.beeswarm.shop.ShopService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.event.wada.npc.interaction.PlayerRightClickNpcEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRightClickNpcShopEventListener {

    ShopService shopService;

    @GenericEventHandler
    public void onEvent(PlayerRightClickNpcEvent event) {
        var npc = event.getNpc();
        var shopName = npc.getMetadata("shop");
        if (shopName != null) {
            var shop = shopService.getShop((String) shopName);
            var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
            new UserPreOpenShopEvent<>(gamePlayer, shop).callEvent();
        }
    }

}
