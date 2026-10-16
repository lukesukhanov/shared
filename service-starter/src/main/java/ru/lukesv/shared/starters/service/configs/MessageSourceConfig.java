package ru.lukesv.shared.starters.service.configs;

import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.util.Locale;

/**
 * Конфигурация провайдера сообщений.
 */
@Configuration(proxyBeanMethods = false)
@AutoConfigureBefore(WebMvcAutoConfiguration.class)
class MessageSourceConfig {

    /**
     * Провайдер сообщений.
     *
     * @return Провайдер сообщений.
     */
    @Bean
    MessageSource messageSource() {

        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        messageSource.setBasenames("shared_messages/messages", "messages/messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setDefaultLocale(Locale.forLanguageTag("ru"));
        messageSource.setUseCodeAsDefaultMessage(true);

        return messageSource;
    }
}
