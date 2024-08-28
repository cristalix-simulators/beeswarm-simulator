package dev.matswuuu.beeswarm.shop.small.amulet;

import dev.matswuuu.beeswarm.event.user.shop.small.UserPreOpenSmallShopEvent;
import dev.matswuuu.beeswarm.shop.ShopManager;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AmuletShopManager implements ShopManager<AmuletShop> {

    GameWorldService gameWorldService;
    Wada wada;

    @Override
    public void setupShop(AmuletShop shop) {
        var shopName = shop.getName();
        var location = gameWorldService.getUniquePointLocation(shopName);
        var tag = gameWorldService.getUniquePoint(shopName).getTag().split(" ");

        var zoneManager = wada.getZoneManager();
        var zone = zoneManager.zoneBuilder()
                .location(location)
                .color(new Color(tag[0]))
                .size(Double.parseDouble(tag[1]))
                .onCollisionStateChange((player, state) -> {
                    if (state) new UserPreOpenSmallShopEvent<>(UserUtil.getUser(player), shop).callEvent();
                })
                .build();
        zoneManager.addZone(zone);
    }

}
