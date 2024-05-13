package org.matswuuu.structures.singleshop;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.World;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.event.shop.UserSingleShopBuyEvent;
import org.matswuuu.structures.WorldManager;
import org.matswuuu.structures.converter.InstantConverter;
import org.matswuuu.user.User;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Pair;
import ru.cristalix.core.math.V3;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class SingleShopManager implements InitializableManager {

    Map<String, SingleShop> shops = new HashMap<>();
    WorldManager worldManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerUserChannel("bss:singleshop_buy", (u, data) -> {
            val name = data.readString();
            new UserSingleShopBuyEvent(u, name).callEvent();
        });
    }

    public void addShop(SingleShop shop) {
        shops.put(shop.getName(), shop);
    }

}
