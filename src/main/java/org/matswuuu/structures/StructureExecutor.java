package org.matswuuu.structures;

import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.data.User;

public interface StructureExecutor<T extends Structure> {

    boolean execute(User user, T structure);

    Class<T> getStructureClass();

}
