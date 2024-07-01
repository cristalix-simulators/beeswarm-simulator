package org.matswuuu.invoice.booster;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.invoice.UserDonateEvent;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.UserService;
import org.matswuuu.user.test.UserDataService;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ru.cristalix.core.invoice.TransactionCategory;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class BoosterService implements Listener {

    UserRepository userRepository;
    UserDataService userDataService;
    Map<String, BoosterData> boosters;

    @EventHandler
    public void onUserDonate(UserDonateEvent event) {
        if (event.getCategory() != TransactionCategory.BOOSTER) return;

        var user = event.getUser();
        var boosterData = boosters.get(event.getName());

        for (int i = 0; i < event.getAmount(); i++)
            boosterData.getQueue().add(user.getId());
    }

    @EventHandler
    public void onUserJoin(UserJoinEvent event) {
        var user = event.getUser();
        var player = user.getPlayer();

        for (var boosterData : boosters.values()) {
            var pair = boosterData.getActive().get(
                    boosterData.isGlobal() ? null : user.getId());

            if (pair != null) {
                pair.getFirst().send(player);
                userRepository.changeStats(user, boosterData.getBuff(), 1);
            }
        }
    }

    public void startBooster(BoosterData boosterData, UUID uuid) {
        var global = boosterData.isGlobal();

        var boosterBuilder = Wada.get().getBoosterDispatcher().boosterBuilder()
                .emoji(boosterData.getEmoji())
                .boost("+100%")
                .color(Color.LIGHT_CIAN)
                .time(TimeUnit.HOURS.toSeconds(boosterData.getHours()))
                .canThx(global);
        if (global) boosterBuilder.color(Color.LIGHT_BLUE).player(uuid);

        var booster = boosterBuilder.build();
        booster.thxPlayer(uuid);
        booster.send(global ? Bukkit.getOnlinePlayers() :
                List.of(Bukkit.getOfflinePlayer(uuid).getPlayer()));

        boosterData.getActive().put(global ? null : uuid, new Pair<>(booster, uuid));
        boosterData.getQueue().remove(uuid);

        for (var user : userDataService.getOnlineUsers())
            userRepository.changeStats(user, boosterData.getBuff(), 1);
    }

    public void endBooster(BoosterData boosterData, UUID uuid) {
        boosterData.getActive().remove(uuid);

        if (boosterData.isGlobal()) {
            for (var user : userDataService.getOnlineUsers())
                userRepository.changeStats(user, boosterData.getBuff(), -1);
        } else {
            userRepository.changeStats(userDataService.getUser(uuid), boosterData.getBuff(), -1);
        }
    }

    private void thx(User user, String message) {
        var honey = user.getHoney();
        var received = honey * 0.03;

        user.setHoney(honey + received);
        MessageUtil.sendMessage(user, message, Utils.formatNumber(received));
    }

    public void thx(User user) {
        for (var boosterData : boosters.values()) {
            if (!boosterData.isGlobal()) continue;
            var pair = boosterData.getActive().get(null);
            if (pair == null) continue;

            User ownerUser = userDataService.getUser(pair.getSecond());
            if (ownerUser.equals(user)) continue;

            thx(ownerUser, "beeswarm.boost.thx1");
            thx(user, "beeswarm.boost.thx");
        }
    }

}
