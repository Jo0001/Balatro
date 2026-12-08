package de.htwg.se.balatro.model.gameComponent.gameImpl

import de.htwg.se.balatro.model.cardComponent.{Card, CardRank}
import de.htwg.se.balatro.util.CardSymbol

import scala.util.Random

case class Deck(remove: Option[List[Card]] = None, olddeck: Option[List[Card]] = None):
  val deck: List[Card] =
    for {
      r <- CardRank.values.toList
      v <- CardSymbol.values.toList
      card = Card(v, r)
      if !remove.exists(_.contains(card)) && olddeck.forall(_.contains(card))
    } yield card

  def draw(rand: Random, count: Int): (List[Card], Deck) = {
    val drawn: List[Card] = rand.shuffle(deck).take(count)
    val newdeck = Deck(Some(drawn), Some(this.deck))
    (drawn, newdeck)
  }
    


