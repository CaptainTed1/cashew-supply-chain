package com.cashew.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import java.util.Properties;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
@EnableTransactionManagement
@ComponentScan(basePackages = "com.cashew")
public class AppConfig {

  @Bean
  public CorsFilter corsFilter() {
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    CorsConfiguration config = new CorsConfiguration();

    config.setAllowCredentials(true);
    config.setAllowedOrigins(
        Env.getList(
            "CASHEW_CORS_ALLOWED_ORIGINS",
            List.of(
                "http://localhost:3000", "https://hoppscotch.io", "https://amna.hoppscotch.io")));
    config.addAllowedHeader("*");
    config.addAllowedMethod("*");

    source.registerCorsConfiguration("/**", config);
    return new CorsFilter(source);
  }

  @Bean
  public DataSource dataSource() {
    HikariConfig config = new HikariConfig();
    config.setJdbcUrl(
        Env.get("CASHEW_DB_URL", "jdbc:postgresql://localhost:5432/cashew_supply_chain"));
    config.setUsername(Env.get("CASHEW_DB_USER", "postgres"));
    config.setPassword(Env.get("CASHEW_DB_PASSWORD", "root"));
    config.setDriverClassName(Env.get("CASHEW_DB_DRIVER", "org.postgresql.Driver"));
    config.setMaximumPoolSize(Env.getInt("CASHEW_DB_POOL_SIZE", 10));
    config.setMinimumIdle(Env.getInt("CASHEW_DB_MIN_IDLE", 2));
    config.setConnectionTimeout(Env.getLong("CASHEW_DB_CONNECTION_TIMEOUT_MS", 30000));
    config.setIdleTimeout(Env.getLong("CASHEW_DB_IDLE_TIMEOUT_MS", 600000));
    config.setMaxLifetime(Env.getLong("CASHEW_DB_MAX_LIFETIME_MS", 1800000));
    config.setPoolName("CashewHikariPool");

    return new HikariDataSource(config);
  }

  @Bean
  @DependsOn("flyway")
  public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
    LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
    em.setDataSource(dataSource());
    em.setPackagesToScan("com.cashew");

    HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
    em.setJpaVendorAdapter(vendorAdapter);
    em.setJpaProperties(hibernateProperties());

    return em;
  }

  private Properties hibernateProperties() {
    Properties properties = new Properties();
    properties.put(
        "hibernate.dialect",
        Env.get("CASHEW_DB_DIALECT", "org.hibernate.dialect.PostgreSQLDialect"));
    properties.put("hibernate.hbm2ddl.auto", Env.get("CASHEW_HBM2DDL", "validate"));
    properties.put("hibernate.show_sql", Env.get("CASHEW_SHOW_SQL", "false"));
    properties.put("hibernate.format_sql", Env.get("CASHEW_FORMAT_SQL", "true"));
    return properties;
  }

  @Bean
  public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
    JpaTransactionManager transactionManager = new JpaTransactionManager();
    transactionManager.setEntityManagerFactory(entityManagerFactory);
    return transactionManager;
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean(initMethod = "migrate")
  public Flyway flyway(DataSource dataSource) {
    return Flyway.configure()
        .dataSource(dataSource)
        .locations("classpath:db/migration")
        .baselineOnMigrate(true)
        .load();
  }

  @Bean
  public LocalValidatorFactoryBean validator() {
    return new LocalValidatorFactoryBean();
  }
}
