package com.kobr4.tradebot.model

import java.time.{Instant, ZoneId, ZonedDateTime}

/**
  * Represents a single OHLC candlestick point.
  * date is in UTC.
  */
case class OhlcCandle(
  date: ZonedDateTime,
  open: BigDecimal,
  high: BigDecimal,
  low: BigDecimal,
  close: BigDecimal
)

object OhlcCandle {
  def fromEpochMillis(ts: Long, open: BigDecimal, high: BigDecimal, low: BigDecimal, close: BigDecimal): OhlcCandle =
    OhlcCandle(ZonedDateTime.ofInstant(Instant.ofEpochMilli(ts), ZoneId.of("UTC")), open, high, low, close)
}
