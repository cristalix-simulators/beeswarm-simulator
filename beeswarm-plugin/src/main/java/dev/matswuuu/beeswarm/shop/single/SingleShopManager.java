package dev.matswuuu.beeswarm.shop.single;

import dev.matswuuu.beeswarm.event.user.shop.single.UserBuySingleItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.single.UserLoadSingleShopEvent;
import dev.matswuuu.beeswarm.event.user.shop.single.UserUpdateSingleShopEvent;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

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
