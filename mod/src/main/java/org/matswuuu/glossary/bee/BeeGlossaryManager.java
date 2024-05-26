package org.matswuuu.glossary.bee;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.checkerframework.checker.units.qual.N;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeGlossaryManager implements InitializableManager {

    List<BeeElement> beeElements = new ArrayList<>();
    Map<String, BeeAbilityElement> abilityElements = new HashMap<>();

    @NonFinal
    BeeGlossaryScreen beeGlossaryScreen;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:load_bee_glossary", this::loadGlossary);
        AdvancedModTransfer.registerChannel("bss:load_bee_ability", this::loadAbility);
    }

    private void loadGlossary(AdvancedModTransfer data) {
        while (data.isReadable()) {
            val name = data.readString();
            val localizedName = data.readString();
            val color = data.readString();
            val rarity = data.readString();
            val gatherAmount = data.readInt();
            val productionAmount = data.readInt();
            val damage = data.readInt();
            val giftedBonus = data.readMap(String.class, double.class);
            val abilities = data.readStringCollection(new ArrayList<>());

            beeElements.add(new BeeElement(name, localizedName, color, rarity, gatherAmount, productionAmount,
                    damage, giftedBonus, abilities));
        }

        beeGlossaryScreen = new BeeGlossaryScreen(this, beeElements);
        openGlossary();
    }

    private void loadAbility(AdvancedModTransfer data) {
        val abilities = new ArrayList<String>();

        while (data.isReadable()) {
            val name = data.readString();
            val localizedName = data.readString();
            val description = data.readString();

            abilities.add(name);
            abilityElements.put(name, new BeeAbilityElement(name, localizedName, description));
        }

        openAbilities(abilities);
    }

    public void openGlossary() {
        if (beeElements.isEmpty()) {
            Utils.openWaitingScreen();
            new AdvancedModTransfer().send("bss:request_bee_glos");
        } else
            beeGlossaryScreen.open();
    }

    public void openAbilities(List<String> abilities) {
        val unloadedAbilities = abilities.stream()
                .filter(a -> !abilityElements.containsKey(a))
                .collect(Collectors.toList());

        if (unloadedAbilities.isEmpty()) {
            val loadedAbilities = abilities.stream()
                    .map(abilityElements::get)
                    .collect(Collectors.toList());
            new BeeAbilityScreen(loadedAbilities, beeGlossaryScreen).open();
        } else {
            new AdvancedModTransfer()
                    .writeStringCollection(unloadedAbilities)
                    .send("bss:request_ability");
        }
    }

}
