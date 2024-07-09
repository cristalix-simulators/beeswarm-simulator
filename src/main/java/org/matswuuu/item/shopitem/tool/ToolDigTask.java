package org.matswuuu.item.shopitem.tool;

import dev.matswuuu.scheduler.Scheduler;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Scheduler
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ToolDigTask implements Runnable {

    ToolManager toolManager;
    Set<UUID> active;

    @Autowired
    public ToolDigTask(ToolManager toolManager) {
        this.toolManager = toolManager;
        this.active = toolManager.getActive();
    }

    @Override
    public void run() {
        for (var uuid : active) {
            toolManager.click(uuid);
            new AdvancedModTransfer().send("bss:mouse_click", Bukkit.getPlayer(uuid));
        }
    }

}
