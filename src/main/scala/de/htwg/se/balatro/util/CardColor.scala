package de.htwg.se.balatro.util

enum CardColor {
  case BLUE, YELLOW, RED, BLACK
}

object CardColor {

  import play.api.libs.json._

  given Writes[CardColor] = Writes(c => JsString(c.toString))
  given Reads[CardColor] = Reads.of[String].map(CardColor.valueOf)
}