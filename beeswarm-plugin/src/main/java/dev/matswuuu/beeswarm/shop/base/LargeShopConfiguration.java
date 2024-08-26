package dev.matswuuu.beeswarm.shop.base;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import dev.matswuuu.beeswarm.event.user.shop.single.UserPreOpenShopEvent;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jackson.JsonComponentModule;
import org.springframework.boot.jackson.JsonMixin;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.cristalix.wada.Wada;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ConfigurationProperties("shop.large")
@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LargeShopConfiguration {

    List<LargeShop> list;

    @Bean
    public Map<String, LargeShop> largeShops(GameWorldService gameWorldService, Wada wada) {
        var npcModule = Wada.get().getFlexibleNPCManager();

        var shopMap = new HashMap<String, LargeShop>();
        for (var shop : list) {
            var shopName = shop.getName();
            shopMap.put(shopName, shop);

            var npc = npcModule.npcBuilder()
                    .skinFromUrl(Utils.getPngStorageUrl("entity/other/shop-skin"))
                    .name("beeswarm.npc.seller.name")
                    .location(gameWorldService.getUniquePointLocation(shopName))
                    .onPlayerRightClick(player ->
                            new UserPreOpenShopEvent<>(UserUtil.getUser(player), shop).callEvent()
                    )
                    .build();
            npcModule.addNpc(npc);
        }

        return shopMap;
    }

}
