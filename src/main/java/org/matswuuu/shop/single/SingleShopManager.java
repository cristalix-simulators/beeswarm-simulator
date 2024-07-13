package org.matswuuu.shop.single;

import dev.matswuuu.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.shop.single.UserBuySingleItemEvent;
import org.matswuuu.event.user.shop.single.UserLoadSingleShopEvent;
import org.matswuuu.event.user.shop.single.UserUpdateSingleShopEvent;
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.user.data.User;
import org.matswuuu.user.mongo.UserDataService;
import org.matswuuu.world.BeeSwarmWorldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SingleShopManager implements Listener, MessageListener {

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
        var name = data.readString();
        var shop = shops.get(name);
        if (beeService.countBees(user) < shop.getBeesRequired()) return;

        new UserLoadSingleShopEvent(user, shop).callEvent();
    }

    @MessageHandler(channel = "bss:sshop_urequest")
    private void updateSingleShop(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player);
        var name = data.readString();
        var shop = shops.get(name);
        if (beeService.countBees(user) < shop.getBeesRequired()) return;

        new UserUpdateSingleShopEvent(user, shop).callEvent();
    }

    @MessageHandler(channel = "bss:sshop_buy")
    private void buy(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player);
        var name = data.readString();
        var shop = shops.get(name);
        var amount = data.readInt();

        log.info("{}({}) bought {}:{}",
                user.getPlayer().getName(), user.getId(), shop, amount);

        new UserBuySingleItemEvent(user, shop, amount).callEvent();
    }

    @EventHandler
    public void onUserJoin(GamePlayerInitializeEvent<User> event) {
//        var outData = new AdvancedModTransfer();
//
//        for (var shop : shops.values()) {
//            var location = shop.getLocation();
//
//            outData.writeString(shop.getName())
//                    .writeString(beeSwarmWorldService.getWorldData(location.getWorld()).getWorldName())
//                    .writeDouble(location.getX())
//                    .writeDouble(location.getY())
//                    .writeDouble(location.getZ());
//        }
//
//        var user = event.getGamePlayer();
//        outData.send("bss:preload_ssshops", user);
    }

}
