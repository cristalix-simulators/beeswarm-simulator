package dev.matswuuu.beeswarm.annotation.security;

import dev.matswuuu.beeswarm.security.provider.ProtectionProvider;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Protecting {

    String message() default "";

}
