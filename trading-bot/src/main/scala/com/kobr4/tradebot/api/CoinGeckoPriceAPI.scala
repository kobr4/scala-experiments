package com.kobr4.tradebot.api

import akka.actor.ActorSystem
import akka.http.scaladsl.Http
import akka.http.scaladsl.model._
import akka.http.scaladsl.unmarshalling.Unmarshal
import akka.stream.ActorMaterializer
import com.kobr4.tradebot.model.OhlcCandle
import com.typesafe.scalalogging.StrictLogging
import play.api.libs.json._

import scala.concurrent.{ExecutionContext, Future}

/**
  * Simple client for CoinGecko OHLC endpoint.
  * Docs: https://www.coingecko.com/en/api/documentation (GET /coins/{id}/ohlc)
  * Response is an array of arrays: [ [ timestamp, open, high, low, close ], ... ]
  */
class CoinGeckoPriceAPI(val baseUrl: String = CoinGeckoPriceAPI.rootUrl)(implicit
  arf: ActorSystem,
  am: ActorMaterializer,
  ec: ExecutionContext) extends StrictLogging {

  /**
    * Fetch OHLC candles for a coin by id, on a given vs_currency and for a given days window.
    * @param coinId        CoinGecko coin id (e.g. "bitcoin", "ethereum")
    * @param vsCurrency    e.g. "usd", "eur"
    * @param days          Number of days or special keywords supported by CG (1, 7, 14, 30, 90, 180, 365, max)
    */
  def fetchOhlc(coinId: String, vsCurrency: String = "usd", days: String = "30"): Future[List[OhlcCandle]] = {
    val path = s"/api/v3/coins/$coinId/ohlc?vs_currency=$vsCurrency&days=$days"
    CoinGeckoPriceAPI.httpGet(s"$baseUrl$path").map { body =>
      Json.parse(body).as[List[List[JsValue]]].collect {
        case (ts :: open :: high :: low :: close :: Nil) =>
          OhlcCandle.fromEpochMillis(ts.as[Long], open.as[BigDecimal], high.as[BigDecimal], low.as[BigDecimal], close.as[BigDecimal])
      }
    }
  }
}

object CoinGeckoPriceAPI extends StrictLogging {
  val rootUrl = "https://api.coingecko.com"

  private def httpGet(url: String)(implicit arf: ActorSystem, am: ActorMaterializer, ec: ExecutionContext): Future[String] = {
    logger.info(s"GET $url")
    Http().singleRequest(HttpRequest(uri = url)).flatMap { response =>
      if (response.status == StatusCodes.OK)
        Unmarshal(response.entity.withSizeLimit(20000000)).to[String]
      else {
        logger.error("Unexpected response code ({}) reason ({})", response.status.value, response.status.reason())
        Unmarshal(response.entity).to[String].map(body => logger.error(body))
        response.discardEntityBytes()
        Future.failed(new RuntimeException(s"Return code was ${response.status}"))
      }
    }
  }
}
