package dev.matswuuu.beeswarm.mod.element.loading;

public interface UpdatingElement<T> extends DynamicElement {

    void onUpdate(T value);

}
