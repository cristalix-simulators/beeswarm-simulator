package org.matswuuu.commands;

import lombok.val;
import me.func.mod.reactive.ReactiveButton;
import me.func.mod.ui.menu.selection.Selection;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Cmd;
import org.matswuuu.structures.Worlds;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

@Cmd(name = "locs")
public class Locs implements CommandExecutor {
    public boolean onCommand(CommandSender cs, Command command, String alias, String[] args) {
        val player = (Player) cs;
        List<ReactiveButton> buttons = new LinkedList<>();
        for (val w : Worlds.values()) buttons.add(createButton(w));

        val menu = new Selection(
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
              //  .title(w.getName())
                .description("")
                .hover("Телепортироваться");
               // .onClick((p, index, button) -> w.spawn(p));
    }
}
