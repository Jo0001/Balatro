package de.htwg.se.balatro.controller.controllerComponent.impl

import de.htwg.se.balatro.controller.controllerComponent.impl.Controller
import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.controller.storageComponent.GameStorageInterface
import de.htwg.se.balatro.util.*
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import de.htwg.se.balatro.util.Observer
import de.htwg.se.balatro.model.card.{Card, CardRank}
import de.htwg.se.balatro.model.gameComponent.{BlindType, GameInterface}
import de.htwg.se.balatro.model.handComponent.{HandEvaluatorInterface, PokerHandTypes, PokerHandsInterface}

import scala.util.{Failure, Success, Try}

class ControllerSpec extends AnyWordSpec with Matchers with MockFactory {

  // handle() saves a snapshot after every action. A mock answers nothing it was not told about,
  // so the snapshot reads and the save have to be allowed here
  private def allowSnapshot(games: Seq[GameInterface], states: Seq[GameStateInterface]): Unit = {
    games.foreach { game =>
      val hand = mock[PokerHandsInterface]
      (game.blindType _).expects().returning(BlindType.Small).anyNumberOfTimes()
      (game.score _).expects().returning(0).anyNumberOfTimes()
      (game.goal _).expects().returning(0).anyNumberOfTimes()
      (game.reward _).expects().returning(0).anyNumberOfTimes()
      (game.blindAnte _).expects().returning(1).anyNumberOfTimes()
      (game.maxAnte _).expects().returning(8).anyNumberOfTimes()
      (game.roundCounter _).expects().returning(1).anyNumberOfTimes()
      (game.remainingPlays _).expects().returning(4).anyNumberOfTimes()
      (game.remainingDiscards _).expects().returning(3).anyNumberOfTimes()
      (game.money _).expects().returning(0).anyNumberOfTimes()
      (game.selected _).expects().returning(List()).anyNumberOfTimes()
      (game.handCards _).expects().returning(List()).anyNumberOfTimes()
      (game.cardAvailable _).expects().returning(List()).anyNumberOfTimes()
      (game.currentHand _).expects().returning(hand).anyNumberOfTimes()
      (hand.hand _).expects().returning(PokerHandTypes.EMPTY).anyNumberOfTimes()
      (hand.chips _).expects().returning(0).anyNumberOfTimes()
      (hand.mult _).expects().returning(0).anyNumberOfTimes()
      (hand.chipsTotal _).expects().returning(0).anyNumberOfTimes()
    }
    states.foreach(state => (state.phase _).expects().returning(Phase.Playing).anyNumberOfTimes())
  }

  private def allowSave(storage: GameStorageInterface,
                        games: Seq[GameInterface],
                        states: Seq[GameStateInterface]): Unit = {
    allowSnapshot(games, states)
    (storage.save _).expects(*).returning(Success(())).anyNumberOfTimes()
  }


  "Controller" should {

    "use the start game if nothing is saved" in {
      val startGame = mock[GameInterface]
      val storage = mock[GameStorageInterface]
      val state = mock[GameStateInterface]

      (storage.load _).expects().returning(Failure(new Exception("no gamestate")))

      val controller = new Controller(startGame, storage, state)

      controller.currentGame shouldBe startGame
      controller.currentState shouldBe state
    }

    "use the restored game and the saved phase if something is saved" in {
      val startGame = mock[GameInterface]
      val restoredGame = mock[GameInterface]
      val storage = mock[GameStorageInterface]
      val state = mock[GameStateInterface]
      val snapshot = GameSnapshot("Small", 0, 100, 3, 1, 8, 1, 4, 4, 0, 0, 0, "", List(), Phase.RoundWon, None, 0, List())

      (storage.load _).expects().returning(Success(snapshot))
      (startGame.restore _).expects(snapshot).returning(Success(restoredGame))

      val controller = new Controller(startGame, storage, state)

      controller.currentGame shouldBe restoredGame
      controller.currentState.phase() shouldBe Phase.RoundWon
    }

    "use the start game if restoring the saved game fails" in {
      val startGame = mock[GameInterface]
      val storage = mock[GameStorageInterface]
      val state = mock[GameStateInterface]
      val snapshot = GameSnapshot("Small", 0, 100, 3, 1, 8, 1, 4, 4, 0, 0, 0, "", List(), Phase.RoundWon, None, 0, List())

      (storage.load _).expects().returning(Success(snapshot))
      (startGame.restore _).expects(snapshot).returning(Failure(new Exception("broken")))

      val controller = new Controller(startGame, storage, state)

      controller.currentGame shouldBe startGame
      controller.currentState shouldBe state
    }

    "apply the new game and state returned by the state" in {
      val game = mock[GameInterface]
      val newGame = mock[GameInterface]
      val storage = mock[GameStorageInterface]
      val state = mock[GameStateInterface]
      val newState = mock[GameStateInterface]

      (storage.load _).expects().returning(Failure(new Exception("none")))
      val controller = new Controller(game, storage, state)
      allowSave(storage, Seq(game, newGame), Seq(state, newState))

      (state.handle _).expects(Action.Select(List(0)), game).returning(Success((newGame, newState)))


      controller.handle(Action.Select(List(0)))

      controller.currentGame shouldBe newGame
      controller.currentState shouldBe newState
      controller.lastError shouldBe None
    }

    "store a RoundError from the state in lastError" in {
      val game = mock[GameInterface]
      val storage = mock[GameStorageInterface]
      val state = mock[GameStateInterface]

      (storage.load _).expects().returning(Failure(new Exception("none")))
      val controller = new Controller(game, storage, state)
      allowSave(storage, Seq(game), Seq(state))

      (state.handle _).expects(Action.Select(List(0)), game).returning(Failure(RoundError.NoCardsSelected))


      controller.handle(Action.Select(List(0)))

      controller.currentGame shouldBe game
      controller.currentState shouldBe state
      controller.lastError shouldBe Some(RoundError.NoCardsSelected)
    }

    "rethrow errors that are not a RoundError" in {
      val game = mock[GameInterface]
      val storage = mock[GameStorageInterface]
      val state = mock[GameStateInterface]

      (storage.load _).expects().returning(Failure(new Exception("none")))
      val controller = new Controller(game, storage, state)

      (state.handle _).expects(Action.Select(List(0)), game).returning(Failure(new RuntimeException("boom")))

      assertThrows[RuntimeException] {
        controller.handle(Action.Select(List(0)))
      }
    }

    "undo and redo a Discard" in {
      val game = mock[GameInterface]
      val newGame = mock[GameInterface]
      val storage = mock[GameStorageInterface]
      val state = mock[GameStateInterface]
      val newState = mock[GameStateInterface]

      (storage.load _).expects().returning(Failure(new Exception("none")))
      val controller = new Controller(game, storage, state)
      allowSave(storage, Seq(game, newGame), Seq(state, newState))

      (state.handle _).expects(Action.Discard, game)
        .returning(Success((newGame, newState)))

      controller.handle(Action.Discard)
      controller.currentGame shouldBe newGame
      controller.currentState shouldBe newState

      controller.handle(Action.Undo)
      controller.currentGame shouldBe game
      controller.currentState shouldBe state

      controller.handle(Action.Redo)
      controller.currentGame shouldBe newGame
      controller.currentState shouldBe newState
    }

    "notify observers after handle" in {
      val game = mock[GameInterface]
      val storage = mock[GameStorageInterface]
      val state = mock[GameStateInterface]
      val observer = mock[Observer]

      (storage.load _).expects().returning(Failure(new Exception("none")))
      val controller = new Controller(game, storage, state)
      allowSave(storage, Seq(game), Seq(state))

      controller.add(observer)

      (state.handle _).expects(Action.Select(List(0)), game)
        .returning(Success((game, state)))
      (observer.update _).expects().once()

      controller.handle(Action.Select(List(0)))
    }

    "save the current game on exit" in {
      val game = GameInterface(HandEvaluatorInterface())
      val storage = mock[GameStorageInterface]
      val state = GameStateInterface()

      (storage.load _).expects().returning(Failure(new Exception("none")))
      val controller = new Controller(game, storage, state)

      (storage.save _).expects(controller.gameSnapshot()).returning(Success(()))

      controller.exit(true)
    }

    "call exit (false) when Action.Exit is handled" in {
      val game = mock[GameInterface]
      val storage = mock[GameStorageInterface]
      val state = mock[GameStateInterface]

      (storage.load _).expects().returning(Failure(new Exception("none")))

      val exitCalls = scala.collection.mutable.ListBuffer.empty[Boolean]
      val controller = new Controller(game, storage, state) {
        override def exit(fake: Boolean): Unit = {
          exitCalls += fake
          ()
        }
      }

      allowSave(storage, Seq(game), Seq(state))

      controller.handle(Action.Exit)

      exitCalls.toList shouldBe List(false)
    }

    "clear the undo history on Restart" in {
      val game = mock[GameInterface]
      val newGame = mock[GameInterface]
      val freshGame = mock[GameInterface]
      val storage = mock[GameStorageInterface]
      val state = mock[GameStateInterface]
      val newState = mock[GameStateInterface]
      val freshState = mock[GameStateInterface]

      (storage.load _).expects().returning(Failure(new Exception("none")))
      val controller = new Controller(game, storage, state)
      allowSave(storage, Seq(game, newGame, freshGame), Seq(state, newState, freshState))

      (state.handle _).expects(Action.Discard, game)
        .returning(Success((newGame, newState)))
      (newState.handle _).expects(Action.Restart, newGame)
        .returning(Success((freshGame, freshState)))

      controller.handle(Action.Discard)
      controller.handle(Action.Restart)
      controller.handle(Action.Undo)

      controller.currentGame shouldBe freshGame
      controller.currentState shouldBe freshState
    }

    "store a RoundError from a Play and keep game and state" in {
      val game = mock[GameInterface]
      val storage = mock[GameStorageInterface]
      val state = mock[GameStateInterface]

      (storage.load _).expects().returning(Failure(new Exception("none")))
      val controller = new Controller(game, storage, state)
      allowSave(storage, Seq(game), Seq(state))

      (state.handle _).expects(Action.Play, game)
        .returning(Failure(RoundError.NoCardsSelected))

      controller.handle(Action.Play)

      controller.currentGame shouldBe game
      controller.currentState shouldBe state
      controller.lastError shouldBe Some(RoundError.NoCardsSelected)
    }

    "save the game after handling an action" in {
      val game = mock[GameInterface]
      val storage = mock[GameStorageInterface]
      val state = mock[GameStateInterface]

      (storage.load _).expects().returning(Failure(new Exception("none")))
      val controller = new Controller(game, storage, state)

      allowSnapshot(Seq(game), Seq(state))
      (state.handle _).expects(Action.Select(List(0)), game).returning(Success((game, state)))
      (storage.save _).expects(*).returning(Success(())).once()

      controller.handle(Action.Select(List(0)))
    }

    "build a GameSnapshot from the current game" in {
      val game = mock[GameInterface]
      val hand = mock[PokerHandsInterface]
      val storage = mock[GameStorageInterface]
      val state = mock[GameStateInterface]

      (storage.load _).expects().returning(Failure(new Exception("none")))
      (state.phase _).expects().returning(Phase.Playing).anyNumberOfTimes()

      (game.blindType _).expects().returning(BlindType.Small).anyNumberOfTimes()
      (game.score _).expects().returning(50).anyNumberOfTimes()
      (game.goal _).expects().returning(100).anyNumberOfTimes()
      (game.reward _).expects().returning(3).anyNumberOfTimes()
      (game.blindAnte _).expects().returning(1).anyNumberOfTimes()
      (game.maxAnte _).expects().returning(8).anyNumberOfTimes()
      (game.roundCounter _).expects().returning(2).anyNumberOfTimes()
      (game.remainingPlays _).expects().returning(4).anyNumberOfTimes()
      (game.remainingDiscards _).expects().returning(3).anyNumberOfTimes()
      (game.money _).expects().returning(7).anyNumberOfTimes()
      (game.selected _).expects().returning(List(0)).anyNumberOfTimes()
      (game.handCards _).expects()
        .returning(List(Card(CardSymbol.SPADES, CardRank.ACE))).anyNumberOfTimes()
      (game.cardAvailable _).expects().returning(List()).anyNumberOfTimes()
      (game.currentHand _).expects().returning(hand).anyNumberOfTimes()

      (hand.hand _).expects().returning(PokerHandTypes.THREE_OF_A_KIND).anyNumberOfTimes()
      (hand.chips _).expects().returning(30).anyNumberOfTimes()
      (hand.mult _).expects().returning(3).anyNumberOfTimes()
      (hand.chipsTotal _).expects().returning(41).anyNumberOfTimes()

      val snap = new Controller(game, storage, state).gameSnapshot()

      snap.blindName shouldBe "Small"
      snap.score shouldBe 50
      snap.goal shouldBe 100
      snap.money shouldBe 7
      snap.chips shouldBe 30
      snap.multiplier shouldBe 3
      snap.chipsTotal shouldBe 41
      snap.handName shouldBe "Three Of A Kind"
      snap.phase shouldBe Phase.Playing
      snap.lastError shouldBe None
      snap.handcards shouldBe List(
        CardSnapshot(true, "ACE", CardColor.BLACK, CardSymbol.SPADES))
    }

    "return an empty hand name for EMPTY" in {
      val game = mock[GameInterface]
      val hand = mock[PokerHandsInterface]
      val storage = mock[GameStorageInterface]
      val state = mock[GameStateInterface]

      (storage.load _).expects().returning(Failure(new Exception("none")))
      val controller = new Controller(game, storage, state)

      (game.currentHand _).expects().returning(hand).once()
      (hand.hand _).expects().returning(PokerHandTypes.EMPTY).once()

      controller.createHandName() shouldBe ""
    }
  }
}