package dev.matswuuu.beeswarm.realm.payload;

import dev.matswuuu.beeswarm.data.realm.RealmData;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

import java.util.List;
import java.util.Map;

@JsonPayload
@Value
public class RealmSelectionMenuOpenPayload {

    List<RealmData> realms;

}
