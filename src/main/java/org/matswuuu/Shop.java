package org.matswuuu;

import lombok.Getter;
import me.func.mod.reactive.ReactiveButton;
import me.func.mod.ui.menu.selection.Selection;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.matswuuu.item.shopItem.ShopItem;
import org.matswuuu.user.User;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.Worlds;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.npc.INpcModule;
import ru.cristalix.wada.module.npc.Npc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.UUID;

@Getter
public enum Shop {
    NOOB_SHOP("Начальный магазин", Worlds.START, -7.5, 101.0, -1.5),
    ;
    //SPRINKLER_SHOP("Магазин распылителей", LocationWorld.BEE_GATE_15, -8.5, 101.0, -1.5);

    private final String name;
    private final Worlds worlds;
    private final ArrayList<ShopItem> items = new ArrayList<>();

    Shop(String name, Worlds worlds, double x, double y, double z) {
        this.name = name;
        this.worlds = worlds;

        INpcModule npcModule = Wada.get().getNpcModule();
        npcModule.createGlobalNpc(
                new Location(worlds.getWorld(), x, y, z),
                "Продавец",
                "https://pw.cristalix.gg/data/technical/kostyl_get_skin?uuid=b05e4b16-2b9c-11ee-8a22-a620890c036c",
                Npc.SkinType.DEFAULT,
                true,
                this::open
        );
    }

    public void open(Player player) {
        User user = User.getUser(player);
        ArrayList<ReactiveButton> buttons = new ArrayList<>();

        for (ShopItem item : items) {
            System.out.println(item.getPrice());
            buttons.add(createButton(item));
        }

        Selection menu = new Selection(
                UUID.randomUUID(),
                name,
                "Мёд " + Utils.toBeautiful(user.getHoney()),
                "\uE03C",
                "",
                3,
                3,
                buttons,
                null
        );

        menu.open(player);
    }

    private ReactiveButton createButton(ShopItem item) {
        return new ReactiveButton()
                .texture("minecraft:textures/items/apple.png")
                .price(item.getPrice())
                .title(item.getName())
                .hover("Купить")
                .onClick((p, index, button) -> item.buy(User.getUser(p)));
    }
}
