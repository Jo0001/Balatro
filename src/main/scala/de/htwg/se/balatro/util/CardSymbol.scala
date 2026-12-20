package de.htwg.se.balatro.util

enum CardSymbol {
  case SPADES, DIAMONDS, HEARTS, CLUBS
}


object CardSymbol {

  import play.api.libs.json._

  given Writes[CardSymbol] = Writes(c => JsString(c.toString))

  given Reads[CardSymbol] = Reads.of[String].map(CardSymbol.valueOf)
}
