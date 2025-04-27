package dev.matswuuu.beeswarm.security;

public interface BeeProtected extends Protected {

    String BYPASS_PERMISSION = "beeswarm.admin.bee-protection.bypass";

    int getBeesRequired();

}
