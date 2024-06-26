package org.matswuuu;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoReactiveAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(
        scanBasePackages = { "org.matswuuu", "dev.matswuuu" },
        exclude = { MongoAutoConfiguration.class, MongoReactiveAutoConfiguration.class }
)
@ConfigurationPropertiesScan({ "org.matswuuu", "dev.matswuuu" })
public class BeeSwarmApplication {
}
