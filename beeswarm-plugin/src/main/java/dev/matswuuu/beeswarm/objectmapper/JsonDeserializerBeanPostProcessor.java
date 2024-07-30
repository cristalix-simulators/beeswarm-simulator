package dev.matswuuu.beeswarm.objectmapper;

import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.module.SimpleModule;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.ResolvableType;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = {@Lazy, @Autowired})
public class JsonDeserializerBeanPostProcessor implements BeanPostProcessor {

    SimpleModule module = new SimpleModule();
    ObjectMapper objectMapper;

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Nullable
    @Override
    public Object postProcessAfterInitialization(@NotNull Object bean,
                                                 @NotNull String beanName) throws BeansException {
        if (bean instanceof JsonDeserializer deserializer) {
            var type = ResolvableType.forInstance(deserializer).getGeneric(0).toClass();
            module.addDeserializer(type, deserializer);
            objectMapper.registerModule(module);
        }

        return bean;
    }

}
