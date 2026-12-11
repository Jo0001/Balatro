package de.htwg.se.balatro.controller.controllerComponent.controllerImpl

import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.controller.storageComponent.GameStorageStrategyInterface
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.util.{Action, RoundError}
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import scala.util.{Failure, Success}

class HandleCommandSpec extends AnyWordSpec with Matchers with MockFactory {

  private def controllerWith(game: GameInterface, state: GameStateInterface): Controller = {
    val storage = mock[GameStorageStrategyInterface]
    (storage.load _).expects().returning(Failure(new Exception("none")))
    new Controller(using game, storage, state)
  }

  "HandleCommand" should {

    "apply the game and state returned by the state on doStep" in {
      val game     = mock[GameInterface]
      val newGame  = mock[GameInterface]
      val state    = mock[GameStateInterface]
      val newState = mock[GameStateInterface]
      val controller = controllerWith(game, state)

      (state.handle _).expects(Action.Play, game)
        .returning(Success((newGame, newState)))

      new HandleCommand(controller, Action.Play).doStep()

      controller.currentGame shouldBe newGame
      controller.currentState shouldBe newState
    }

    "restore the old game and state on undoStep" in {
      val game     = mock[GameInterface]
      val newGame  = mock[GameInterface]
      val state    = mock[GameStateInterface]
      val newState = mock[GameStateInterface]
      val controller = controllerWith(game, state)

      (state.handle _).expects(Action.Play, game)
        .returning(Success((newGame, newState)))

      val command = new HandleCommand(controller, Action.Play)
      command.doStep()
      command.undoStep()

      controller.currentGame shouldBe game
      controller.currentState shouldBe state
    }

    "apply the new game and state again on redoStep" in {
      val game     = mock[GameInterface]
      val newGame  = mock[GameInterface]
      val state    = mock[GameStateInterface]
      val newState = mock[GameStateInterface]
      val controller = controllerWith(game, state)

      (state.handle _).expects(Action.Play, game)
        .returning(Success((newGame, newState)))

      val command = new HandleCommand(controller, Action.Play)
      command.doStep()
      command.undoStep()
      command.redoStep()

      controller.currentGame shouldBe newGame
      controller.currentState shouldBe newState
    }

    "store a RoundError and keep game and state on doStep" in {
      val game  = mock[GameInterface]
      val state = mock[GameStateInterface]
      val controller = controllerWith(game, state)

      (state.handle _).expects(Action.Play, game)
        .returning(Failure(RoundError.NoCardsSelected))

      new HandleCommand(controller, Action.Play).doStep()

      controller.lastError shouldBe Some(RoundError.NoCardsSelected)
      controller.currentGame shouldBe game
      controller.currentState shouldBe state
    }

    "keep game and state when a failed command is undone" in {
      val game  = mock[GameInterface]
      val state = mock[GameStateInterface]
      val controller = controllerWith(game, state)

      (state.handle _).expects(Action.Play, game)
        .returning(Failure(RoundError.NoCardsSelected))

      val command = new HandleCommand(controller, Action.Play)
      command.doStep()
      command.undoStep()

      controller.currentGame shouldBe game
      controller.currentState shouldBe state
    }

    "rethrow errors that are not a RoundError" in {
      val game  = mock[GameInterface]
      val state = mock[GameStateInterface]
      val controller = controllerWith(game, state)

      (state.handle _).expects(Action.Play, game)
        .returning(Failure(new RuntimeException("boom")))

      assertThrows[RuntimeException] {
        new HandleCommand(controller, Action.Play).doStep()
      }
    }
  }
}