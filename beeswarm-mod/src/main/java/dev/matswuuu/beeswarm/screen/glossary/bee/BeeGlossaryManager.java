package dev.matswuuu.beeswarm.screen.glossary.bee;

import dev.matswuuu.beeswarm.hud.bind.overlay.OverlayBindElement;
import dev.matswuuu.beeswarm.hud.bind.overlay.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.hud.bind.overlay.bottomright.BottomRightBindElement;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.lwjgl.input.Keyboard;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeGlossaryManager implements Manager, BottomRightBind {

    @Getter
    OverlayBindElement element =
            new BottomRightBindElement(1, Keyboard.KEY_U, "beeswarm.hud.beeglossary");

//    List<BeeElement> beeElements = new ArrayList<>();
//    Map<String, BeeAbilityElement> abilityElements = new HashMap<>();
//
//    @NonFinal
//    BeeGlossaryScreen beeGlossaryScreen;
//
//    @Override
//    public void initialize() {
//        AdvancedModTransfer.registerChannel("bss:load_bee_glossary", this::loadGlossary);
//        AdvancedModTransfer.registerChannel("bss:load_bee_ability", this::loadAbility);
//    }
//
//    private void loadGlossary(AdvancedModTransfer data) {
//        while (data.isReadable()) {
//            val name = data.readString();
//            val localizedName = data.readString();
//            val color = data.readString();
//            val rarity = data.readString();
//            val gatherAmount = data.readInt();
//            val productionAmount = data.readInt();
//            val damage = data.readInt();
//            val giftedBonus = data.readMap(String.class, double.class);
//            val abilities = data.readStringCollection(new ArrayList<>());
//
//            beeElements.add(new BeeElement(name, localizedName, color, rarity, gatherAmount, productionAmount,
//                    damage, giftedBonus, abilities));
//        }
//
//        beeGlossaryScreen = new BeeGlossaryScreen(this, beeElements);
//        openGlossary();
//    }
//
//    private void loadAbility(AdvancedModTransfer data) {
//        val abilities = new ArrayList<String>();
//
//        while (data.isReadable()) {
//            val name = data.readString();
//            val localizedName = data.readString();
//            val description = data.readString();
//
//            abilities.add(name);
//            abilityElements.put(name, new BeeAbilityElement(name, localizedName, description));
//        }
//
//        openAbilities(abilities);
//    }
//
//    public void openGlossary() {
//        if (beeElements.isEmpty()) Utils.sendCommand("beeglossary");
//        else beeGlossaryScreen.open();
//    }
//
//    public void openAbilities(List<String> abilities) {
//        val unloadedAbilities = abilities.stream()
//                .filter(a -> !abilityElements.containsKey(a))
//                .collect(Collectors.toList());
//
//        if (unloadedAbilities.isEmpty()) {
//            val loadedAbilities = abilities.stream()
//                    .map(abilityElements::get)
//                    .collect(Collectors.toList());
//            new BeeAbilityScreen(loadedAbilities, beeGlossaryScreen).open();
//        } else {
//            new AdvancedModTransfer()
//                    .writeStringCollection(abilities)
//                    .send("bss:request_ability");
//        }
//    }


    @Override
    public void onPress() {
    }

//    @Override
//    public void onKeyBindingChange(int newKey) {
//        worldScreen.setKey(newKey);
//    }

}
