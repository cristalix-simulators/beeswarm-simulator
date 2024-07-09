package org.matswuuu.hive.bee.ability.tokenlink;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.token.TokenService;

import java.lang.reflect.Type;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class TokenLinkManager implements Manager, JsonDeserializer<TokenLink> {

    TokenService tokenService;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof TokenLink)) return;

        var user = event.getUser();
        var fb = event.getFlowerBlock();
        if (fb == null) return;

        tokenService.collectAll(user.getPlayer());

        var location = fb.getLocation();
        new AdvancedModTransfer()
                .writeInt(location.getBlockX())
                .writeInt(location.getBlockY() + 1)
                .writeInt(location.getBlockZ())
                .send("bss:token_link", user);
    }

    @Override
    public TokenLink deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
        var jsonObject = json.getAsJsonObject();

        var name = jsonObject.get("name").getAsString();
        var localizedName = jsonObject.get("localizedName").getAsString();
        var description = jsonObject.get("description").getAsString();

        return new TokenLink(name, localizedName, description);
    }

}
