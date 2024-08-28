package dev.matswuuu.beeswarm.shop.small;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.shop.UserPreOpenShopEvent;
import dev.matswuuu.beeswarm.shop.ShopManager;
import dev.matswuuu.beeswarm.shop.small.vending.AbstractVendingShop;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class VendingShopManager implements ShopManager<AbstractVendingShop> {

    GameWorldService gameWorldService;
    Wada wada;

    @Override
    public void setupShop(AbstractVendingShop shop) {
        var shopName = shop.getName();
        var location = gameWorldService.getUniquePointLocation(shopName).add(0.5, 4.5, 0.5);
        var tag = gameWorldService.getUniquePoint(shopName).getTag().split(" ");

        var structureManager = wada.getInteractiveStructureManager();
        var structure = structureManager.structureBuilder()
                .color(Color.LIGHT_YELLOW.alpha(0.15))
                .location(location)
                .size(new Vector(Double.parseDouble(tag[0]), Double.parseDouble(tag[1]), Double.parseDouble(tag[2])))
                .rotationY(Float.parseFloat(tag[3]))
                .hint(I18N.BEESWARM_SHOP_SMALL_VENDING_OPEN)
                .hintOffset(new Vector(0, 8, 0))
                .onInteract(player ->
                        new UserPreOpenShopEvent<>(UserUtil.getUser(player), shop).callEvent()
                )
                .build();
        structureManager.addStructure(structure);
    }

}
