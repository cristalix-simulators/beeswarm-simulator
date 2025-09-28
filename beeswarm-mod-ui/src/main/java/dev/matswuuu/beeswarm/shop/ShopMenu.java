package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.util.NumberFormatter;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.player.PlayerHead;
import gg.cristalix.enginex.element.screen.type.GuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.text.DecimalFormat;
import java.text.NumberFormat;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class ShopMenu<T extends AbstractElement<T>> extends GuiScreenResize<T> {

    Text playerHoneyText = NumberTextFormatter.newText();

    public ShopMenu(T rootElement) {
        super(rootElement);
        ImageUtil.setBackgroundImage(this, "shop-bg");
        setUseVanillaBackgroundFormat(false);
        setHasImageBackground(true);
        setOpenAnimation(true);
        setCloseAnimation(true);

        val playerId = Enginex.getPlayer().getUniqueID();
        val playerInfo = Enginex.getClientConnection().getPlayerInfo(playerId);

        val playerNameText = new Text(playerInfo.getDisplayName().getFormattedText());
        val layout = new VerticalLayout()
                .setSpacing(8)
                .setPos(new V3(-8, 0))
                .setOrigin(Relative.RIGHT)
                .setAlign(Relative.LEFT)
                .addChild(playerNameText, playerHoneyText);
        val playerHead = new PlayerHead(playerInfo.getGameProfile())
                .setSize(new V3(38, 38))
                .setPos(new V3(-14, 14))
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .addChild(layout);
        updateResize(playerHead, false);
        addChild(playerHead);
    }

    public void updateHoney(double playerHoney) {
        playerHoneyText.setValue(String.format("num(%s) \uE32B",  playerHoney));
    }

}
