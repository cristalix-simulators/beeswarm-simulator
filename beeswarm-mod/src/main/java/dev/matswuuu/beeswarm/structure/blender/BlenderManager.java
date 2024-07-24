package dev.matswuuu.beeswarm.structure.blender;

import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BlenderManager implements Manager {
//
//    Map<String, BlenderItem> items = new HashMap<>();
//
//    @Override
//    public void initialize() {
//        AdvancedModTransfer.registerChannel("bss:open_blender", this::open);
//        AdvancedModTransfer.registerChannel("bss:load_blender", this::load);
//        AdvancedModTransfer.registerChannel("bss:update_blender", this::update);
//        AdvancedModTransfer.registerChannel("bss:open_active_blender", this::openActive);
//    }
//
//    private void open(AdvancedModTransfer data) {
//        new AdvancedModTransfer().send(items.isEmpty() ? "bss:request_blender" : "bss:urequest_blender");
//    }
//
//    private void load(AdvancedModTransfer data) {
//        while (data.isReadable()) {
//            val name = data.readString();
//            val localizedName = data.readString();
//            val description = data.readString();
//            val cost = data.readMap(String.class, int.class);
//
//            items.put(name, new BlenderItem(name, localizedName, description, cost));
//        }
//
//        new AdvancedModTransfer().send("bss:urequest_blender");
//    }
//
//    private void update(AdvancedModTransfer data) {
//        while (data.isReadable()) {
//            val name = data.readString();
//            val total = data.readInt();
//
//            items.get(name).setMax(total);
//        }
//
//        val itemList = new ArrayList<>(items.values());
//        new BlenderStartScreen(itemList).open();
//    }
//
//    private void openActive(AdvancedModTransfer data) {
//        val item = items.get(data.readString());
//        val timeCompleted = data.readLong();
//        val total = data.readInt();
//
//        new BlenderCraftScreen(item, timeCompleted, total).open();
//    }

}
