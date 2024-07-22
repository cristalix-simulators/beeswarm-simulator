package dev.matswuuu.beeswarm.structures;

import dev.matswuuu.beeswarm.user.data.User;

public interface StructureExecutor<T extends Structure> {

    boolean execute(User user, T structure);

    Class<T> getStructureClass();

}
