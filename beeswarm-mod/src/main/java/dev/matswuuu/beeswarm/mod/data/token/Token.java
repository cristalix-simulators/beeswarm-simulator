package dev.matswuuu.beeswarm.mod.data.token;

import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import dev.xdark.clientapi.entity.EntityPlayer;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.model.WorldBedrockModel;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.math.V3;

import java.util.Collection;
import java.util.HashSet;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class Token extends WorldBedrockModel {

    private static final String PATH = "bedrock/token/%s.zip";
    private static final String SETTINGS_KEY = "enable-token-collect-animation";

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
        WorldContext.remove(this);
    }

    public void onCollect(EntityPlayer player) {
        val animate = BeanInjector.getInstance().get(SettingsService.class).getBoolean(SETTINGS_KEY);
        if (animate) {
            setAnimation("collect");
            Animation.play(this, "collect", 1.5, (e, progress) -> {})
                    .onComplete(e -> remove());
        } else {
            remove();
        }
    }

}
