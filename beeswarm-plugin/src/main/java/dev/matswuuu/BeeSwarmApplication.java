package dev.matswuuu;

import com.mongodb.reactivestreams.client.MongoClient;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoReactiveAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(
        scanBasePackages = "dev.matswuuu",
        exclude = MongoAutoConfiguration.class
)
@ConfigurationPropertiesScan("dev.matswuuu")
@EnableReactiveMongoRepositories(basePackages = "dev.matswuuu")
@EnableAsync(proxyTargetClass = true)
@EnableScheduling
public class BeeSwarmApplication {

}
