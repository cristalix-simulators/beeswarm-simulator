package dev.matswuuu.beeswarm;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.gson.GsonAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import ru.cristalix.core.GlobalSerializers;

@SpringBootApplication(scanBasePackages = "dev.matswuuu")
@ConfigurationPropertiesScan("dev.matswuuu")
@EnableReactiveMongoRepositories
@EnableAsync
@EnableScheduling
public class BeeSwarmApplication {

}
