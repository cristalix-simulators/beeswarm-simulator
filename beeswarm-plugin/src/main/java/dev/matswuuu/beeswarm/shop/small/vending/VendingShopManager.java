package dev.matswuuu.beeswarm.shop.small.vending;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.shop.UserPreOpenShopEvent;
import dev.matswuuu.beeswarm.shop.ShopManager;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Listener;
import org.bukkit.util.Vector;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.util.Arrays;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class VendingShopManager implements ShopManager<VendingShop<?>>, Listener {

    GameWorldService gameWorldService;

    @Override
    public void setupShop(VendingShop<?> shop) {
        var shopName = shop.getName();
        var location = gameWorldService.getUniquePointLocation(shopName).add(0.5, 4.5, 0.5);

        var structureManager = Wada.get().getInteractiveStructureManager();
        var structure = structureManager.structureBuilder()
                .color(Color.LIGHT_YELLOW.alpha(0.15))
                .location(location)
                .size(shop.getSize())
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
