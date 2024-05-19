package org.matswuuu.item.craftable.usable.boostitem;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.Stats;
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

import java.lang.reflect.Type;
import java.util.*;

@GsonDeserializer(clazz = BoostItem.class, files = {"boostItem"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class BoostItemManager implements InitializableManager, JsonDeserializer<BoostItem> {

    UserRepository userRepository;
    ItemManager itemManager;

    @NonFinal
    List<BoostItem> boostItems;

    @Override
    public void initialize() {
        boostItems = itemManager.getItems(BoostItem.class);
    }

    public void execute(User user, Effect effect) {
        val effects = user.getEffects();
        val name = effect.getEffectName();

        effects.computeIfPresent(name, (_, v) -> update(user, v));
        effects.putIfAbsent(name, update(user, new EffectContainer(effect)));

        val amount = effects.get(name).getAmount();
        val duration = effect.getDuration();

        new AdvancedModTransfer()
                .writeString(name)
                .writeString(name)
                .writeInt(amount)
                .writeDouble(duration)
                .send("bss:add_effect", user);
    }

    public EffectContainer update(User user, EffectContainer container) {
        val effect = container.getEffect();
        container.setTime(System.currentTimeMillis());

        val amount = container.getAmount();
        if (amount < effect.getMax()) {
            container.setAmount(amount + 1);
            updateStats(user, effect.getBuffs(), 1);
        }

        return container;
    }

    public void remove(User user, EffectContainer container) {
        val effect = container.getEffect();
        updateStats(user, effect.getBuffs(), -1);

        val name = effect.getEffectName();
        user.getEffects().remove(name);

        new AdvancedModTransfer()
                .writeString(name)
                .send("bss:remove_effect", user);
    }

    private void updateStats(User user, Map<Stats, Double> buffs, int m) {
        for (val e : buffs.entrySet())
            user.changeStats(e.getKey(), e.getValue() * m);
    }

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof BoostItem boostItem)) return;

        val user = event.getUser();
        val effects = user.getEffects();

        val stop = boostItem.getStop();
        for (val i : stop) {
            val container = effects.get(i);
            if (container != null)
                remove(user, container);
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
    public void onUserEffectEnds(UserEffectEndEvent event) {
        val container = event.getEffectContainer();
        if (container.getClass() != EffectContainer.class) return;

        val user = event.getUser();

        remove(user, container);
    }

    @Override
    public BoostItem deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = jsonObject.get("description").getAsString();
        val duration = jsonObject.get("duration").getAsInt();
        val buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));
        val cost = GsonUtility.getItemMap(jsonObject.get("cost"));

        Set<String> stop = jsonObject.has("stop") ?
                context.deserialize(jsonObject.get("stop").getAsJsonArray(), Set.class) :
                new HashSet<>();

        return new BoostItem(name, localizedName, description, cost, duration, buffs, stop);
    }

}