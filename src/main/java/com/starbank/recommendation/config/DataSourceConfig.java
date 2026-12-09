
package com.starbank.recommendation.config;

import jakarta.persistence.EntityManagerFactory;
import liquibase.integration.spring.SpringLiquibase;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.autoconfigure.orm.jpa.JpaProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * Подключение двух баз данных.
 * <p>
 * Основная база банка только читается через JdbcTemplate, вторая база хранит
 * динамические правила и работает через JPA.
 */
@Configuration
@EnableJpaRepositories(
        basePackages = "com.starbank.recommendation.dynamic.repository",
        entityManagerFactoryRef = "entityManagerFactory",
        transactionManagerRef = "transactionManager")
public class DataSourceConfig {

    /** Настройки основной базы: url, драйвер, логин и пароль из spring.datasource.*. */
    @Primary
    @Bean(name = "defaultDataSourceProperties")
    @ConfigurationProperties("spring.datasource")
    public DataSourceProperties defaultDataSourceProperties() {
        return new DataSourceProperties();
    }

    /**
     * База знаний банка. Аннотация @Primary нужна, чтобы JdbcTemplate и остальная
     * авто-конфигурация по умолчанию брали именно её.
     */
    @Primary
    @Bean(name = "defaultDataSource")
    @ConfigurationProperties("spring.datasource.hikari")
    public DataSource defaultDataSource(
            @Qualifier("defaultDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().build();
    }

    /** Настройки второй базы: отдельный префикс spring.datasource.rules.*. */
    @Bean(name = "rulesDataSourceProperties")
    @ConfigurationProperties("spring.datasource.rules")
    public DataSourceProperties rulesDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "rulesDataSource")
    public DataSource rulesDataSource(
            @Qualifier("rulesDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().build();
    }

    /**
     * Менеджер сущностей второй базы. Стандартное имя "entityManagerFactory" выбрано
     * специально, чтобы автоконфигурация JPA не создавала второй менеджер над основной базой.
     */
    @Primary
    @Bean(name = "entityManagerFactory")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(
            @Qualifier("rulesDataSource") DataSource rulesDataSource,
            JpaProperties jpaProperties) {
        LocalContainerEntityManagerFactoryBean factory = new LocalContainerEntityManagerFactoryBean();
        factory.setDataSource(rulesDataSource);
        factory.setPackagesToScan("com.starbank.recommendation.dynamic.entity");
        factory.setPersistenceUnitName("rules");

        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        vendorAdapter.setGenerateDdl(false);
        vendorAdapter.setShowSql(false);
        factory.setJpaVendorAdapter(vendorAdapter);

        Map<String, Object> properties = new HashMap<>(jpaProperties.getProperties());
        properties.put("hibernate.hbm2ddl.auto", "none");
        factory.setJpaPropertyMap(properties);
        return factory;
    }

    @Primary
    @Bean(name = "transactionManager")
    /**
     * Менеджер транзакций второй базы.
     *
     * @param entityManagerFactory Фабрика сущностей правил
     * @return Менеджер транзакций
     */
    public PlatformTransactionManager transactionManager(
            @Qualifier("entityManagerFactory") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }

    /**
     * Схему второй базы создаёт и обновляет только Liquibase.
     */
    @Bean
    /**
     * Настраивает Liquibase на вторую базу.
     *
     * @param rulesDataSource Источник данных правил
     * @return Боб миграций
     */
    public SpringLiquibase liquibase(@Qualifier("rulesDataSource") DataSource rulesDataSource) {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(rulesDataSource);
        liquibase.setChangeLog("classpath:db/changelog/db.changelog-master.xml");
        return liquibase;
    }
}
