package org.matswuuu.hive.bee.abilities.impale;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.hive.bee.abilities.goo.Glob;
import org.matswuuu.injection.Manager;
import org.matswuuu.shop.single.item.ItemSingleShop;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;

@GsonDeserializer(clazz = ItemSingleShop.class, files = {"impale"})
public class ImpaleManager implements Manager, JsonDeserializer<Impale> {

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof Impale impale)) return;

        val user = event.getUser();

        new AdvancedModTransfer()
                .send("bss:impale", user);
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
