package de.htwg.se.balatro.controller.stateComponent.stateImpl

import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.util.Action
import de.htwg.se.balatro.util.Phase
import de.htwg.se.balatro.util.RoundError
import scala.util.Success
import scala.util.Failure


class PlayingStateSpec extends AnyWordSpec with Matchers with MockFactory {
  "PlayingState" should {
    "have its phase on Playing" in {
      val state = PlayingState()
      state.phase() shouldBe Phase.Playing
    }


    "transition to RoundWonState when the round is won" in {
      val state = PlayingState()
      val game = mock[GameInterface]
      val next = mock[GameInterface]

      (game.play _).expects().returning(Success(next))
      (next.isRoundWon _).expects().returning(true)
      (next.isFinalBlind _).expects().returning(false)

      val (resGame, resState) = state.handle(Action.Play, game).get

      resGame shouldBe next
      resState.phase() shouldBe Phase.RoundWon
    }

    "transition to GameWonState when the round is won and the Blind is final" in {
      val state = PlayingState()
      val game = mock[GameInterface]
      val next = mock[GameInterface]

      (game.play _).expects().returning(Success(next))
      (next.isRoundWon _).expects().returning(true)
      (next.isFinalBlind _).expects().returning(true)

      val (resGame, resState) = state.handle(Action.Play, game).get

      resGame shouldBe next
      resState.phase() shouldBe Phase.GameWon
    }

    "transition to GameOverState when the round is lost" in {
      val state = PlayingState()
      val game = mock[GameInterface]
      val next = mock[GameInterface]

      (game.play _).expects().returning(Success(next))
      (next.isRoundWon _).expects().returning(false)
      (next.isRoundLost _).expects().returning(true)

      val (resGame, resState) = state.handle(Action.Play, game).get

      resGame shouldBe next
      resState.phase() shouldBe Phase.GameOver
    }


    "stay in playing state when the round/ game is neither won or lost" in {
      val state = PlayingState()
      val game = mock[GameInterface]
      val next = mock[GameInterface]

      (game.play _).expects().returning(Success(next))
      (next.isRoundWon _).expects().returning(false)
      (next.isRoundLost _).expects().returning(false)

      val (resGame, resState) = state.handle(Action.Play, game).get

      resGame shouldBe next
      resState shouldBe state
    }

    "show Error while playing" in {
      val state = PlayingState()
      val game = mock[GameInterface]

      (game.play _).expects().returning(Failure(RoundError.NoCardsSelected))

      state.handle(Action.Play, game).failed.get shouldBe RoundError.NoCardsSelected
    }

    "stay in playing if action is select" in {
      val state = PlayingState()
      val game = mock[GameInterface]
      val newGame = mock[GameInterface]

      (game.select _).expects(List(0,2)).returning(newGame)
      val (resGame, resState) = state.handle(Action.Select(List(0,2)), game).get

      resGame shouldBe newGame
      resState shouldBe state
    }

    "stay in playing if action is discard" in {
      val state = PlayingState()
      val game = mock[GameInterface]
      val newGame = mock[GameInterface]

      (game.discard _).expects().returning(Success(newGame))
      val (resGame, resState) = state.handle(Action.Discard, game).get

      resGame shouldBe newGame
      resState shouldBe state
    }

    "switch to DeckView on command" in {
      val state = PlayingState()
      val game = mock[GameInterface]
      val (newGame, newState) = state.handle(Action.ViewDeck, game).get

      newGame shouldBe game
      newState.phase() shouldBe Phase.DeckView
    }

    "sort the hand by rank on SortRank and stay in playing" in {
      val state = PlayingState()
      val game = mock[GameInterface]
      val newGame = mock[GameInterface]

      (game.sort _).expects(true).returning(Success(newGame))
      val (resGame, resState) = state.handle(Action.SortRank, game).get

      resGame shouldBe newGame
      resState shouldBe state
    }

    "sort the hand by suit on SortSuit and stay in playing" in {
      val state = PlayingState()
      val game = mock[GameInterface]
      val newGame = mock[GameInterface]

      (game.sort _).expects(false).returning(Success(newGame))
      val (resGame, resState) = state.handle(Action.SortSuit, game).get

      resGame shouldBe newGame
      resState shouldBe state
    }

    List(Action.Next, Action.Restart, Action.Back, Action.UnknownCommand).foreach { action =>
      s"ignore $action and stay in PlayingState" in {
        val state = PlayingState()
        val game = mock[GameInterface]

        val (resGame, resState) = state.handle(action, game).get

        resGame shouldBe game
        resState shouldBe state
      }
    }
  }
}