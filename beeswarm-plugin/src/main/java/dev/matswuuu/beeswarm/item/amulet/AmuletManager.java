package dev.matswuuu.beeswarm.item.amulet;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.passiveability.UserEquipPassiveAbilityEvent;
import dev.matswuuu.beeswarm.event.user.passiveability.UserRemovePassiveAbilityEvent;
import dev.matswuuu.beeswarm.event.user.stats.UserStatsChangeEvent;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AmuletManager {

    Cache<UUID, Amulet> newAmuletsCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();
    Map<String, JsonObject> amuletsJson;

    private Map<Stats, Double> deserializeBuffs(JsonElement json, int amount) {
        var jsonObject = json.getAsJsonObject();
        var originalList =  new ArrayList<>(jsonObject.entrySet().stream().toList());
        Collections.shuffle(originalList);

        amount = amount == 0 ? originalList.size() / 2 : amount;
        var random = new Random();
        var map = new EnumMap<Stats, Double>(Stats.class);

        int i = 0;
        while (i < amount) {
            var e = originalList.get(i);
            var stats = Stats.valueOf(e.getKey());
            var obj = e.getValue().getAsJsonObject();
            var min = obj.get("min").getAsDouble();
            var max = obj.get("max").getAsDouble();

            var value = min >= max ? max : Math.round(random.nextDouble(min, max) * 100.0) / 100.0;
            map.put(stats, value);

            i++;
        }

        return map;
    }

    private Amulet deserializeAmulet(String amuletName) {
        var jsonObject = amuletsJson.get(amuletName);
        var name = jsonObject.get("name").getAsString();
        var amuletType = jsonObject.get("type").getAsString();

        var buffs = new EnumMap<Stats, Double>(Stats.class);
        if (jsonObject.has("guaranteedBuffs")) {
            buffs.putAll(deserializeBuffs(jsonObject.get("guaranteedBuffs"), 0));
            buffs.putAll(deserializeBuffs(jsonObject.get("possibleBuffs"), 0));
        } else {
            var buffsAmount = jsonObject.get("buffsAmount").getAsInt();
            buffs.putAll(deserializeBuffs(jsonObject.get("buffs"), buffsAmount));
        }

        return Amulet.builder()
                .name(name)
                .amuletType(amuletType)
                .buffs(buffs)
                .build();
    }

    public void createAmulet(User user, String amuletName) {
        var amulet = deserializeAmulet(amuletName);
        var amuletType = amulet.getAmuletType();
        var previousAmulet = user.getAmulets().get(amuletType);

        if (previousAmulet == null) {
            MessageUtil.sendMessage(user, "beeswarm.amulet.playerquipedamulet");
            new UserEquipPassiveAbilityEvent<>(user, amulet).callEvent();
        } else {
            newAmuletsCache.put(user.getId(), amulet);

            //        new AdvancedModTransfer()
//                .writeString(previousAmulet.getName())
//                .writeString(previousAmulet.getLocalizedName())
//                .writeStringCollection(getBuffsArray(previousAmulet))
//                .writeString(amulet.getName())
//                .writeString(amulet.getLocalizedName())
//                .writeStringCollection(getBuffsArray(amulet))
//                .send("bss:open_amulet_menu", user);
        }
    }

    @MessageHandler(ModTransferChannel.NEW_AMULET_CONFIRM)
    public void onConfirm(@Sender User user) {
        var uuid = user.getId();
        var amulet = newAmuletsCache.getIfPresent(uuid);
        if (amulet == null) return;

        MessageUtil.sendMessage(user, "beeswarm.amulet.playerquipedamulet");
        new UserEquipPassiveAbilityEvent<>(user, amulet).callEvent();
        newAmuletsCache.invalidate(uuid);
    }

    @MessageHandler(ModTransferChannel.NEW_AMULET_DECLINE)
    public void onDecline(@Sender Player player) {
        newAmuletsCache.invalidate(player.getUniqueId());
    }

    @GenericEventHandler
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        newAmuletsCache.invalidate(event.getGamePlayer().getId());
    }

    @GenericEventHandler
    public void onUserEquipPassiveAbility(UserEquipPassiveAbilityEvent<Amulet> event) {
        var user = event.getGamePlayer();
        var amulet = event.getPassiveAbility();
        var amuletType = amulet.getAmuletType();
        var previousAmulet = user.getAmulets().get(amuletType);

        if (previousAmulet != null) {
            var buffs = previousAmulet.getBuffs();
            new UserStatsChangeEvent(user, buffs, -1).callEvent();
            new UserRemovePassiveAbilityEvent(user, previousAmulet).callEvent();
        }

        new UserStatsChangeEvent(user, amulet.getBuffs(), 1).callEvent();
        user.getAmulets().put(amuletType, amulet);

        var texture = Utils.getTexturedItemStack(amulet.getName());

//        new AdvancedModTransfer()
//                .writeString(amuletType)
//                .writeItem(texture)
//                .send("bss:equip_amulet", user);

    }

}
