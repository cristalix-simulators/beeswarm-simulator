package dev.matswuuu.beeswarm.queue.data;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ServerData {

    String realmName;
    String location;
    String autoClick;

}