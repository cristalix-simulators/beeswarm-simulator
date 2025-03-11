package dev.matswuuu.beeswarm.mod.element.loading;

public interface LoadingElement<T> extends DynamicElement {

    void onLoad(T value);

}
