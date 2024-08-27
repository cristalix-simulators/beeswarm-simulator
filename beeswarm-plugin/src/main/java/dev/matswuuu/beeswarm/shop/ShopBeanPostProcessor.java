package dev.matswuuu.beeswarm.shop;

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

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = {@Autowired, @Lazy})
public class ShopBeanPostProcessor implements BeanPostProcessor {

    Map<String, AbstractShop> shops;

    @SuppressWarnings({"rawtypes", "unchecked"})
    public Object postProcessAfterInitialization(@NotNull Object bean,
                                                 @NotNull String beanName) throws BeansException {
        if (!(bean instanceof ShopManager shopManager)) return bean;

        var shopClass = ResolvableType.forInstance(shopManager)
                .as(ShopManager.class)
                .getGeneric(0)
                .toClass();

        for (var shop : shops.values())
            if (shop.getClass().equals(shopClass)) shopManager.setupShop(shop);

        return bean;
    }

}
