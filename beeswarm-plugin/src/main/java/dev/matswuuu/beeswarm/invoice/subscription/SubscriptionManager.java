package dev.matswuuu.beeswarm.invoice.subscription;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.event.user.invoice.UserDonateEvent;
import dev.matswuuu.beeswarm.event.user.passiveability.UserEquipPassiveAbilityEvent;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.bootstarter.initializer.PropertiesReader;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.TransactionCategory;

import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SubscriptionManager implements Listener {

    Map<String, JsonObject> subscriptions = new HashMap<>();

    @Autowired
    public void setSubscriptions(PropertiesReader propertiesReader) {
        var subscriptionJson = propertiesReader.getJsonElement("donate", "subscriptions");
        for (var e : subscriptionJson.getAsJsonObject().entrySet())
            subscriptions.put(e.getKey(), e.getValue().getAsJsonObject());
    }

    @EventHandler
    public void onUserDonate(UserDonateEvent event) {
        if (event.getCategory() != TransactionCategory.SUBSCRIPTION) return;

        var user = event.getGamePlayer();
        var name = event.getName();
        if (user.getSubscriptions().containsKey(name)) {
            log.error("Duplicate subscription purchase! Player: {}, subscription: {}", user.getId(), name);
            return;
        }

        var subscription = new Subscription(name);
        user.getSubscriptions().put(name, subscription);
        user.getLimitedItemsPurchased().put(name, 1);
        new UserEquipPassiveAbilityEvent(user, subscription).callEvent();
    }

}
