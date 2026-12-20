package de.htwg.se.balatro.util

import play.api.libs.json._

enum RoundError(message: String) extends Exception(message):
  case NoCardsSelected extends RoundError("No cards selected")
  case TooManyCardsSelected extends RoundError("Too many cards selected")
  case NoPlaysRemaining extends RoundError("No plays left")
  case NoDiscardsRemaining extends RoundError("No discards left")

object RoundError:
  given Writes[RoundError] = Writes(e => JsString(e.productPrefix))
  given Reads[RoundError] = Reads.of[String].map(RoundError.valueOf)