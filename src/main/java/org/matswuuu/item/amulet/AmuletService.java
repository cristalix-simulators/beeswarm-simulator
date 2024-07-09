package org.matswuuu.item.amulet;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.matswuuu.event.user.UserEquipPassiveAbilityEvent;
import org.matswuuu.event.user.UserRemovePassiveAbilityEvent;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.mongo.UserDataService;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.utils.Utils;
import org.matswuuu.user.data.Stats;
import org.matswuuu.user.data.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.core.i18n.I18n;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AmuletService implements MessageListener {

    Cache<UUID, Amulet> newAmuletsCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();
    UserDataService userDataService;
    UserRepository userRepository;

    @MessageHandler(channel = "bss:amulet_confirm")
    public void onPlayerConfirm(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player);
        var uuid = user.getId();
        var amulet = newAmuletsCache.getIfPresent(uuid);
        if (amulet == null) return;

        equipAmulet(amulet, user);
        newAmuletsCache.invalidate(uuid);
    }

    @MessageHandler(channel = "bss:amulet_decline")
    public void onPlayerDecline(Player player, AdvancedModTransfer data) {
        newAmuletsCache.invalidate(player.getUniqueId());
    }

    public void createAmulet(String name, User user) {
//        var json = gsonManager.getCacheJson(name).getFirst();
//        var amulet = deserialize(json);
//
//        var amuletType = amulet.getAmuletType();
//        var previousAmulet = user.getAmulets().get(amuletType);
//
//        if (previousAmulet == null)
//            equipAmulet(amulet, user);
//        else
//            confirmAmulet(previousAmulet, amulet, user);
    }

    private void confirmAmulet(Amulet previousAmulet, Amulet amulet, User user) {
        newAmuletsCache.put(user.getId(), amulet);

        new AdvancedModTransfer()
                .writeString(previousAmulet.getName())
                .writeString(previousAmulet.getLocalizedName())
                .writeStringCollection(getBuffsArray(previousAmulet))
                .writeString(amulet.getName())
                .writeString(amulet.getLocalizedName())
                .writeStringCollection(getBuffsArray(amulet))
                .send("bss:open_amulet_menu", user);
    }

    private List<String> getBuffsArray(Amulet amulet) {
        return amulet.getBuffs().entrySet().stream()
                .map(e -> I18n.of(e.getKey().getName(), (int) (e.getValue() * 100), "%"))
                .toList();
    }

    public void equipAmulet(Amulet amulet, User user) {
        var amuletType = amulet.getAmuletType();
        var amulets = user.getAmulets();
        var previousAmulet = amulets.get(amuletType);
        if (previousAmulet != null) {
            var buffs = previousAmulet.getBuffs();
            userRepository.changeStats(user, buffs, -1);
            new UserRemovePassiveAbilityEvent(user, previousAmulet).callEvent();
        }

        userRepository.changeStats(user, amulet.getBuffs(), 1);
        user.getAmulets().put(amuletType, amulet);

        var texture = Utils.getTexturedItemStack(amulet.getName());

        new AdvancedModTransfer()
                .writeString(amuletType)
                .writeItem(texture)
                .send("bss:equip_amulet", user);

        MessageUtil.sendMessage(user, "beeswarm.amulet.playerquipedamulet");

        new UserEquipPassiveAbilityEvent(user, amulet).callEvent();
    }

    public Map<Stats, Double> deserializeBuffs(JsonElement json, int amount) {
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

    private Amulet deserialize(JsonElement json) {
        var jsonObject = json.getAsJsonObject();

        var name = jsonObject.get("name").getAsString();
        var localizedName = jsonObject.get("localizedName").getAsString();
        var description = jsonObject.get("description").getAsString();
        var amuletType = jsonObject.get("type").getAsString();

        var buffs = new EnumMap<Stats, Double>(Stats.class);
        if (jsonObject.has("guaranteedBuffs")) {
            buffs.putAll(deserializeBuffs(jsonObject.get("guaranteedBuffs"), 0));
            buffs.putAll(deserializeBuffs(jsonObject.get("possibleBuffs"), 0));
        } else {
            var buffsAmount = jsonObject.get("buffsAmount").getAsInt();
            buffs.putAll(deserializeBuffs(jsonObject.get("buffs"), buffsAmount));
        }

        return new Amulet(name, localizedName, description, amuletType, buffs);
    }

}
