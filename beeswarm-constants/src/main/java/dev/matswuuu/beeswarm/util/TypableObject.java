package dev.matswuuu.beeswarm.util;

public interface TypableObject {

    Class<?> getObjectClass(String objectType);

    String getObjectType(Class<?> objectClass);

    String getClassifier();

    default String getObjectType() {
        return getObjectType(getClass());
    }

}
