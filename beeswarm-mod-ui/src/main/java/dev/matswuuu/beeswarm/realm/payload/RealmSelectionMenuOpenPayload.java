package dev.matswuuu.beeswarm.realm.payload;

import dev.matswuuu.beeswarm.data.realm.RealmData;
import lombok.Value;

import java.util.List;

@Value
public class RealmSelectionMenuOpenPayload {

    List<RealmData> realms;

}
