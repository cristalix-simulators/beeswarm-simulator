package org.matswuuu.effect;

import org.matswuuu.user.User;

public interface EffectManager {

    void execute(User user, Effect effect);

    EffectContainer update(User user, EffectContainer container);

    void remove(User user, EffectContainer container);

}
