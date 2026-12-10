package de.htwg.se.balatro.model.gameComponent.gameImpl

import de.htwg.se.balatro.model.card.{Card, CardRank}
import de.htwg.se.balatro.model.gameComponent.BlindType
import de.htwg.se.balatro.model.handComponent.{HandEvaluatorInterface, PokerHandsInterface}
import de.htwg.se.balatro.util.{CardSnapshot, CardSymbol, RoundError}
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import scala.util.Random

class GameSpec extends AnyWordSpec with Matchers with MockFactory {

  private def emptyGame(blind: Blind = Blind(BlindType.Small, 3, 100, 1), roundNumber: Int = 1, player: Player = Player(0)): Game =
    Game(player = player, currentRound = Round(handcards = Nil, blind = blind, evaluator = mock[HandEvaluatorInterface]), roundNumber = roundNumber)

  private def roundOf(evaluator: HandEvaluatorInterface = mock[HandEvaluatorInterface],
                      blind: Blind = Blind(BlindType.Small, 3, 100, 1),
                      handcards: List[Card] = Nil,
                      selected: List[Int] = Nil,
                      score: Int = 0,
                      handCounter: Int = 0): Round =
    Round(handcards = handcards, selected = selected, evaluator = evaluator,
      score = score, blind = blind, handCounter = handCounter)

  private def startedGame(): Game =
    Game.start(mock[HandEvaluatorInterface], new Random(42))

  "Game.start()" should {
    "start a fresh game in round 1" in {
      val game = startedGame()
      game.roundCounter() shouldBe 1
      game.score() shouldBe 0
      game.remainingPlays() shouldBe 4
      game.handCards().size shouldBe 8
    }
  }

  "Game.restart" should {
    "start a fresh game" in {
      val fresh = emptyGame(roundNumber = 4).restart()
      fresh.roundCounter() shouldBe 1
      fresh.score() shouldBe 0
      fresh.remainingPlays() shouldBe 4
      fresh.handCards().size shouldBe 8
    }
  }

  "Game.discard" should {
    "wrap the discarded round on success" in {
      val ace = Card(CardSymbol.DIAMONDS, CardRank.ACE)
      val king = Card(CardSymbol.HEARTS, CardRank.KING)
      val game = Game(currentRound = roundOf(handcards = List(ace, king), selected = List(0)))

      val result = game.discard().get

      result.remainingDiscards() shouldBe 3
      result.handCards().size shouldBe 2
      result.selected() shouldBe empty
    }
  }

  "Game.play" should {
    "wrap the played round on success" in {
      val evaluator = mock[HandEvaluatorInterface]
      val hand = mock[PokerHandsInterface]
      val ace = Card(CardSymbol.DIAMONDS, CardRank.ACE)
      val king = Card(CardSymbol.HEARTS, CardRank.KING)
      val game = Game(currentRound = roundOf(evaluator = evaluator, handcards = List(ace, king), selected = List(0)))

      (evaluator.evaluate _).expects(List(ace)).returning(hand)
      (hand.scoreTotal _).expects().returning(15)

      val result = game.play().get

      result.score() shouldBe 15
      result.remainingPlays() shouldBe 3
      result.selected() shouldBe empty
    }
  }

  "Game.sort" should {
    val cards = List(
      Card(CardSymbol.SPADES, CardRank.KING),
      Card(CardSymbol.HEARTS, CardRank.TWO),
      Card(CardSymbol.CLUBS, CardRank.ACE),
      Card(CardSymbol.DIAMONDS, CardRank.FIVE)
    )
    def game = Game(currentRound = Round(handcards = cards, blind = Blind(BlindType.Small, 3, 100, 1), evaluator = mock[HandEvaluatorInterface]),
    roundNumber = 3)

    "succeed and wrap the sorted round for both sort modes" in {
      val g = game
      List(true, false).foreach { isRank =>
        val result = g.sort(isRank)
        result.isSuccess shouldBe true
        result.get.currentRound shouldBe g.currentRound.sort(isRank).get
      }
    }

    "keep exactly the same cards in the hand" in {
      val g = game
      List(true, false).foreach { isRank =>
        g.sort(isRank).get.handCards() should contain theSameElementsAs cards
      }
    }

    "leave the rest of the game untouched" in {
      val g = game
      val result = g.sort(true).get
      result.player shouldBe g.player
      result.roundCounter() shouldBe 3
      result.maxAnte() shouldBe game.maxAnte()
    }
  }

  "Game" should {

    "have ante 8" in {
      emptyGame().maxAnte() shouldBe 8
    }

    "fail to play without selected cards" in {
      emptyGame().play().failed.get shouldBe RoundError.NoCardsSelected
    }

    "fail to discard without selected cards" in {
      emptyGame().discard().failed.get shouldBe RoundError.NoCardsSelected
    }

    "select cards" in {
      emptyGame().select(List(1, 2, 3)).selected() should contain theSameElementsAs List(1, 2, 3)
    }
  }

  "isFinalBlind" should {
    def gameWith(blindType: BlindType, ante: Int): Game =
      emptyGame(Blind(blindType, 1, 1, ante))

    "be true for the boss blind of the last ante" in {
      gameWith(BlindType.Boss, 8).isFinalBlind() shouldBe true
    }

    "be true for a boss blind beyond the last ante" in {
      gameWith(BlindType.Boss, 9).isFinalBlind() shouldBe true
    }

    "be false for a boss blind before the last ante" in {
      gameWith(BlindType.Boss, 7).isFinalBlind() shouldBe false
    }

    "be false for small and big blinds, even on the last ante" in {
      gameWith(BlindType.Small, 8).isFinalBlind() shouldBe false
      gameWith(BlindType.Big, 8).isFinalBlind() shouldBe false
    }
  }

  "Game.nextRound" should {
    "pay the blind reward" in {
      emptyGame(player = Player(5)).nextRound().money() shouldBe 8
    }

    "count the round up" in {
      emptyGame().nextRound().roundCounter() shouldBe 2
    }

    "start a fresh round" in {
      val round = emptyGame().nextRound().currentRound
      round.score shouldBe 0
      round.handCounter shouldBe 0
      round.discardCounter shouldBe 0
      round.selected shouldBe empty
      round.handcards.size shouldBe 8
    }

    "raise the reward by one and the goal by 6 percent" in {
      val blind = emptyGame().nextRound().currentRound.blind
      blind.reward shouldBe 4
      blind.goal shouldBe 106
    }

    List(
      (BlindType.Small, 1, BlindType.Big, 1),
      (BlindType.Big, 1, BlindType.Boss, 1),
      (BlindType.Boss, 1, BlindType.Small, 2)
    ).foreach { (from, ante, to, nextAnte) =>
      s"move from $from (ante $ante) to $to (ante $nextAnte)" in {
        val blind = emptyGame(Blind(from, 3, 100, ante)).nextRound().currentRound.blind
        blind.blindType shouldBe to
        blind.ante shouldBe nextAnte
      }
    }
  }

  "Game.cardAvailable" should {
    val sortedFullDeck = Deck().deck.sortBy(c => (c.symbol.ordinal, c.rank.ordinal))

    "contain every card of a full deck" in {
      startedGame().cardAvailable().size shouldBe sortedFullDeck.size
    }
    
    "never mark a card as selected" in {
      startedGame().cardAvailable().foreach { case (snap, _) => snap.selected shouldBe false }
    }

    "keep rank, color and symbol and sort by symbol, then rank" in {
      startedGame().cardAvailable().map(_._1) shouldBe
        sortedFullDeck.map(c => CardSnapshot(false, c.rank.toString, c.color, c.symbol))
    }

    "mark exactly the cards of the current deck with 1 and all others with 0" in {
      val game = startedGame()
      val remaining = game.currentRound.deck.deck
      game.cardAvailable().map(_._2) shouldBe
        sortedFullDeck.map(c => if remaining.contains(c) then 1 else 0)
    }

    "mark at least one card as available and one as not available" in {
      val flags = startedGame().cardAvailable().map(_._2)
      flags.contains(1) shouldBe true
      flags.contains(0) shouldBe true
    }
  }

  "Game getters" should {
    val bossBlind = Blind(BlindType.Boss, 5, 200, 3)

    "return the values of the current blind" in {
      val game = Game(currentRound = roundOf(blind = bossBlind))
      game.blindAnte() shouldBe 3
      game.blindType() shouldBe BlindType.Boss
      game.goal() shouldBe 200
      game.reward() shouldBe 5
    }

    "return the remaining discards" in {
      Game(currentRound = roundOf()).remainingDiscards() shouldBe 4
    }

    "hand the selected cards to the evaluator for the current hand" in {
      val evaluator = mock[HandEvaluatorInterface]
      val hand = mock[PokerHandsInterface]
      val game = Game(currentRound = roundOf(evaluator = evaluator))

      (evaluator.evaluate _).expects(List()).returning(hand)

      game.currentHand() shouldBe hand
    }

    "report a won round when the goal is reached" in {
      Game(currentRound = roundOf(blind = bossBlind, score = 200)).isRoundWon() shouldBe true
      Game(currentRound = roundOf(blind = bossBlind, score = 199)).isRoundWon() shouldBe false
    }

    "report a lost round when no plays are remaining" in {
      Game(currentRound = roundOf(handCounter = 4)).isRoundLost() shouldBe true
      Game(currentRound = roundOf(handCounter = 3)).isRoundLost() shouldBe false
    }
  }
}