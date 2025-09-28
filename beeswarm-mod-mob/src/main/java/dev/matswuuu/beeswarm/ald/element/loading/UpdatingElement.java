package dev.matswuuu.beeswarm.ald.element.loading;

public interface UpdatingElement<T> extends DynamicElement {

    void onUpdate(T value);

}
