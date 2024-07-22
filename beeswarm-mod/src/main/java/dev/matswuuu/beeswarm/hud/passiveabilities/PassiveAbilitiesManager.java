package dev.matswuuu.beeswarm.hud.passiveabilities;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PassiveAbilitiesManager implements InitializableManager {

    @Getter
    Map<String, PassiveAbilityContainer> abilities = new HashMap<>();
    PassiveAbilitiesHud hud = new PassiveAbilitiesHud(this);

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:add_passive", this::add);
        AdvancedModTransfer.registerChannel("bss:remove_passive", this::remove);
    }

    private void add(AdvancedModTransfer data) {
        val name = data.readString();
        val localizedName = data.readString();
        val description = data.readStringCollection(new ArrayList<>());
        val texture = data.readItem();

        val container = hud.add(name, localizedName, description, texture);
        abilities.put(name, container);

        hud.update();
    }

    private void remove(AdvancedModTransfer data) {
        val name = data.readString();
        remove(name);
    }

    public void remove(String name) {
        val container = abilities.remove(name);
        hud.remove(container);
    }
    
}
