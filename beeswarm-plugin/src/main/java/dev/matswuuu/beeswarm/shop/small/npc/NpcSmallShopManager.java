package dev.matswuuu.beeswarm.shop.small.npc;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.shop.UserPreOpenShopEvent;
import dev.matswuuu.beeswarm.event.user.shop.small.UserPreOpenSmallShopEvent;
import dev.matswuuu.beeswarm.shop.ShopManager;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class NpcSmallShopManager implements ShopManager<NpcSmallShop> {

    GameWorldService gameWorldService;

    @Override
    public void setupShop(NpcSmallShop shop) {
        var npcModule = Wada.get().getFlexibleNPCManager();
        var npc = npcModule.npcBuilder()
                .skinFromUrl(Utils.getPngStorageUrl("entity/other/shop-skin"))
                .name(I18N.BEESWARM_NPC_SELLER_NAME)
                .location(gameWorldService.getUniquePointLocation(shop.getName()))
                .onPlayerRightClick(player ->
                        new UserPreOpenSmallShopEvent<>(UserUtil.getUser(player), shop).callEvent()
                )
                .build();
        npcModule.addNpc(npc);
    }

}
