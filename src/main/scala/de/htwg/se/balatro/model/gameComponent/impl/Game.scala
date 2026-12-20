package de.htwg.se.balatro.model.gameComponent.impl

import de.htwg.se.balatro.model.card.{Card, CardRank}
import de.htwg.se.balatro.model.gameComponent.BlindType.*
import de.htwg.se.balatro.model.gameComponent.{BlindType, GameInterface}
import de.htwg.se.balatro.model.handComponent.{HandEvaluatorInterface, PokerHandsInterface}
import de.htwg.se.balatro.util.{CardSnapshot, GameSnapshot}

import scala.util.{Random, Try}

case class Game(player: Player = Player(0),
                currentRound: Round,
                roundNumber: Int = 1) extends GameInterface {
  val ante = 8

  def select(indices: List[Int]): Game = {
    copy(currentRound = currentRound.select(indices))
  }

  def discard(): Try[Game] = {
    currentRound.discard().map(round => copy(currentRound = round))
  }

  def play(): Try[Game] = {
    currentRound.play().map(round => copy(currentRound = round))
  }

  def sort(isRank: Boolean): Try[Game] = {
    currentRound.sort(isRank).map(round => copy(currentRound = round))
  }

  def cardAvailable(): List[(CardSnapshot, Int)] =
    val fulldeck = Deck()
    val sortedFullDeck = fulldeck.deck.sortBy(c => (c.symbol.ordinal, c.rank.ordinal))
    for {
      c <- sortedFullDeck
    } yield (CardSnapshot(false, c.rank.toString, c.color, c.symbol), if currentRound.deck.deck.contains(c) then 1 else 0)

  def isFinalBlind(): Boolean =
    currentRound.blind.blindType == Boss && currentRound.blind.ante >= ante

  def nextRound(): Game = {
    val blind = currentRound.blind
    val (nextType, nextAnte) = blind.blindType match
      case Small => (Big, blind.ante)
      case Big => (Boss, blind.ante)
      case Boss => (Small, blind.ante + 1)
    val newRound = Round.start(Deck(), Blind(nextType, blind.reward + 1, (blind.goal * 1.06).toInt, nextAnte), currentRound.evaluator, currentRound.rand)
    copy(player = Player(player.money + blind.reward), currentRound = newRound, roundNumber = roundNumber + 1)
  }

  def blindAnte(): Int = currentRound.blind.ante

  def blindType(): BlindType = currentRound.blind.blindType

  def currentHand(): PokerHandsInterface = currentRound.currentHand()

  def goal(): Int = currentRound.blind.goal

  def handCards(): List[Card] = currentRound.handcards

  def isRoundLost(): Boolean = currentRound.isLost

  def isRoundWon(): Boolean = currentRound.isWon

  def maxAnte(): Int = ante

  def money(): Int = player.money

  def remainingDiscards(): Int = currentRound.remainingDiscards

  def remainingPlays(): Int = currentRound.remainingPlays

  def restart(): GameInterface = Game.start(currentRound.evaluator)

  def reward(): Int = currentRound.blind.reward

  def roundCounter(): Int = roundNumber

  def score(): Int = currentRound.score

  def selected(): List[Int] = currentRound.selected

  def restore(s: GameSnapshot): Try[Game] = Try {
    def toCard(c: CardSnapshot): Card = Card(c.symbol, CardRank.valueOf(c.rank))

    val hand = s.handcards.map(toCard)
    val selectedIdx = s.handcards.zipWithIndex.collect { case (c, i) if c.selected => i }
    val available = s.deckView.collect { case (c, 1) => toCard(c) }

    val blind = Blind(BlindType.valueOf(s.blindName), s.reward, s.goal, s.ante)

    val round = currentRound.copy(
      handcards = hand,
      discardCounter = currentRound.maxDiscards - s.discards,
      handCounter = currentRound.maxPlays - s.hands,
      selected = selectedIdx,
      deck = Deck(olddeck = Some(available)),
      score = s.score,
      blind = blind,
      isSortedRank = hand == hand.sortBy(c => (c.rank.ordinal, c.symbol.ordinal))
    )

    Game(Player(s.money), round, s.roundCounter)
  }
}

object Game:
  def start(evaluator: HandEvaluatorInterface, rand: Random = Random): Game =
    val deck = Deck()
    val round = Round.start(deck, Blind(Small, 3, 100, 1), evaluator, rand)
    Game(currentRound = round)