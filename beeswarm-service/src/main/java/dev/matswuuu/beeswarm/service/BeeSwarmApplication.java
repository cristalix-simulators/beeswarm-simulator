package dev.matswuuu.beeswarm.service;

import dev.matswuuu.sprukkit.ServiceInitializer;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoReactiveAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication(
        scanBasePackages = "dev.matswuuu",
        exclude = {
                MongoAutoConfiguration.class,
                MongoReactiveAutoConfiguration.class
        }
)
@ConfigurationPropertiesScan("dev.matswuuu")
public class BeeSwarmApplication {

    public static void main(String[] args) {
        ServiceInitializer.initialize(BeeSwarmApplication.class, args);
//        CacheBuilder
    }

}
