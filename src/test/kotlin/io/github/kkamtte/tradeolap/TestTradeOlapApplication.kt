package io.github.kkamtte.tradeolap

import org.springframework.boot.fromApplication
import org.springframework.boot.with


fun main(args: Array<String>) {
	fromApplication<TradeOlapApplication>().with(TestcontainersConfiguration::class).run(*args)
}
