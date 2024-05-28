package org.matswuuu.item.craftable.usable.boostitem;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.effect.Effect;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.event.item.UserEffectEndEvent;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.utils.annotations.RepeatingTask;
import ru.cristalix.core.i18n.I18n;

import java.lang.reflect.Type;
import java.util.*;

@GsonDeserializer(clazz = BoostItem.class, files = {"boostItem"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class BoostItemManager implements InitializableManager, JsonDeserializer<BoostItem> {

    @Getter
    Map<UUID, Map<String, EffectContainer>> active = new HashMap<>();
    UserRepository userRepository;
    ItemManager itemManager;

    @NonFinal
    List<BoostItem> boostItems;

    @Override
    public void initialize() {
        boostItems = itemManager.getItems(BoostItem.class);
    }

    public Map<String, EffectContainer> getUserEffects(User user) {
        val uuid = user.getUuid();
        active.putIfAbsent(uuid, new LinkedHashMap<>());

        return active.get(uuid);
    }

    public void send(User user, EffectContainer container) {
        val name = container.getEffect().getEffectName();
        val amount = getUserEffects(user).get(name).getAmount();

        new AdvancedModTransfer()
                .writeString(name)
                .writeString(container.getTexture())
                .writeInt(amount)
                .writeLong(container.getStart())
                .writeLong(container.getEnd())
                .send("bss:add_effect", user);
    }

    public void execute(User user, Effect effect) {
        val effects = getUserEffects(user);
        val name = effect.getEffectName();

        effects.putIfAbsent(name, new EffectContainer(effect, name));
        effects.computeIfPresent(name, (_, v) -> update(user, v));

        send(user, effects.get(name));
    }

    public EffectContainer update(User user, EffectContainer container) {
        container.resetTime();

        val effect = container.getEffect();
        val amount = container.getAmount();
        if (amount < effect.getMax()) {
            container.setAmount(amount + 1);
            userRepository.changeStats(user, effect.getBuffs(), 1);
        }

        return container;
    }

    public void remove(User user, EffectContainer container) {
        val effect = container.getEffect();
        userRepository.changeStats(user, effect.getBuffs(), -1 * container.getAmount());

        val name = effect.getEffectName();
        getUserEffects(user).remove(name);

        new AdvancedModTransfer()
                .writeString(name)
                .send("bss:remove_effect", user);
    }

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof BoostItem boostItem)) return;

        val user = event.getUser();
        val effects = getUserEffects(user);

        val stop = boostItem.getStop();
        for (val i : stop) {
            val container = effects.get(i);
            if (container != null) remove(user, container);
        }

        val itemName = boostItem.getName();
        for (val i : boostItems) {
            if (i.getStop().contains(itemName) &&
                    effects.containsKey(i.getName())) {
                MessageUtil.sendMessage(user, "beeswarm.boostitem.parallelusage");
                return;
            }
        }

        execute(user, boostItem);
        userRepository.changeItemAmount(user, boostItem, -1);
    }

    @EventHandler
    public void onUserEffectEnd(UserEffectEndEvent event) {
        val container = event.getEffectContainer();
        if (container.getClass() != EffectContainer.class) return;

        val user = event.getUser();

        remove(user, container);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();
        val uuid = player.getUniqueId();

        val effects = active.get(uuid);
        if (effects != null) {
            User user = player.getBungeePlayer();
            for (val e : effects.values())
                if (e.getClass() == EffectContainer.class) send(user, e);
        }
    }

    @Override
    public BoostItem deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val duration = jsonObject.get("duration").getAsInt();
        val buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));
        val cost = GsonUtility.getItemMap(jsonObject.get("cost"));

        val args = buffs.values().stream().map(v -> STR."\{(int) (v * 100)}%").toArray();
        val description = I18n.of(jsonObject.get("description").getAsString(), args);

        Set<String> stop = jsonObject.has("stop") ?
                context.deserialize(jsonObject.get("stop").getAsJsonArray(), Set.class) :
                new HashSet<>();

        return new BoostItem(name, localizedName, description, cost, duration, buffs, stop);
    }

    @RepeatingTask(period = 20)
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public final class EffectTimer extends BukkitRunnable {

        @Override
        public void run() {
            val current = System.currentTimeMillis();

            for (val player : Bukkit.getOnlinePlayers()) {
                User user = player.getBungeePlayer();

                for (val container : Set.copyOf(getUserEffects(user).values())) {
                    val effect = container.getEffect();

                    if (container.getStart() < current - effect.getDuration() * 1_000L)
                        new UserEffectEndEvent(user, container).callEvent();
                }
            }
        }

    }

}