package org.matswuuu.invoice.subscription;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.invoice.UserDonateEvent;
import org.matswuuu.event.user.UserEquipPassiveAbilityEvent;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import ru.cristalix.core.invoice.TransactionCategory;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class SubscriptionManager implements InitializableManager, JsonDeserializer<Subscription> {

    Map<String, JsonObject> subscriptions = new HashMap<>();

    @Override
    public void initialize() {
        for (var j : GsonUtility.readJsonArray("donate/subscription.json"))
            subscriptions.put(j.getAsJsonObject().get("name").getAsString(), j.getAsJsonObject());
    }

    @EventHandler
    public void onUserDonate(UserDonateEvent event) {
        if (event.getCategory() != TransactionCategory.SUBSCRIPTION) return;

        var user = event.getUser();
        var name = event.getName();
        if (user.getSubscriptions().containsKey(name)) return;

        var subscription = deserialize(name);

        user.getSubscriptions().put(name, subscription);
        user.getLimitedItemsPurchased().put(name, 1);
        new UserEquipPassiveAbilityEvent(user, subscription).callEvent();
    }

    private Subscription deserialize(String name) {
        var obj = subscriptions.get(name);
        var localizedName = obj.get("localizedName").getAsString();
        var texture = Utils.getTexturedItemStack(name);

        return new Subscription(name, localizedName, texture);
    }

    @Override
    public Subscription deserialize(JsonElement jsonElement, Type type,
                                    JsonDeserializationContext context) {
        var name = jsonElement.getAsString();

        return deserialize(name);
    }

}
