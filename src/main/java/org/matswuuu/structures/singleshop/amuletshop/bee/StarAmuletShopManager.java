package org.matswuuu.structures.singleshop.amuletshop.bee;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.annotations.Manager;
import org.matswuuu.events.structure.PlayerPressStructureEvent;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.amulet.AmuletManager;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class StarAmuletShopManager implements StructureManager, Listener {
    AmuletManager amuletManager;

    @EventHandler
    public void onPlayerPressStructure(PlayerPressStructureEvent event) {
        val player = event.getPlayer();
        val structure = event.getStructure();

        if (!(structure instanceof StarAmuletShop shop)) return;

        User user = player.getBungeePlayer();
        val giftedBeesAmount = user.getBees().values().stream()
                .filter(Bee::isGifted)
                .toList()
                .size();

        if (giftedBeesAmount < shop.getGiftedBeesRequired()) {
            Anime.killboardMessage(player, "§cУ Вас недостаточно одаренных пчел!");
            return;
        }

        Anime.killboardMessage(player, "§aВы экипировали новый амулет!");
        amuletManager.createAmulet(shop.getAmuletType(), shop.getIndex(), user);
    }
}
