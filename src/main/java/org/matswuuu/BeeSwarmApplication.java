package org.matswuuu;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoReactiveAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication(
        scanBasePackages = { "org.matswuuu" },
        exclude = { MongoAutoConfiguration.class, MongoReactiveAutoConfiguration.class }
)
@ConfigurationPropertiesScan({"org.matswuuu"})
public class BeeSwarmApplication {
}
