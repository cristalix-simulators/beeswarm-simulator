package org.matswuuu.blender;

import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.val;
import org.checkerframework.checker.units.qual.C;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.ArrayList;

public class BlenderCraft extends BlenderBase {
    public BlenderCraft(ModTransfer data) {
        bgRectangle.clearChilds();

        craftItemImage.setTexture(
                ResourceLocation.of("minecraft", "mcpatcher/cit/" + data.readString() + ".png"));
        nameText.setValue(data.readString());

        val amount = data.readInt();
        val started = data.readLong();

        val amountText = (Text) new Text()
                .setScale(new V3(1.2, 1.2))
                .setPos(new V3(140, 30))
                .setOriginAndAlign(Relative.LEFT);

        val cancelButton = (Button) new Button("Отменить", ButtonColor.RED)
                .setOutline(0)
                .setScale(new V3(1.2, 1.2))
                .setSize(new V3(170, 40))
                .setPos(new V3(50, -40))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        cancelButton.onLeftClick(e -> {
            new ModTransfer().send("bss:blender_stop");
            close();
        });

        val speedButton = (Button) new Button("Ускорить за\n" + amount + " §rбилетов", ButtonColor.YELLOW)
                .setOutline(0)
                .setScale(new V3(1.2, 1.2))
                .setSize(new V3(170, 40))
                .setPos(new V3(-50, -40))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        if (data.readBoolean())
            speedButton.onLeftClick(e ->
                    new ModTransfer().send("bss:blender_speed"));
        else
            speedButton.onHover((e, b) -> {
                if (b) e.setColor(Palette.RED);
                else e.setColor(Palette.YELLOW);
            });

        val pickButton = (Button) new Button("Забрать предметы", ButtonColor.GREEN)
                .setOutline(0)
                .setScale(new V3(1.2, 1.2))
                .setSize(new V3(210, 40))
                .setPos(new V3(0, 90))
                .setOriginAndAlign(Relative.CENTER);
        pickButton.onLeftClick(e -> {
            new ModTransfer().send("bss:blender_end");
            close();
        });

        if (System.currentTimeMillis() - started < amount * 5 * 60 * 1_000L) bgRectangle.addChild(cancelButton, speedButton);
        else bgRectangle.addChild(pickButton);

        val progressBar = (ProgressBar) new ProgressBar()
                .setAutoTextOnTimer(true)
                .setColor(Palette.GREEN)
                .setSize(new V3(330, 50))
                .setPos(new V3(70, -30))
                .setOriginAndAlign(Relative.CENTER);
        progressBar.getBar().setColor(Palette.RED);
        progressBar.setTimer(started, started + amount * 5 * 60 *  1_000L);

        progressBar.onChangeProgress((bar, p) -> {
            val passed = System.currentTimeMillis() - started;
            val crafted = passed / 1_000 / 60 / 5;

            amountText.setValue(crafted + "/" + amount);

            if (p == 0) {
                bgRectangle.addChild(pickButton);
                bgRectangle.removeChild(cancelButton, speedButton);
                progressBar.setText("Готово!");
            }
        });

        bgRectangle.addChild(label, craftItemImage, nameText, closeButton, amountText, progressBar);
        addChild(bgRectangle);
        open();
    }
}
