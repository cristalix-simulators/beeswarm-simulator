package org.matswuuu.structures;

import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.User;

public interface StructureExecutor<T extends Structure> extends InitializableManager {

    boolean execute(User user, T structure);

}
