package org.matswuuu.structure.blender;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.structure.blender.screen.BlenderCraftScreen;
import org.matswuuu.structure.blender.screen.BlenderStartScreen;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BlenderManager implements InitializableManager {

    Map<String, BlenderItem> items = new HashMap<>();

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:open_blender", this::open);
        AdvancedModTransfer.registerChannel("bss:load_blender", this::load);
        AdvancedModTransfer.registerChannel("bss:update_blender", this::update);
        AdvancedModTransfer.registerChannel("bss:open_active_blender", this::openActive);
    }

    private void open(AdvancedModTransfer data) {
        Utils.openWaitingScreen();

        new AdvancedModTransfer().send(items.isEmpty() ? "bss:request_blender" : "bss:urequest_blender");
    }

    private void load(AdvancedModTransfer data) {
        while (data.isReadable()) {
            val name = data.readString();
            val localizedName = data.readString();
            val description = data.readString();
            val cost = data.readMap(String.class, int.class);

            items.put(name, new BlenderItem(name, localizedName, description, cost));
        }

        new AdvancedModTransfer().send("bss:urequest_blender");
    }

    private void update(AdvancedModTransfer data) {
        while (data.isReadable()) {
            val name = data.readString();
            val total = data.readInt();

            items.get(name).setMax(total);
        }

        val itemList = new ArrayList<>(items.values());
        new BlenderStartScreen(itemList).open();
    }

    private void openActive(AdvancedModTransfer data) {
        val item = items.get(data.readString());
        val completed = data.readInt();
        val total = data.readInt();
        val started = data.readLong();

        new BlenderCraftScreen(item, completed, total, started).open();
    }

}
