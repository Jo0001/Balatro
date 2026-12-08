package de.htwg.se.balatro.controller.stateComponent.stateImpl

import de.htwg.se.balatro.model.*
import de.htwg.se.balatro.model.gameComponent.BlindType.Small
import de.htwg.se.balatro.model.cardComponent.CardRank.ACE
import de.htwg.se.balatro.model.cardComponent.{Card, CardRank}
import de.htwg.se.balatro.model.gameComponent.BlindType
import de.htwg.se.balatro.model.gameComponent.gameImpl.{Blind, Game, Round}
import de.htwg.se.balatro.util.*
import de.htwg.se.balatro.util.Action.{Play, ViewDeck}
import de.htwg.se.balatro.util.CardSymbol.DIAMONDS
import de.htwg.se.balatro.util.Phase.*
import org.scalatest.matchers.must.Matchers.be
import org.scalatest.matchers.should.Matchers.{a, should, shouldBe}
import org.scalatest.wordspec.AnyWordSpec

import scala.util.Random

class PlayingStateSpec extends AnyWordSpec {
  "PlayingState" should {
    val state = PlayingState()
    "have its phase on Playing" in {
      state.phase should be(Playing)
    }
  }
  "PlayingState" should {
    val state = PlayingState()
    val round = Round(handcards = List(Card(DIAMONDS, ACE)), blind = Blind(Small, reward = 3, goal = 100, ante = 1), handCounter = 3, selected = List(0))
    val game = Game(currentRound = round)
    "transition to game over if remaining plays == 0" in {
      state.handle(Play, game).get._2 shouldBe a[GameOverState]
    }
  }
  "PlayingState" should {
    val state = PlayingState()
    val round = Round(handcards = List(Card(DIAMONDS, ACE)), blind = Blind(Small, reward = 3, goal = 1, ante = 1), selected = List(0))
    val game = Game(currentRound = round)
    "transition to round won if the score is reached" in {
      state.handle(Play, game).get._2 shouldBe a[RoundWonState]
    }
  }
  "PlayingState" should {
    "transition to round won if the score equals the goal exactly" in {
      val state = PlayingState()
      val round = Round(handcards = List(Card(DIAMONDS, ACE)), blind = Blind(Small, reward = 3, goal = 1000, ante = 1), selected = List(0))
      val exactGoal = Game(currentRound = round).play().get.currentRound.score
      val game = Game(currentRound = round.copy(blind = round.blind.copy(goal = exactGoal)))
      state.handle(Play, game).get._2 shouldBe a[RoundWonState]
    }
  }
  "PlayingState" should {
    val state = PlayingState()
    val round = Round(handcards = List(Card(DIAMONDS, ACE)), blind = Blind(Small, reward = 3, goal = 1000, ante = 1), selected = List(0))
    val game = Game(currentRound = round)
    "stay in playing if the goal is not reached and plays remain" in {
      state.handle(Play, game).get._2 shouldBe state
    }
  }

  "PlayingState" should {
    val state = PlayingState()
    val round = Round(handcards = List(Card(DIAMONDS, ACE)), blind = Blind(Small, reward = 3, goal = 1000, ante = 1), selected = List(0))
    val game = Game(currentRound = round)
    "switch to DeckView on command" in {
      state.handle(ViewDeck, game).get._2.phase shouldBe DeckView
    }
  }

  "PlayingState" should {
    val state = PlayingState()
    val king1 = Card(CardSymbol.SPADES, CardRank.KING)
    val two = Card(CardSymbol.HEARTS, CardRank.TWO)
    val king2 = Card(CardSymbol.DIAMONDS, CardRank.KING)
    val round = Round(handcards = List(king1, two, king2), blind = Blind(Small, reward = 3, goal = 100, ante = 1))
    val game = Game(currentRound = round)

    "sort the hand by rank on SortRank and stay in playing" in {
      val (newGame, newState) = state.handle(Action.SortRank, game).get
      newGame.currentRound.handcards should be(List(two, king1, king2))
      newGame.currentRound.isSortedRank shouldBe true
      newState shouldBe state
    }

    "sort the hand by suit on SortSuit and stay in playing" in {
      val (newGame, newState) = state.handle(Action.SortSuit, game).get
      newGame.currentRound.handcards should be(List(king1, king2, two))
      newGame.currentRound.isSortedRank shouldBe false
      newState shouldBe state
    }
  }

  def winningGame(blind: Blind): Game =
    Game(currentRound = Round(
      handcards = List(
        Card(CardSymbol.SPADES, CardRank.ACE),
        Card(CardSymbol.HEARTS, CardRank.ACE),
        Card(CardSymbol.CLUBS, CardRank.TWO),
        Card(CardSymbol.DIAMONDS, CardRank.FIVE),
        Card(CardSymbol.SPADES, CardRank.SEVEN),
        Card(CardSymbol.HEARTS, CardRank.NINE),
        Card(CardSymbol.CLUBS, CardRank.JACK),
        Card(CardSymbol.DIAMONDS, CardRank.KING)),
      selected = List(0, 1),
      blind = blind,
      rand = new Random(1)))

  "A PlayingState on the final blind" should {
    "switch to GameWonState when the boss blind of the last ante is beaten" in {
      val result = PlayingState().handle(Action.Play, winningGame(Blind(BlindType.Boss, 10, 1, 8)))
      result.isSuccess shouldBe true
      result.get._2 shouldBe a[GameWonState]
      result.get._1.currentRound.score should be >= 1
    }

    "switch to RoundWonState when a boss blind below the last ante is beaten" in {
      val result = PlayingState().handle(Action.Play, winningGame(Blind(BlindType.Boss, 10, 1, 7)))
      result.get._2 shouldBe a[RoundWonState]
    }

    "switch to RoundWonState when a non-boss blind of the last ante is beaten" in {
      val small = PlayingState().handle(Action.Play, winningGame(Blind(BlindType.Small, 3, 1, 8)))
      val big = PlayingState().handle(Action.Play, winningGame(Blind(BlindType.Big, 4, 1, 8)))
      small.get._2 shouldBe a[RoundWonState]
      big.get._2 shouldBe a[RoundWonState]
    }
  }
}