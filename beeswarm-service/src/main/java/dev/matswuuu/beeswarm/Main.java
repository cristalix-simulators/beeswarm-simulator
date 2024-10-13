package dev.matswuuu.beeswarm;

import dev.matswuuu.sprukkit.service.ServiceInitializer;

public class Main {

    public static void main(String[] args) {
        ServiceInitializer.initialize(Service.class, args);
    }

}
