package dev.matswuuu.beeswarm.mod.element.loading;

public interface LoadingElement<T> {

    String getUniqueId();

    void onLoad(T value);

}
