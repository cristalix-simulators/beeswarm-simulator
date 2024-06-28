package org.matswuuu;


import dev.matswuuu.sprukkit.SprukkitApplication;
import dev.matswuuu.sprukkit.plugin.AbstractSpringPlugin;
import org.bukkit.Bukkit;

import java.util.logging.Level;

@SprukkitApplication(springApplicationClass = BeeSwarmApplication.class)
public class BeeSwarmPlugin extends AbstractSpringPlugin {

    public static final String CONFIG_PATH = "beeswarm/";
    public static final String STORAGE_PATH = "https://storage.c7x.dev/matswuuu/beeswarm/textures/";

}