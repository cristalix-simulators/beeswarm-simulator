package dev.matswuuu.beeswarm.realm.payload;

import dev.matswuuu.beeswarm.data.realm.RealmData;
import gg.cristalix.particle.system.texture.ParticleTextures;
import lombok.Value;

import java.util.List;
import java.util.Map;

@Value
public class RealmSelectionMenuOpenPayload {

    List<RealmData> realms;

}
