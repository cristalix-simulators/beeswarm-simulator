package org.matswuuu;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PluginConfiguration {

    @Value("${token}")
    String token;

    @Bean
    public String token() {
        return token;
    }

}
