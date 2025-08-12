package dev.matswuuu.beeswarm.shop.configurer;

import dev.matswuuu.beeswarm.event.user.shop.UserPreOpenShopEvent;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.zone.ZoneShop;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.common.world.collision.data.CollisionState;
import gg.cristalix.wada.component.zone.data.Zone;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ZoneShopConfigurer<T extends Shop<?> & ZoneShop>
        implements ShopConfigurer<T> {

    GameWorldService gameWorldService;
    Wada wada;

    @Override
    public boolean supports(Shop<?> shop) {
        return shop instanceof ZoneShop;
    }

    @Override
    public void configure(T shop) {
        var location = gameWorldService.getUniquePointLocation(shop.getName());
        var size = shop.getSize();
        var color = shop.getColor();

        var zone = Zone.builder()
                .location(location)
                .size(size)
                .color(color)
                .onPlayerCollision((player, state, _) -> {
                    if (state != CollisionState.JOIN) return;
                    var gamePlayer = GamePlayerUtil.getGamePlayer(player);
                    new UserPreOpenShopEvent<>(gamePlayer, shop).callEvent();
                })
                .build();
        wada.getZoneManager().add(zone);
    }

}
