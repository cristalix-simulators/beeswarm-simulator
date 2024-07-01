package org.matswuuu;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoReactiveAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication(
        scanBasePackages = { "org.matswuuu", "dev.matswuuu" }
)
@ConfigurationPropertiesScan({ "org.matswuuu", "dev.matswuuu" })
public class BeeSwarmApplication {
}
