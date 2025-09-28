package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.handler.ShopHandler;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ShopMenu {

    ShopService shopService;

    @SuppressWarnings("unchecked")
    public void open(User gamePlayer, Shop<?> shop) {
        if (gamePlayer.getBees().getAmount() < shop.getBeesRequired()) {
            log.error("VIOLATION. {} tried to open unreachable shop {}", gamePlayer.getId(), shop.getName());
            return;
        }

        var handler = shopService.getShopHandler(shop);
        handler.open(gamePlayer, shop);
    }

}
