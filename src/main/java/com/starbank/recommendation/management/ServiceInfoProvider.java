
package com.starbank.recommendation.management;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.info.BuildProperties;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Берёт имя и версию сервиса из build-info, который генерирует
 * spring-boot-maven-plugin при сборке (ArtifactId и version из pom.xml).
 * <p>
 * Если build-info нет (например, при запуске из IDE без полной сборки),
 * значения читаются из pom.properties внутри jar.
 */
@Component
public class ServiceInfoProvider {

    private static final String UNKNOWN = "unknown";

    private final BuildProperties buildProperties;
    private final String fallbackName;
    private final String fallbackVersion;

    /**
     * Создаёт поставщика метаданных.
     *
     * @param buildProperties Свойства сборки, если доступны
     * @param fallbackName Имя по умолчанию
     * @param fallbackVersion Версия по умолчанию
     */
    public ServiceInfoProvider(ObjectProvider<BuildProperties> buildProperties,
                               @Value("${spring.application.name:recommendation-service}") String fallbackName,
                               @Value("${info.app.version:unknown}") String fallbackVersion) {
        this.buildProperties = buildProperties.getIfAvailable();
        this.fallbackName = fallbackName;
        this.fallbackVersion = fallbackVersion;
    }

    /**
     * Возвращает метаданные сервиса из build-info или pom.properties.
     *
     * @return Имя и версия сервиса
     */
    public ServiceInfo getServiceInfo() {
        if (buildProperties != null) {
            return new ServiceInfo(buildProperties.getArtifact(), buildProperties.getVersion());
        }
        return readFromPomProperties();
    }

    private ServiceInfo readFromPomProperties() {
        ClassPathResource resource =
                new ClassPathResource("META-INF/maven/com.starbank/recommendation-service/pom.properties");
        if (!resource.exists()) {
            return new ServiceInfo(fallbackName, fallbackVersion);
        }
        Properties properties = new Properties();
        try (InputStream inputStream = resource.getInputStream()) {
            properties.load(inputStream);
        } catch (IOException e) {
            return new ServiceInfo(fallbackName, fallbackVersion);
        }
        String name = properties.getProperty("artifactId", fallbackName);
        String version = properties.getProperty("version", fallbackVersion);
        return new ServiceInfo(valueOrDefault(name), valueOrDefault(version));
    }

    private String valueOrDefault(String value) {
        return value == null || value.isBlank() ? UNKNOWN : value;
    }
}
