package io.github.kkamtte.tradeolap

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import kotlin.test.assertTrue

@Import(TestcontainersConfiguration::class)
@SpringBootTest
class DatabaseConnectionTest(
    @Autowired private val mysql: JdbcTemplate,
    @Autowired @Qualifier("clickHouseJdbcTemplate") private val clickHouse: JdbcTemplate,
) {

    @Test
    fun `기본 JdbcTemplate은 MySQL에 붙는다`() {
        val version = mysql.queryForObject("SELECT VERSION()", String::class.java)!!
        assertTrue(version.startsWith("8.4"), version)
    }

    @Test
    fun `clickHouseJdbcTemplate은 ClickHouse에 붙는다`() {
        val version = clickHouse.queryForObject("SELECT version()", String::class.java)!!
        assertTrue(version.startsWith("26.8"), version)
    }
}
