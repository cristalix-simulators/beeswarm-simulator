package org.matswuuu;

import lombok.Getter;
import lombok.val;
import me.func.mod.reactive.ReactiveButton;
import me.func.mod.ui.menu.selection.Selection;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.matswuuu.item.shopItem.ShopItem;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.Worlds;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.npc.INpcModule;
import ru.cristalix.wada.module.npc.Npc;
import ru.cristalix.wada.util.ModTransfer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

@Getter
public enum Shop {
    NOOB_SHOP("Начальный магазин", Worlds.START, -7.5, 101.0, -1.5),

    SPRINKLER_SHOP("Магазин распылителей", Worlds.GATE_15, -8.5, 101.0, -1.5)
    ;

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
                (p) -> open(p, 0)
        );
    }

    public void open(Player player, int index) {
        User user = User.getUser(player);
        ShopItem item = items.get(index);

        player.teleport(item.getLocation());

        String buttonName = user.getItems().containsKey(item) ? "Экипироовать" : "Купить";
        ModTransfer data = new ModTransfer()
                .writeString(name())
                .writeString(buttonName)
                .writeInt(index)
                .writeString(item.getName())
                .writeString(item.getDescription())
                .writeString(Utils.format(item.getPrice()));

        StringBuilder stats = new StringBuilder();
        for (Map.Entry<Stats, Double> entry : item.getStats().entrySet()) {
            stats
                .append("§7")
                .append(entry.getKey().getName())
                .append(" §c")
                .append(entry.getValue() * 100)
                .append("%\n");
        }
        data.writeString(stats.toString());

        item.getCost().forEach((k, v) -> {
            data.writeString(((Enum<?>) k).name());
            data.writeInt(v);
        });

        data.send("beeswarm:shop_open", player);
    }

    public void scroll(Player player, ModTransfer data) {
        int index = data.readInt();

        int size = items.size();
        if (index == size) open(player, 0);
        else if (index < 0) open(player, size - 1);
        else open(player, index);
    }

    public void buy(Player player, ModTransfer data) {
        User user = User.getUser(player);
        int index = data.readInt();

        items.get(index).buy(user);
    }
}
