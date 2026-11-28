package com.kobr4.tradebot

import akka.actor.ActorSystem
import akka.stream.ActorMaterializer
import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock._
import com.github.tomakehurst.wiremock.core.WireMockConfiguration.options
import com.kobr4.tradebot.api.CoinGeckoPriceAPI
import org.scalatest.concurrent.PatienceConfiguration.Timeout
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.{BeforeAndAfterEach, FlatSpec, Matchers}

import scala.concurrent.duration._
import scala.util.Random

class CoinGeckoPriceAPITest extends FlatSpec with Matchers with ScalaFutures with BeforeAndAfterEach {

  val port = Math.abs(Random.nextInt()) % 4096 + 1024
  val wireMockServer = new WireMockServer(options().port(port))

  implicit val as = ActorSystem()
  implicit val am = ActorMaterializer()
  implicit val ec = as.dispatcher

  override def beforeEach {
    wireMockServer.start()
  }

  override def afterEach {
    wireMockServer.stop()
  }

  it should "parse OHLC candles from CoinGecko" in {
    val body =
      """
        |[
        |  [ 1609459200000, 29000.0, 29500.0, 28000.0, 29200.0 ],
        |  [ 1609545600000, 29200.0, 30000.0, 29000.0, 29650.0 ]
        |]
        |""".stripMargin

    wireMockServer.stubFor(get(urlPathEqualTo("/api/v3/coins/bitcoin/ohlc"))
      .withQueryParam("vs_currency", equalTo("usd"))
      .withQueryParam("days", equalTo("30"))
      .willReturn(aResponse()
        .withHeader("Content-Type", "application/json")
        .withBody(body)))

    val api = new CoinGeckoPriceAPI(s"http://127.0.0.1:$port")
    val candles = api.fetchOhlc("bitcoin", "usd", "30").futureValue(Timeout(5 seconds))

    candles should have size 2
    candles.head.open shouldBe BigDecimal("29000.0")
    candles.head.close shouldBe BigDecimal("29200.0")
  }
}
