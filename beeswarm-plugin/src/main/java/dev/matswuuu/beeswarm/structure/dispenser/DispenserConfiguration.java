package dev.matswuuu.beeswarm.structure.dispenser;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DispenserConfiguration {

    List<Dispenser> dispensers;

    @Bean
    public List<Dispenser> dispensers() {
        return dispensers;
    }

}
