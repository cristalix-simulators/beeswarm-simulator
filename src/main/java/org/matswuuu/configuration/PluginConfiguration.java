package org.matswuuu.configuration;

import org.matswuuu.BeeSwarmPlugin;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PluginConfiguration {

    @Bean
    public BeeSwarmPlugin plugin(ApplicationContext applicationContext) {
        return (BeeSwarmPlugin) applicationContext.getBean("springlifyPlugin");
    }

}
