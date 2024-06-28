package org.matswuuu.shop.single;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.shop.single.UserBuySingleItemEvent;
import org.matswuuu.event.shop.single.UserLoadSingleShopEvent;
import org.matswuuu.event.shop.single.UserUpdateSingleShopEvent;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.world.BeeSwarmWorldService;
import org.matswuuu.user.User;
import org.matswuuu.utils.AdvancedModTransfer;

import java.util.*;

@Slf4j
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class SingleShopManager implements InitializableManager {

    Map<String, AbstractSingleShop> shops = new HashMap<>();
    BeeSwarmWorldService beeSwarmWorldService;
    BeeService beeService;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerUserChannel("bss:sshop_request", this::loadSingleShop);
        AdvancedModTransfer.registerUserChannel("bss:sshop_urequest", this::updateSingleShop);
        AdvancedModTransfer.registerUserChannel("bss:sshop_buy", this::buy);
    }

    public void addShop(AbstractSingleShop shop) {
        shops.put(shop.getName(), shop);
    }

    public void loadSingleShop(User user, AdvancedModTransfer data) {
        val name = data.readString();
        val shop = shops.get(name);
        if (beeService.countBees(user) < shop.getBeesRequired()) return;

        new UserLoadSingleShopEvent(user, shop).callEvent();
    }

    private void updateSingleShop(User user, AdvancedModTransfer data) {
        val name = data.readString();
        val shop = shops.get(name);
        if (beeService.countBees(user) < shop.getBeesRequired()) return;

        new UserUpdateSingleShopEvent(user, shop).callEvent();
    }

    private void buy(User user, AdvancedModTransfer data) {
        val name = data.readString();
        val shop = shops.get(name);
        val amount = data.readInt();

        log.info("{}({}) bought {}:{}",
                user.getPlayer().getName(), user.getUuid(), shop, amount);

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
