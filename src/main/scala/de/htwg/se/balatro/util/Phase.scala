package de.htwg.se.balatro.util

enum Phase {
  case Playing, RoundWon, GameOver, GameWon, DeckView
}

object Phase {

  import play.api.libs.json._

  given Writes[Phase] = Writes(c => JsString(c.toString))

  given Reads[Phase] = Reads.of[String].map(Phase.valueOf)
}