package de.htwg.se.balatro.model.handComponent

import de.htwg.se.balatro.model.card.Card

trait HandEvaluatorInterface extends Serializable {
  def evaluate(cards: List[Card]): PokerHandsInterface
}

object HandEvaluatorInterface {
  def apply(): HandEvaluatorInterface = {
    new impl.HandEvaluator
  }
}
