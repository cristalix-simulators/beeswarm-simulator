package org.matswuuu.shop.single;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.shop.single.UserBuySingleItemEvent;
import org.matswuuu.event.shop.single.UserLoadSingleShopEvent;
import org.matswuuu.event.shop.single.UserUpdateSingleShopEvent;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.test.UserDataService;
import org.matswuuu.world.BeeSwarmWorldService;
import org.matswuuu.user.data.User;

import java.util.*;

@Slf4j
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class SingleShopManager implements MessageListener {

    Map<String, AbstractSingleShop> shops = new HashMap<>();
    BeeSwarmWorldService beeSwarmWorldService;
    UserDataService userDataService;
    BeeService beeService;

    public void addShop(AbstractSingleShop shop) {
        shops.put(shop.getName(), shop);
    }

    @MessageHandler(channel = "bss:sshop_request")
    public void loadSingleShop(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player);
        val name = data.readString();
        val shop = shops.get(name);
        if (beeService.countBees(user) < shop.getBeesRequired()) return;

        new UserLoadSingleShopEvent(user, shop).callEvent();
    }

    @MessageHandler(channel = "bss:sshop_urequest")
    private void updateSingleShop(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player);
        val name = data.readString();
        val shop = shops.get(name);
        if (beeService.countBees(user) < shop.getBeesRequired()) return;

        new UserUpdateSingleShopEvent(user, shop).callEvent();
    }

    @MessageHandler(channel = "bss:sshop_buy")
    private void buy(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player);
        val name = data.readString();
        val shop = shops.get(name);
        val amount = data.readInt();

        log.info("{}({}) bought {}:{}",
                user.getPlayer().getName(), user.getId(), shop, amount);

        new UserBuySingleItemEvent(user, shop, amount).callEvent();
    }

    @EventHandler
    public void onUserJoin(UserJoinEvent event) {
//        val outData = new AdvancedModTransfer();
//
//        for (val shop : shops.values()) {
//            val location = shop.getLocation();
//
//            outData.writeString(shop.getName())
//                    .writeString(beeSwarmWorldService.getWorldData(location.getWorld()).getWorldName())
//                    .writeDouble(location.getX())
//                    .writeDouble(location.getY())
//                    .writeDouble(location.getZ());
//        }
//
//        val user = event.getUser();
//        outData.send("bss:preload_ssshops", user);
    }

}
