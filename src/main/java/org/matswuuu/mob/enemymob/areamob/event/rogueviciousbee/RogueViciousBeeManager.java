package org.matswuuu.mob.enemymob.areamob.event.rogueviciousbee;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.util.AdvancedModTransfer;
import dev.matswuuu.util.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.event.DayTimeChangeEvent;
import org.matswuuu.event.mob.EventMobDefeatedEvent;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.field.FieldService;
import org.matswuuu.mob.enemymob.areamob.event.EventMobManager;
import org.matswuuu.token.TokenManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.world.BeeSwarmWorldService;
import ru.cristalix.core.i18n.I18n;

import java.util.*;

@Slf4j
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class RogueViciousBeeManager implements InitializableManager {

    Map<String, int[]> reward = new HashMap<>();
    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    FieldService fieldService;
    EventMobManager eventMobManager;
    TokenManager tokenManager;

    @NonFinal
    int giftedBonus;
    @NonFinal
    Spike spike;
    @NonFinal
    RogueViciousBee rogueViciousBee;

    @Override
    public void initialize() {
        val jsonObject = GsonUtility.readJsonObject("mob/enemymob/rogueViciousBee.json");
        giftedBonus = jsonObject.get("giftedBonus").getAsInt();
        for (val j : jsonObject.get("reward").getAsJsonArray()) {
            val obj = j.getAsJsonObject();
            val item = obj.get("item").getAsString();
            val amount = GsonUtility.getGson(obj.get("amount"), int[].class);

            reward.put(item, amount);
        }

//        AdvancedModTransfer.registerUserChannel("bss:spike_damage", (user, _) ->
//                userRepository.damage(user, 20));
    }

    @EventHandler
    private void onUserCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof Spike)) return;

        val user = event.getUser();
        val player = user.getPlayer();
        val field = spike.getField();

        val component = new TranslatableComponent(I18n.of("beeswarm.rogueviciousbee.found",
                player.getName(), field.getLocalizedName()));
        Bukkit.broadcast(component);

        removeSpike();

        val fieldArea = field.getArea();
        val area = new AxisAlignedBB(fieldArea.getFirst().getBlock(), fieldArea.getLast().getBlock());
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

        val component = new TranslatableComponent(message);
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

        val fields = new String[]{"clover", "spider", "cactus", "rose", "mountain"};
        val random = new Random();
        val field = fieldService.getField(fields[random.nextInt(fields.length)]);

        val loc = field.getRandomFlowerBlock().getBlock().getLocation();
        spike = new Spike(field, loc);
        tokenManager.add(spike, null, loc);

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
