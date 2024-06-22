package org.matswuuu;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoReactiveAutoConfiguration;

@SpringBootApplication(
        scanBasePackages = { "org.matswuuu" },
        exclude = { MongoAutoConfiguration.class, MongoReactiveAutoConfiguration.class }
)
public class BeeSwarmApplication {
}
