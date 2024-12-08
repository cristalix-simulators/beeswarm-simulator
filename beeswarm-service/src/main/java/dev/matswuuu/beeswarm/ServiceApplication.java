package dev.matswuuu.beeswarm;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoReactiveAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(
        scanBasePackages = "dev.matswuuu",
        exclude = {
                MongoAutoConfiguration.class,
                MongoReactiveAutoConfiguration.class
        }
)
@ConfigurationPropertiesScan("dev.matswuuu")
public class ServiceApplication {

}
