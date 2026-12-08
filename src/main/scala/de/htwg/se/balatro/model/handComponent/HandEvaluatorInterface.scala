package de.htwg.se.balatro.model.handComponent

import de.htwg.se.balatro.model.cardComponet.Card

trait HandEvaluatorInterface {
  def evaluate(cards: List[Card]): PokerHandsInterface
}
