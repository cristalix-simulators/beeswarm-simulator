package dev.matswuuu.beeswarm.mod.element;

import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.entity.PlayerModelPart;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.opengl.RenderHelper;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class PlayerRenderElement extends AbstractElement<PlayerRenderElement> {

    EntityPlayer entity;
    float scaleFactor = 128;

    public PlayerRenderElement() {
        entity = (EntityPlayer) Enginex.getClientApi().entityProvider()
                .newEntity(EntityProvider.PLAYER, Enginex.getWorld());
        val playerId = Enginex.getPlayer().getUniqueID();
        entity.setEntityId(RandomUtils.nextInt(0, Integer.MAX_VALUE));
        entity.setUniqueId(playerId);
        entity.setWearing(PlayerModelPart.CAPE);
        entity.setWearing(PlayerModelPart.HAT);
        entity.setWearing(PlayerModelPart.JACKET);
        entity.setWearing(PlayerModelPart.LEFT_PANTS_LEG);
        entity.setWearing(PlayerModelPart.LEFT_SLEEVE);
        entity.setWearing(PlayerModelPart.RIGHT_PANTS_LEG);
        entity.setWearing(PlayerModelPart.RIGHT_SLEEVE);

        registerEvents();
    }

    private void setItem(EntityPlayer player, EntityEquipmentSlot slot) {
        entity.setItemInSlot(slot, player.getItemStackFromSlot(slot));
    }

    private void registerEvents() {
        registerEvent(PreRenderEvent.class, event -> {
            val player = Enginex.getPlayer();
            setItem(player, EntityEquipmentSlot.HEAD);
            setItem(player, EntityEquipmentSlot.CHEST);
            setItem(player, EntityEquipmentSlot.LEGS);
            setItem(player, EntityEquipmentSlot.FEET);
            setItem(player, EntityEquipmentSlot.OFFHAND);
            setItem(player, EntityEquipmentSlot.MAINHAND);
        });
        registerEvent(PreTickEvent.class, event -> {
            val playerId = Enginex.getPlayer().getUniqueID();
            val playerInfo = Enginex.getClientConnection().getPlayerInfo(playerId);
            val profile = playerInfo.getGameProfile();
            entity.setGameProfile(profile);
        });
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        GlStateManager.pushMatrix();
        GlStateManager.enableDepth();
        GlStateManager.scale(-scaleFactor, scaleFactor, scaleFactor);
        GlStateManager.rotate(180, 0, 0, 1);
        GlStateManager.rotate(-30, 0, 1, 0);
        RenderHelper.enableStandardItemLighting();
        val entityRenderManager = Enginex.getMinecraft().getEntityRenderManager();
        entityRenderManager.setPlayerViewY(180);
        entityRenderManager.renderEntity(entity, 0, 0, 0, 0, 0, true);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableDepth();
        GlStateManager.popMatrix();
    }

    @Override
    public PlayerRenderElement setSize(V3 size) {
        super.setSize(size);
        setPos(pos.add(size.getX() / 2, size.getY(), size.getZ() / 2));
        return this;
    }

}