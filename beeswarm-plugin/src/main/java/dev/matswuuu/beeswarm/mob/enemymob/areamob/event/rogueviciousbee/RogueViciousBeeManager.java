package dev.matswuuu.beeswarm.mob.enemymob.areamob.event.rogueviciousbee;

import dev.matswuuu.beeswarm.event.DayTimeChangeEvent;
import dev.matswuuu.beeswarm.event.user.mob.EventMobDefeatedEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.mob.enemymob.areamob.event.EventMobManager;
import dev.matswuuu.beeswarm.token.TokenService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.GsonUtility;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import dev.matswuuu.util.boundingbox.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;

import java.util.*;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class RogueViciousBeeManager implements Listener {

    Map<String, int[]> reward = new HashMap<>();
    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    FieldService fieldService;
    EventMobManager eventMobManager;
    TokenService tokenService;

    @NonFinal
    int giftedBonus;
    @NonFinal
    Spike spike;
    @NonFinal
    RogueViciousBee rogueViciousBee;

    public void initialize() {
        var jsonObject = GsonUtility.readJsonObject("mob/enemymob/rogueViciousBee.json");
        giftedBonus = jsonObject.get("giftedBonus").getAsInt();
        for (var j : jsonObject.get("reward").getAsJsonArray()) {
            var obj = j.getAsJsonObject();
            var item = obj.get("item").getAsString();
            var amount = GsonUtility.getGson(obj.get("amount"), int[].class);

            reward.put(item, amount);
        }

//        AdvancedModTransfer.registerUserChannel("bss:spike_damage", (user, _) ->
//                userRepository.damage(user, 20));
    }

    @EventHandler
    private void onUserCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof Spike)) return;

        var user = event.getGamePlayer();
        var player = user.getPlayer();
        var field = spike.getField();

        var component = new TranslatableComponent(I18n.of("beeswarm.rogueviciousbee.found",
                player.getName(), field.getLocalizedName()));
        Bukkit.broadcast(component);

        removeSpike();

        var fieldArea = field.getArea();
        var area = new AxisAlignedBB(fieldArea.getFirst().getBlock(), fieldArea.getLast().getBlock());
        rogueViciousBee = new RogueViciousBee(eventMobManager.countMobHealth(), area, field);
        eventMobManager.addMob(rogueViciousBee);
    }

    private void removeSpike() {
        spike.remove();
        spike = null;
    }

    private void defeat(String message) {
        new AdvancedModTransfer().sendToEveryone("bss:vicious_left");

        rogueViciousBee = null;

        var component = new TranslatableComponent(message);
        Bukkit.broadcast(component);
    }

    @EventHandler
    public void onDay(DayTimeChangeEvent event) {
        if (!event.isDay()) return;

        if (spike != null) removeSpike();
        else if (rogueViciousBee != null) defeat("beeswarm.rogueviciousbee.left");
    }

    @EventHandler
    public void onNight(DayTimeChangeEvent event) {
        if (event.isDay()) return;

        var fields = new String[]{"clover", "spider", "cactus", "rose", "mountain"};
        var random = new Random();
        var field = fieldService.getField(fields[random.nextInt(fields.length)]);

        var loc = field.getRandomFlowerBlock().getBlock().getLocation();
        spike = new Spike(field, loc);
        tokenService.add(spike, null, loc);

//        log.info("RogueViciousBee spawned: {}, {} {} {}", beeSwarmWorldService.getWorldData(loc.getWorld()).getWorldName(),
//                loc.getX(), loc.getY(), loc.getZ());
    }

    @EventHandler
    public void onEventMobDefeated(EventMobDefeatedEvent event) {
        if (!event.getMob().equals(rogueViciousBee)) return;

        eventMobManager.giveReward(rogueViciousBee, reward, giftedBonus);
        defeat("beeswarm.rogueviciousbee.defeated");
    }

}
