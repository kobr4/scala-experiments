package com.kobr4.tradebot

import akka.actor.ActorSystem
import akka.stream.ActorMaterializer
import com.kobr4.tradebot.api.CoinGeckoPriceAPI
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.{ BeforeAndAfterEach, FlatSpec, Matchers }
import org.scalatest.concurrent.PatienceConfiguration.Timeout
import scala.concurrent.duration._

class CoinGeckoPriceAPIIT extends FlatSpec with ScalaFutures with Matchers {

    implicit val as = ActorSystem()
    implicit val am = ActorMaterializer()
    implicit val ec = as.dispatcher

    it should "fetch OHLC candles from CoinGecko" in {

        val api = new CoinGeckoPriceAPI()
        val candles = api.fetchOhlc("bitcoin", "usd", "365").futureValue(Timeout(5 seconds))
        println(candles)
    }
}