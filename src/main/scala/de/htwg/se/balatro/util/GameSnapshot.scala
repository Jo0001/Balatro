package de.htwg.se.balatro.util

case class GameSnapshot(blindName: String, score: Int, goal: Int, reward: Int, ante: Int, maxAnte: Int, roundCounter: Int, hands: Int, discards: Int, chips: Int, multiplier: Int, chipsTotal: Int, handName: String, handcards: List[CardSnapshot], phase: Phase, lastError: Option[RoundError] = None, money: Int = 0, deckView: List[(CardSnapshot, Int)]) {
}

object GameSnapshot {

  import play.api.libs.json._

  given OWrites[GameSnapshot] = Json.writes[GameSnapshot]

  given Reads[GameSnapshot] = Json.reads[GameSnapshot]
}
