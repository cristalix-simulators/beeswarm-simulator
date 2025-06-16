package dev.matswuuu.beeswarm.token;

import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.settings.SettingsServiceImpl;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import dev.xdark.clientapi.entity.EntityPlayer;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.element.model.type.WorldBedrockModel;
import gg.cristalix.enginex.render.context.type.WorldContext;
import gg.cristalix.enginex.math.V3;

import java.util.Collection;
import java.util.HashSet;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class Token extends WorldBedrockModel {

    private static final String PATH = "bedrock/token/%s.zip";

    Collection<UUID> availablePlayers = new HashSet<>();
    UUID uuid;
    double lifetime;

    @NonFinal
    long spawnTime = -1;

    public Token(String name, UUID uuid, double lifetime) {
        super(String.format(PATH, name));
        this.uuid = uuid;
        this.lifetime = lifetime;
        setScale(0.5);
        setOrigin(new V3(0.5, 0, 0.5));
        setRenderSize(new V3(32, 32, 32));
        setWorldRenderDistance(-1);
        setEnableFrustumCulling(false);
    }

    public void setAvailablePlayers(Collection<UUID> players) {
        availablePlayers.clear();
        availablePlayers.addAll(players);
    }

    public boolean isExpired() {
        return spawnTime != -1 && System.currentTimeMillis() - spawnTime > lifetime;
    }

    public boolean intersects(EntityPlayer player) {
        var playerId = player.getUniqueID();
        if (!availablePlayers.isEmpty() && !availablePlayers.contains(playerId)) return false;

        val playerBB = player.getEntityBoundingBox();
        val tokenBB = updateAndGetBoundingBox();
        return playerBB.intersects(tokenBB);
    }

    public void remove() {
        setEnabled(false);
        WorldContext.remove(this);
    }

    public void onCollect(EntityPlayer player) {
        val animate = BeanInjector.getInstance().get(SettingsServiceImpl.class).getBoolean(Settings.ENABLE_TOKEN_COLLECT_ANIMATION);
        if (animate) {
            setAnimation("collect");
            Animation.play(this, "collect", 1.5, (e, progress) -> {})
                    .onComplete(e -> remove());
        } else {
            remove();
        }
    }

}
