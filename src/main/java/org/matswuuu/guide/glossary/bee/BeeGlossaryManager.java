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
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.hive.bee.BeeType;
import org.matswuuu.hive.bee.ability.AbstractAbility;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;

import java.util.*;
import java.util.stream.Collectors;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class BeeGlossaryManager implements InitializableManager {

    GsonManager gsonManager;
    List<BeeType> beeTypes;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerPlayerChannel("bss:request_ability", this::loadAbility);
    }

    public void loadGlossary(Player player) {
        val outData = new AdvancedModTransfer();

        val comparator = Comparator.comparing(type -> ((BeeType) type).getRarity());
        var types = new ArrayList<>(beeTypes);
        types.sort(comparator);

        for (val type : types) {
            var giftedBonus = type.getGiftedBonus().entrySet().stream()
                    .collect(Collectors.toMap(e -> e.getKey().getName(), Map.Entry::getValue));

            outData.writeString(type.getName())
                    .writeString(type.getLocalizedName())
                    .writeString(type.getColor().getName())
                    .writeString(type.getRarity().getName())
                    .writeInt(type.getGatherAmount())
                    .writeInt(type.getProductionAmount())
                    .writeInt(type.getDamage())
                    .writeMap(giftedBonus)
                    .writeStringCollection(type.getAbilities());
        }

        outData.send("bss:load_bee_glossary", player);
    }

    private void loadAbility(Player player, AdvancedModTransfer data) {
        val abilities = data.readStringArray();
        val outData = new AdvancedModTransfer();

        for (val abilityName : abilities) {
            val pair = gsonManager.getCacheJson(abilityName);
            val ability = (AbstractAbility) gsonManager.getGson(pair.getFirst(), pair.getSecond());

            outData.writeString(ability.getName())
                    .writeString(ability.getLocalizedName())
                    .writeString(ability.getDescription());
        }

        outData.send("bss:load_bee_ability", player);
    }

}
