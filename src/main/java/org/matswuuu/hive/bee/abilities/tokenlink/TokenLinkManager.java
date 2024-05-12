package org.matswuuu.hive.bee.abilities.tokenlink;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;

@GsonDeserializer(clazz = TokenLink.class, files = {"tokenLink"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class TokenLinkManager implements Manager, JsonDeserializer<TokenLink> {

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof TokenLink)) return;

        val user = event.getUser();
        val fb = event.getFlowerBlock();
        if (fb == null) return;

        new AdvancedModTransfer()
                .writeInt(fb.getX())
                .writeInt(fb.getY() + 1)
                .writeInt(fb.getZ())
                .send("bss:token_link", user);
    }

    @Override
    public TokenLink deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();

        return new TokenLink(name, localizedName);
    }

}
