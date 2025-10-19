package dev.matswuuu.beeswarm.realm.payload;

import dev.matswuuu.beeswarm.data.realm.RealmData;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

import java.util.List;

@JsonPayload
@Value
public class RealmSelectionMenuOpenPayload {

    List<RealmData> realms;

}
