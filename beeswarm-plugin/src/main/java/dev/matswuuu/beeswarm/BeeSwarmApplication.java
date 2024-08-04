package dev.matswuuu.beeswarm;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;

@SpringBootApplication(
        scanBasePackages = "dev.matswuuu"
)
@ConfigurationPropertiesScan("dev.matswuuu")
@EnableReactiveMongoRepositories
public class BeeSwarmApplication {
}
