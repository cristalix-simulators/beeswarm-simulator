package dev.matswuuu.beeswarm.item.amulet;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.LoadingCache;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.passiveability.UserEquipPassiveAbilityEvent;
import dev.matswuuu.beeswarm.event.user.passiveability.UserRemovePassiveAbilityEvent;
import dev.matswuuu.beeswarm.event.user.stats.UserStatsChangeEvent;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AmuletManager {

    @Qualifier("amuletsJson")
    Map<String, JsonObject> amuletsJson;
    Cache<UUID, Amulet> newAmuletsCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    private Map<Stats, Float> deserializeBuffs(JsonElement json, int amount) {
        var jsonObject = json.getAsJsonObject();
        var originalList =  new ArrayList<>(jsonObject.entrySet().stream().toList());
        Collections.shuffle(originalList);

        amount = amount == 0 ? originalList.size() / 2 : amount;
        var random = new Random();
        var map = new EnumMap<Stats, Float>(Stats.class);

        int i = 0;
        while (i < amount) {
            var e = originalList.get(i);
            var stats = Stats.valueOf(e.getKey());
            var obj = e.getValue().getAsJsonObject();
            var min = obj.get("min").getAsDouble();
            var max = obj.get("max").getAsDouble();

            var value = min >= max ? max : Math.round(random.nextDouble(min, max) * 100F) / 100F;
            map.put(stats, (float) value);

            i++;
        }

        return map;
    }

    private Amulet deserializeAmulet(String amuletName) {
        var jsonObject = getJson(amuletName);
        var name = jsonObject.get("name").getAsString();
        var amuletType = jsonObject.get("type").getAsString();

        var buffs = new EnumMap<Stats, Float>(Stats.class);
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

    public JsonObject getJson(String amuletName) {
        return amuletsJson.get(amuletName);
    }

    public void createAmulet(User user, String amuletName) {
        var amulet = deserializeAmulet(amuletName);
        var previousAmulet = user.getAmulets().get(amulet.getAmuletType());

        if (previousAmulet == null) {
            I18n.sendTranslatableMessage(user, I18N.BEESWARM_AMULET_EQUIP_AMULET, amulet.getLocalizedName());
            new UserEquipPassiveAbilityEvent<>(user, amulet).callEvent();
        } else {
            var uuid = user.getId();
            newAmuletsCache.put(uuid, amulet);
            ModTransferManager.get().send(ModTransferChannel.AMULET_CONFIRMATION_SCREEN_OPEN, user,
                    previousAmulet.getName(),
                    ItemUtil.getCharacteristics(previousAmulet.getBuffs(), true),
                    amuletName,
                    ItemUtil.getCharacteristics(amulet.getBuffs(), true)
            );
        }
    }

    @MessageHandler(ModTransferChannel.NEW_AMULET_CONFIRM)
    public void onConfirm(@Sender User user) {
        var uuid = user.getId();
        var amulet = newAmuletsCache.getIfPresent(uuid);
        if (amulet == null) return;

        I18n.sendTranslatableMessage(user, I18N.BEESWARM_AMULET_EQUIP_AMULET, amulet.getLocalizedName());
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

        if (previousAmulet != null && !previousAmulet.equals(amulet)) {
            var buffs = previousAmulet.getBuffs();
            new UserStatsChangeEvent(user, buffs, -1).callEvent();
            new UserRemovePassiveAbilityEvent(user, previousAmulet).callEvent();
        }

        new UserStatsChangeEvent(user, amulet.getBuffs(), 1).callEvent();
        user.getAmulets().put(amuletType, amulet);
        ModTransferManager.get().send(
                ModTransferChannel.AMULET_EQUIP, user, amuletType, amulet.getName());
    }

}
