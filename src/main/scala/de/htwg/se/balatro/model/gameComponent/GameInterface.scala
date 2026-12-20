package de.htwg.se.balatro.model.gameComponent

import de.htwg.se.balatro.model.card.Card
import de.htwg.se.balatro.model.handComponent.PokerHandsInterface
import de.htwg.se.balatro.util.{CardSnapshot, GameSnapshot}
import de.htwg.se.balatro.model.handComponent.HandEvaluatorInterface

import scala.util.Try

trait GameInterface {
  def select(indices: List[Int]): GameInterface

  def discard(): Try[GameInterface]

  def play(): Try[GameInterface]

  def sort(isRank: Boolean): Try[GameInterface]

  def nextRound(): GameInterface

  def restart(): GameInterface

  def isRoundWon(): Boolean

  def isRoundLost(): Boolean

  def isFinalBlind(): Boolean

  def blindType(): BlindType

  def score(): Int

  def goal(): Int

  def reward(): Int

  def blindAnte(): Int

  def maxAnte(): Int

  def roundCounter(): Int

  def remainingPlays(): Int

  def remainingDiscards(): Int

  def currentHand(): PokerHandsInterface

  def handCards(): List[Card]

  def selected(): List[Int]

  def money(): Int

  def cardAvailable(): List[(CardSnapshot, Int)]

  def restore(snapshot: GameSnapshot): Try[GameInterface]
}

object GameInterface {
  def apply(evaluator: HandEvaluatorInterface): GameInterface = impl.Game.start(evaluator)
}
