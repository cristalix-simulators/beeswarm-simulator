package dev.matswuuu.beeswarm.bee.listener;

import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeConstantBeeEventListener
        implements BukkitEventListener<GamePlayerInitializeEvent<User>> {

    BeeSwarmGamePlayerService playerService;
    MongoTemplate mongoTemplate;

    @Async("taskExecutor")
    @Override
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        System.out.println(Thread.currentThread());

        var gamePlayer = event.getGamePlayer();
        var playerId = gamePlayer.getId();
        var purchasedItems = gamePlayer.getPurchasedDonateItems();

        var document = mongoTemplate.findById(playerId, Document.class, "players-constant");
        if (document == null) return;

        var bees = document.getList("bees", String.class);
        for (var bee : bees) {
            if (!purchasedItems.contains(bee)) {
                playerService.addItem(gamePlayer, "certain-egg-%s".formatted(bee), 1);
                purchasedItems.add(bee);
            }
        }
    }

}
