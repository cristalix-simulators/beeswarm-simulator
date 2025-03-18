package dev.matswuuu.beeswarm.security;

import dev.matswuuu.beeswarm.user.data.User;

public interface BeeProtected extends Protected {

    String BYPASS_PERMISSION = "beeswarm.admin.bee-protection.bypass";

    int getBeesRequired();

}
