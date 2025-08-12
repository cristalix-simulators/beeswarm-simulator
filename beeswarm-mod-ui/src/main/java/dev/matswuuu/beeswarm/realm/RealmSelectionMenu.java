package dev.matswuuu.beeswarm.realm;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.realm.RealmData;
import dev.matswuuu.beeswarm.data.realm.RealmType;
import dev.matswuuu.beeswarm.util.CommandUtils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.xdark.clientapi.block.Blocks;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import gg.cristalix.i18n.I18n;
import lombok.val;

import java.util.List;

public class RealmSelectionMenu extends GuiScreenResize<CarvedRectangle> {

    public RealmSelectionMenu(List<RealmData> realms) {
        super(new CarvedRectangle());

        val titleText = new Text(I18N.BEESWARM_REALM_SELECTION_MENU_TITLE)
                .setPos(new V3(0, -14))
                .setOrigin(Relative.BOTTOM_LEFT)
                .setAlign(Relative.TOP_LEFT);

        val columns = 5;
        val rows = 4;
        val scroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(columns * 48 + 10 * (columns - 1), rows * 48 + 10 * (rows - 1)))
                .setPos(new V3(14, 14));
        scroll.getLayout()
                .setSpacing(10)
                .setColumns(columns)
                .setRows(rows);
        scroll.getHandle()
                .setColor(Palette.GREY_62);
        scroll.getBar()
                .setColor(Palette.GREY_DARK_62);

        for (val realmData : realms) {
            val element = getRealmElement(realmData);
            scroll.addChild(element);
        }

        setOpenAnimation(true);
        setCloseAnimation(true);
        getRootElement()
                .setColor(Palette.GRAY_DARK_62)
                .setSize(scroll.getSize().add(new V3(28 + 14, 28)))
                .addChild(titleText, scroll);
    }

    private Button getRealmElement(RealmData realmData) {
        val type = realmData.getType();
        val item = ItemStack.of(Item.of(159), 1, type == RealmType.PUBLIC ? 5 : 1); // 5 - lime, 1 - orange
        val cornerColor = type == RealmType.PUBLIC ? Palette.GREEN_LIGHT : Palette.ORANGE_LIGHT;
        val itemRender = new ItemRender(item)
                .setSize(new V3(32, 32))
                .setOriginAndAlign(Relative.CENTER);

        val tooltip = TooltipData.builder()
                .cornerColor(cornerColor)
                .title(realmData.getReadableName())
                .linesArray(
                        I18n.of(I18N.BEESWARM_REALM_SELECTION_MENU_PLAYERS, realmData.getPlayers(), realmData.getMaxPlayers())
                )
                .build();
        val button = new Button()
                .setButtonColor(ButtonColor.GRAY_62)
                .setSize(new V3(48, 48))
                .addChild(itemRender)
                .setTooltip(tooltip);
        button.registerEvent(ButtonLeftActionEvent.class, event -> {
            CommandUtils.sendCommand("realm-go", realmData.getId());
            close();
        });

        return button;
    }

}
