package com.gcap.center.config

import javax.sql.DataSource
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.support.JdbcTransactionManager

@Configuration
class DataSourceConfig {

    // ===== GCAPUSD (primary) ===================================================================
    @Bean
    @Primary
    @ConfigurationProperties("app.datasource.gcapusd")
    fun gcapusdDataSourceProperties(): DataSourceProperties = DataSourceProperties()

    @Bean
    @Primary
    fun gcapusdDataSource(
        @Qualifier("gcapusdDataSourceProperties") properties: DataSourceProperties,
    ): DataSource = properties.initializeDataSourceBuilder().build()

    @Bean
    @Primary
    fun gcapusdJdbcTemplate(
        @Qualifier("gcapusdDataSource") dataSource: DataSource,
    ): JdbcTemplate = JdbcTemplate(dataSource)

    @Bean
    @Primary
    fun gcapusdTransactionManager(
        @Qualifier("gcapusdDataSource") dataSource: DataSource,
    ): JdbcTransactionManager = JdbcTransactionManager(dataSource)

    // ===== broadcast_gold_uat (secondary) ======================================================
    @Bean
    @ConfigurationProperties("app.datasource.broadcast")
    fun broadcastDataSourceProperties(): DataSourceProperties = DataSourceProperties()

    @Bean
    fun broadcastDataSource(
        @Qualifier("broadcastDataSourceProperties") properties: DataSourceProperties,
    ): DataSource = properties.initializeDataSourceBuilder().build()

    @Bean
    fun broadcastJdbcTemplate(
        @Qualifier("broadcastDataSource") dataSource: DataSource,
    ): JdbcTemplate = JdbcTemplate(dataSource)

    @Bean
    fun broadcastTransactionManager(
        @Qualifier("broadcastDataSource") dataSource: DataSource,
    ): JdbcTransactionManager = JdbcTransactionManager(dataSource)
}
