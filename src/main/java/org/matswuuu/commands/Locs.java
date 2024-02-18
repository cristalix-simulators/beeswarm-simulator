package org.matswuuu.commands;

import lombok.val;
import me.func.mod.reactive.ReactiveButton;
import me.func.mod.ui.menu.selection.Selection;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Cmd;
import org.matswuuu.utils.Worlds;

import java.util.ArrayList;
import java.util.UUID;

@Cmd(name = "locs")
public class Locs implements CommandExecutor {
    public boolean onCommand(CommandSender cs, Command command, String alias, String[] args) {
        val player = (Player) cs;
        val buttons = new ArrayList<ReactiveButton>();
        for (val w : Worlds.values()) buttons.add(createButton(w));

        Selection menu = new Selection(
                UUID.randomUUID(),
                "Выбор локации",
                "",
                "",
                "",
                3,
                3,
                buttons,
                null
        );

        menu.open(player);

        return true;
    }

    private ReactiveButton createButton(Worlds w) {
        return new ReactiveButton()
                .texture("minecraft:textures/items/apple.png")
                .title(w.getName())
                .description("")
                .hover("Телепортироваться")
                .onClick((p, index, button) -> w.spawn(p));
    }
}
