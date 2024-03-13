package org.matswuuu.effect;

import org.matswuuu.user.User;

public interface EffectManager {
    void execute(User user, Effect effect);

    EffectContainer update(EffectContainer container, User user);

    void remove(EffectContainer container, User user);
}
