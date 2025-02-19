package dev.matswuuu.beeswarm.mod.element.loading;

public interface UpdatingElement<T> extends LoadingElement<T> {

    void onUpdate(T value);

}
