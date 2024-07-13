package org.matswuuu.item.shopitem.tool;

import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.matswuuu.field.FieldService;
import org.matswuuu.user.*;
import org.matswuuu.user.data.Equipment;
import org.matswuuu.user.data.Stats;
import org.matswuuu.user.data.User;
import org.matswuuu.user.mongo.UserDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ToolManager implements MessageListener {

    UserDataService userDataService;
    UserService userService;
    FieldService fieldService;
    CooldownService cooldownService;

    private void dig(User user) {
        var tool = (Tool) user.getEquipment().get(Equipment.TOOL);
        var pollen = tool.getPollen();
        var patches = tool.getPatches();
        var color = tool.getColor();

        var blocks = tool.getPattern().getBlocks(patches, user.getPlayer());
        for (var l : blocks) {
            var fb = fieldService.getFlowerBlock(l.getBlock());
            if ((fb == null) || (fb.getBlock().getType() != Material.RED_ROSE)) continue;

            var multiplier = color == fb.getColor() ? 2 : 1;

            fb.decrease();
            userService.collectPollen(user, fb, multiplier * pollen *
                    user.getStats().get(Stats.TOOL_POLLEN));
        }
    }

    @MessageHandler(channel = "bss:click")
    public void click(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player.getUniqueId());

        var actionId = "dig";
        if (!cooldownService.isOnCooldown(user, actionId)) {
            dig(user);

            var tool = (Tool) user.getEquipment().get(Equipment.TOOL);
            var cooldown = tool.getCooldown();
            cooldownService.cooldown(user, actionId, TimeUnit.MILLISECONDS, cooldown, false);
        }
    }

}

