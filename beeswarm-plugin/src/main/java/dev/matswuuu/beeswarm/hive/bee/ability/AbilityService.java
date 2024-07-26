package dev.matswuuu.beeswarm.hive.bee.ability;

import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.bootstarter.initializer.PropertiesReader;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.scheduler.BukkitRunnable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AbilityService extends BukkitRunnable {


//    UserRepository userRepository;
//    WorldService worldService;
//    FieldService fieldService;
//    TokenManager tokenManager;
//

    PropertiesReader propertiesReader;

    public AbstractAbility createAbility(String name) {
        return null;
    }


    @Override
    public void run() {
//        for (var user : userRepository.getOnlineUsers()) {
//            var player = user.getPlayer();
//            if (user.getTargetMobs().isEmpty()) {
//                var field = fieldService.getField(player);
//                if (field == null) continue;
//
//                for (var bee : user.getBees().values()) {
//                    if ((bee != null) && checkCooldown(bee, user))
//                        createToken(bee, user, AbstractAbility.AbilityType.POLLEN,
//                                field.getRandomFlowerBlock().getBlock().getLocation());
//                }
//            } else {
//                for (var bee : user.getBees().values()) {
//                    if ((bee != null) && checkCooldown(bee, user))
//                        createToken(bee, user, AbstractAbility.AbilityType.ATTACK, player.getLocation());
//                }
//            }
//        }
    }
//
    private boolean checkCooldown(Bee bee, User user) {
//        var rate = user.getStats().get(Stats.BEE_ABILITY_RATE);
//        var random = new Random();
//        var randomTime = 30 + random.nextInt(10);
//        var cooldown = randomTime * 1_000 - 30 * 1_000 * rate;
//
//        var current = System.currentTimeMillis();
//        if (bee.getLastToken() > current - cooldown) return false;
//
//        bee.setLastToken(current);
        return true;
    }
//
    public void createToken(Bee bee, User user, AbstractAbility.AbilityType type, Location location) {
////        var pollenAbilities = bee.getBeeType().getAbilities().values().stream()
////                .filter(a -> (a.getType() == type) || (a.getType() == AbstractAbility.AbilityType.OTHER))
////                .toList();
////        if (pollenAbilities.isEmpty()) return;
////
////        var random = new Random();
////        var ability = pollenAbilities.get(random.nextInt(pollenAbilities.size()));
////
////        createToken(bee, user, ability, location);
    }
//
    public void createToken(Bee bee, User user, AbstractAbility ability, Location location) {
//        ability.setTimeCreated(System.currentTimeMillis());
//        new AdvancedModTransfer()
//                .writeUUID(ability.getUuid())
//                .writeString(worldService.getWorldData(user.getPlayer().getWorld()).getWorldName())
//                .writeItem(ability.getTexture())
//                .writeUUID(bee.getUuid())
//                .writeDouble(location.getX())
//                .writeDouble(location.getY())
//                .writeDouble(location.getZ())
//                .send("bss:spawn_bee_token", user);
//
//        tokenManager.add(ability, user.getUuid(), location);
    }

}
