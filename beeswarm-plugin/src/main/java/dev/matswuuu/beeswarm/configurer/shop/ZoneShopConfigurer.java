package dev.matswuuu.beeswarm.configurer.shop;

import dev.matswuuu.beeswarm.configuration.shop.ZoneShop;
import dev.matswuuu.beeswarm.shop.AbstractShop;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ZoneShopConfigurer<T extends AbstractShop & ZoneShop>
        implements ShopConfigurer<T> {

    Wada wada;

    @Override
    public boolean supports(AbstractShop shop) {
        return shop instanceof ZoneShop;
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
