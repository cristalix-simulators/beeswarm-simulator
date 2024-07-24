package dev.matswuuu.beeswarm.invoice.subscription;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.event.user.invoice.UserDonateEvent;
import dev.matswuuu.beeswarm.event.user.passiveability.UserEquipPassiveAbilityEvent;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.TransactionCategory;

import java.util.HashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SubscriptionManager implements Listener {

    Map<String, JsonObject> subscriptions = new HashMap<>();

//    @Override
//    public void initialize() {
//        for (var j : GsonUtility.readJsonArray("donate/subscription.json"))
//            subscriptions.put(j.getAsJsonObject().get("name").getAsString(), j.getAsJsonObject());
//    }

    @EventHandler
    public void onUserDonate(UserDonateEvent event) {
        if (event.getCategory() != TransactionCategory.SUBSCRIPTION) return;

        var user = event.getGamePlayer();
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

}
