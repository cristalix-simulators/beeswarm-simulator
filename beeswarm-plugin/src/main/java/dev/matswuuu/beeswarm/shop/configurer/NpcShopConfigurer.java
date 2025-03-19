package dev.matswuuu.beeswarm.shop.configurer;

import dev.matswuuu.beeswarm.shop.configuration.npc.NpcShop;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.sprukkit.library.data.wada.npc.DefaultSprukkitNPC;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.service.wada.npc.FlexibleNpcService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class NpcShopConfigurer<T extends Shop<?> & NpcShop>
        implements ShopConfigurer<T> {

    GameWorldService gameWorldService;
    FlexibleNpcService npcService;

    @Override
    public boolean supports(Shop<?> shop) {
        return shop instanceof NpcShop;
    }

    @Override
    public void configure(T shop) {
        var shopName = shop.getName();
        var npcProperties = shop.getNpcProperties();
        var location = gameWorldService.getUniquePointLocation(shopName);
        var npc = new DefaultSprukkitNPC(location, npcProperties);
        npcService.addNpc(shopName, npc);
    }

}
