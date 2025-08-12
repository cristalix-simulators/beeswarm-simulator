package dev.matswuuu.beeswarm.data.realm;

import lombok.Builder;
import lombok.Value;

@Builder
@Value
public class RealmData {

    int id;
    RealmType type;
    String readableName;
    int players;
    int maxPlayers;
//        double averageBeeLevel;
//        String maxLocation;
//        Map<String, String> sprouts;

}