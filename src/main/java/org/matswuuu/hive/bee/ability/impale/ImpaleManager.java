package org.matswuuu.hive.bee.ability.impale;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.shop.single.item.ItemSingleShop;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.Random;

@GsonDeserializer(clazz = ItemSingleShop.class, files = {"impale"})
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class ImpaleManager implements Manager, JsonDeserializer<Impale> {

    BeeManager beeManager;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof Impale impale)) return;

        val user = event.getUser();
        val stats = user.getStats();
        val viciousBee = beeManager.getBee(user, "vicious");

        double damage = impale.getBaseDamage();
        if (viciousBee.isGifted()) damage += impale.getBaseDamage();
        damage *= stats.get(Stats.BEE_ATTACK);
        damage = beeManager.multiplyCritical(user, damage);

        val targets = user.getTargetMobs();
        val singleDamage = (int) (damage / targets.size());
        for (val target : targets)
            target.setHealth(target.getHealth() - singleDamage);

        new AdvancedModTransfer().send("bss:impale", user);
    }

    @Override
    public Impale deserialize(JsonElement json, Type type,
                              JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val baseDamage = jsonObject.get("baseDamage").getAsInt();
        val giftedDamage = jsonObject.get("giftedDamage").getAsInt();

        return new Impale(name, localizedName, baseDamage, giftedDamage);
    }

}
