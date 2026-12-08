package de.htwg.se.balatro.model.handComponent

import de.htwg.se.balatro.model.cardComponent.Card

trait HandEvaluatorInterface extends Serializable {
  def evaluate(cards: List[Card]): PokerHandsInterface
}
