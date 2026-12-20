package de.htwg.se.balatro.util

case class CardSnapshot(selected: Boolean, rank: String, color: CardColor, symbol: CardSymbol) {

}

object CardSnapshot {

  import play.api.libs.json._

  given OWrites[CardSnapshot] = Json.writes[CardSnapshot]

  given Reads[CardSnapshot] = Json.reads[CardSnapshot]
}
