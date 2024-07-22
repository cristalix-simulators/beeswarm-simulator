package dev.matswuuu.beeswarm;

import dev.matswuuu.sprukkit.bootstarter.SprukkitApplication;
import dev.matswuuu.sprukkit.bootstarter.plugin.AbstractSpringPlugin;

@SprukkitApplication(springApplicationClass = BeeSwarmApplication.class)
public class BeeSwarmPlugin extends AbstractSpringPlugin {

    public static final String CONFIG_PATH = "beeswarm/";
    public static final String STORAGE_PATH = "https://storage.c7x.dev/matswuuu/beeswarm/textures/";

}