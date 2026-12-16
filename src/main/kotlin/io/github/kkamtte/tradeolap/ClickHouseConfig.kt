package io.github.kkamtte.tradeolap

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.DriverManagerDataSource
import javax.sql.DataSource

/**
 * MySQL은 Boot 자동 설정(spring.datasource)을 그대로 쓰고, ClickHouse만 따로 등록한다.
 * defaultCandidate = false 라서 @Qualifier("clickHouse…") 없이 주입하면 항상 MySQL이다.
 */
@Configuration(proxyBeanMethods = false)
class ClickHouseConfig {

    @Bean(defaultCandidate = false)
    fun clickHouseDataSource(
        @Value("\${clickhouse.url}") url: String,
        @Value("\${clickhouse.username}") username: String,
        @Value("\${clickhouse.password}") password: String,
    ): DataSource = DriverManagerDataSource(url, username, password)

    @Bean(defaultCandidate = false)
    fun clickHouseJdbcTemplate(@Qualifier("clickHouseDataSource") dataSource: DataSource) = JdbcTemplate(dataSource)
}
