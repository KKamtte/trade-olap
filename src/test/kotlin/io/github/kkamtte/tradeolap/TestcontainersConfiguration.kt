package io.github.kkamtte.tradeolap

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.springframework.test.context.DynamicPropertyRegistrar
import org.testcontainers.clickhouse.ClickHouseContainer
import org.testcontainers.mysql.MySQLContainer
import org.testcontainers.utility.DockerImageName

/** 이미지 버전은 compose.yaml 과 같게 맞춘다. */
@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    fun mysqlContainer() = MySQLContainer(DockerImageName.parse("mysql:8.4.13"))

    @Bean
    fun clickHouseContainer() = ClickHouseContainer(DockerImageName.parse("clickhouse/clickhouse-server:26.8"))

    @Bean
    fun clickHouseProperties(container: ClickHouseContainer) = DynamicPropertyRegistrar { registry ->
        registry.add("clickhouse.url", container::getJdbcUrl)
        registry.add("clickhouse.username", container::getUsername)
        registry.add("clickhouse.password", container::getPassword)
    }
}
