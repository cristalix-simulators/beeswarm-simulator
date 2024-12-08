package dev.matswuuu.beeswarm.queue;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration;
import org.springframework.boot.autoconfigure.gson.GsonAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(
        scanBasePackages = "dev.matswuuu",
        exclude = {
                MongoAutoConfiguration.class,
                MongoDataAutoConfiguration.class,
        }
)
@ConfigurationPropertiesScan("dev.matswuuu")
@EnableScheduling
public class BeeSwarmQueueApplication {

}
