package dev.matswuuu.beeswarm.invoice.booster;

import dev.matswuuu.beeswarm.BeeSwarm;
import dev.matswuuu.beeswarm.booster.PlayerBuyBoosterPacket;
import dev.matswuuu.beeswarm.event.user.invoice.UserDonateEvent;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.Pair;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.core.invoice.TransactionCategory;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BoosterManager implements Listener {

    GamePlayerService gamePlayerService;
    UserRepository userRepository;
    Map<String, BoosterData> boosters;
    Wada wada;

    @EventHandler
    public void onUserDonate(UserDonateEvent event) {
        var element = event.getElement();
        if (element.category() != TransactionCategory.BOOSTER) return;

        var user = event.getGamePlayer();
        var boosterData = boosters.get(element.name());

        var uuid = user.getId();
        var socketClient = ISocketClient.get();
        var packet = new PlayerBuyBoosterPacket(
                uuid,
                boosterData.getName(),
                Duration.ofHours(boosterData.getHours()).toMillis()
        );
        for (int i = 0; i < event.getAmount(); i++)
            socketClient.write(BeeSwarm.NAMESPACE, packet);
    }

    @EventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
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

        var boosterBuilder = wada.getBoosterDispatcher().boosterBuilder()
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

        for (var user : gamePlayerService.getOnlineGamePlayers(User.class))
            userRepository.changeStats(user, boosterData.getBuff(), 1);
    }

    public void endBooster(BoosterData boosterData, UUID uuid) {
        boosterData.getActive().remove(uuid);

        if (boosterData.isGlobal()) {
            for (var user : gamePlayerService.getOnlineGamePlayers(User.class))
                userRepository.changeStats(user, boosterData.getBuff(), -1);
        } else {
            userRepository.changeStats(UserUtil.getUser(uuid), boosterData.getBuff(), -1);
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

            var ownerUser = UserUtil.getUser(pair.getSecond());
            if (ownerUser.equals(user)) continue;

            thx(ownerUser, "beeswarm.boost.thx1");
            thx(user, "beeswarm.boost.thx");
        }
    }

}
