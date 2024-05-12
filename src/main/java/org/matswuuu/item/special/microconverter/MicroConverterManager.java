package org.matswuuu.item.special.microconverter;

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
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.structures.converter.InstantConverterManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;

@GsonDeserializer(clazz = MicroConverter.class, files = {"microConverter"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class MicroConverterManager implements Manager, JsonDeserializer<MicroConverter> {

    UserRepository userRepository;
    InstantConverterManager instantConverterManager;

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof MicroConverter microConverter)) return;

        val user = event.getUser();

        if (instantConverterManager.convert(user))
            userRepository.changeItemAmount(user, microConverter, -1);
    }

    @Override
    public MicroConverter deserialize(JsonElement json, Type type,
                                      JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = jsonObject.get("description").getAsString();

        return new MicroConverter(name, localizedName, description);
    }

}
