package dev.matswuuu.beeswarm.shop.configurer;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.shop.UserPreOpenShopEvent;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.vending.VendingShop;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.util.Vector;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class VendingShopConfigurer<T extends Shop<?> & VendingShop> implements ShopConfigurer<T> {

    GameWorldService gameWorldService;

    @Override
    public boolean supports(Shop<?> shop) {
        return shop instanceof VendingShop;
    }

    @Override
    public void configure(T shop) {
        var shopName = shop.getName();
        var location = gameWorldService.getUniquePointLocation(shopName).add(0.5, 4.5, 0.5);

        var structureManager = Wada.get().getInteractiveStructureManager();
        var structure = structureManager.structureBuilder()
                .color(Color.LIGHT_YELLOW.alpha(0.15))
                .location(location)
                .size(shop.getVector())
                .rotationY(shop.getYaw())
                .hint(I18N.BEESWARM_SHOP_SMALL_VENDING_OPEN)
                .hintOffset(new Vector(0, 8, 0))
                .onInteract(player ->
                        new UserPreOpenShopEvent<>(GamePlayerUtil.getGamePlayer(player), shop).callEvent()
                )
                .build();
        structureManager.addStructure(structure);
    }

}
