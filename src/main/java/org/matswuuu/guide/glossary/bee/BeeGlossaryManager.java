package org.matswuuu.guide.glossary.bee;

import com.google.gson.JsonObject;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.base.egg.EggManager;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.wada.util.ModTransfer;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.stream.Collectors;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class BeeGlossaryManager implements InitializableManager {

    GsonManager gsonManager;
    EggManager eggManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerPlayerChannel("bss:request_bee_glos", this::loadGlossary);
        AdvancedModTransfer.registerPlayerChannel("bss:request_ability", this::loadAbility);
    }

    private void loadGlossary(Player player, AdvancedModTransfer data) {
        val outData = new AdvancedModTransfer();

        val beeTypes = eggManager.getBeeTypes().values().stream()
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        val comparator = Comparator.comparing(j -> {
            val jsonObject = (JsonObject) j;
            return Bee.Rarity.valueOf(jsonObject.get("rarity").getAsString());
        });
        beeTypes.sort(comparator);

        for (val j : beeTypes) {
            val jsonObject = j.getAsJsonObject();
            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val color = Bee.Color.valueOf(jsonObject.get("color").getAsString());
            val rarity = Bee.Rarity.valueOf(jsonObject.get("rarity").getAsString());
            val gatherAmount = jsonObject.get("gatherAmount").getAsInt();
            val productionAmount = jsonObject.get("productionAmount").getAsInt();
            val damage = jsonObject.get("damage").getAsInt();
            val giftedBonus = new HashMap<>();
            for (val e : jsonObject.get("giftedBonus").getAsJsonObject().entrySet())
                giftedBonus.put(Stats.valueOf(e.getKey()).getName(), e.getValue().getAsDouble());
            val abilities = GsonUtility.getGson(jsonObject.get("abilities"), String[].class);

            outData.writeString(name)
                    .writeString(localizedName)
                    .writeString(color.getName())
                    .writeString(rarity.getName())
                    .writeInt(gatherAmount)
                    .writeInt(productionAmount)
                    .writeInt(damage)
                    .writeMap(giftedBonus)
                    .writeStringArray(abilities == null ? new String[0] : abilities);
        }

        outData.send("bss:load_bee_glossary", player);
    }

    private void loadAbility(Player player, AdvancedModTransfer data) {
        val abilities = data.readStringArray();
        val outData = new AdvancedModTransfer();

        for (val ability : abilities) {
            val jsonObject = gsonManager.getCacheJson(ability).getFirst().getAsJsonObject();
            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();

            outData.writeString(name)
                    .writeString(localizedName)
                    .writeString(description);
        }

        outData.send("bss:load_bee_ability", player);
    }

}
