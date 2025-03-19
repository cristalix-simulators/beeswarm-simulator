package dev.matswuuu.beeswarm.shop.configurer;

import dev.matswuuu.beeswarm.shop.configuration.NpcShop;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.ZoneShop;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class NpcShopConfigurer<T extends Shop & NpcShop>
        implements ShopConfigurer<T> {

    Wada wada;

    @Override
    public boolean supports(Shop shop) {
        return shop instanceof NpcShop;
    }

    @Override
    public void configure(T shop) {
        var location = shop.getLocation();
        var size = shop.getSize();
        var color = shop.getColor();

        var zoneManager = wada.getZoneManager();
        var zone = zoneManager.zoneBuilder()
                .location(location)
                .size(size)
                .color(color)
                .onCollisionStateChange((player, state) -> {

                })
                .build();
        zoneManager.addZone(zone);
    }

}
