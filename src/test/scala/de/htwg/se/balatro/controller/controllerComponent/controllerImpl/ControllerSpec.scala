package de.htwg.se.balatro.controller.controllerComponent.controllerImpl

import de.htwg.se.balatro.controller.controllerComponent.controllerImpl.Controller
import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.model.*
import de.htwg.se.balatro.model.cardComponent.{Card, CardRank}
import de.htwg.se.balatro.model.gameComponent.BlindType
import de.htwg.se.balatro.model.gameComponent.gameImpl.{Blind, Game, Round}
import de.htwg.se.balatro.util.*
import de.htwg.se.balatro.util.Action.*
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import scala.util.{Failure, Random, Try}

class ControllerSpec extends AnyWordSpec with Matchers {

  private def freshController(): Controller =
    new Controller(Game.start(new Random(42)))

  "Controller" should {

    "save the handed over game" in {
      val game = Game.start(new Random(42))

      val controller = new Controller(game)

      controller.currentGame shouldBe game
    }

    "select and deselect cards with select()" in {
      val controller = freshController()

      controller.handle(Select(List(0, 2)))

      controller.currentGame.selected.toSet shouldBe
        Set(0, 2)

      controller.handle(Select(List(0)))

      controller.currentGame.selected.toSet shouldBe
        Set(2)
    }

    "discard selected cards with discard()" in {
      val controller = freshController()
      controller.handle(Select(List(0, 2)))
      val before = controller.currentGame

      controller.handle(Discard)

      val after = controller.currentGame

      after.remainingDiscards shouldBe (before.discardCounter + 1)
      after.selected shouldBe empty
      after.handcards.size shouldBe before.handcards.size
      after.score shouldBe before.score
      after.handCounter shouldBe before.handCounter
    }

    "play selected cards with play()" in {
      val controller = freshController()
      controller.handle(Select(List(0, 2)))
      val before = controller.currentGame.currentRound
      val handScore = before.currentHand().scoreTotal

      controller.handle(Play)

      val after = controller.currentGame.currentRound

      after.handCounter shouldBe (before.handCounter + 1)
      after.score shouldBe (before.score + handScore)
      after.selected shouldBe empty
      after.discardCounter shouldBe before.discardCounter
    }

    "leave the game in its current state when UnknownCommand is called" in {
      val controller = freshController()
      val before = controller.currentGame
      controller.handle(UnknownCommand)
      controller.currentGame shouldBe before
    }

    "Inform Observer one time everytime something changes" in {
      val actions: List[Action] =
        List(Select(List(0, 2)), Discard, Play,
          UnknownCommand)

      actions.foreach { action =>
        val controller = freshController()
        var updates = 0
        var observedGame: Option[Game] = None

        val observer = new Observer {
          override def update(): Unit = {
            updates += 1
            observedGame = Some(controller.currentGame)
          }
        }

        controller.add(observer)
        controller.handle(action)

        updates shouldBe 1
        observedGame shouldBe Some(controller.currentGame)
      }
    }

    "transfer data into Snapshot" in {
      val controller = freshController()
      val initial = controller.currentGame

      controller.currentGame = initial.copy(
        roundCounter = 3,
        currentRound = initial.currentRound.copy(
          score = 120,
          handCounter = 2,
          discardCounter = 1
        )
      )

      val snapshot = controller.gameSnapshot
      val game = controller.currentGame
      val round = game.currentRound

      snapshot.score shouldBe round.score
      snapshot.roundCounter shouldBe game.roundCounter
      snapshot.hands shouldBe round.remainingPlays
      snapshot.discards shouldBe round.remainingDiscards

      snapshot.blindName shouldBe round.blind.blindType.toString
      snapshot.goal shouldBe round.blind.goal
      snapshot.reward shouldBe round.blind.reward
      snapshot.ante shouldBe round.blind.ante
      snapshot.maxAnte shouldBe game.ante

      snapshot.chips shouldBe 0
      snapshot.multiplier shouldBe 0
      snapshot.chipsTotal shouldBe 0
      snapshot.handName shouldBe ""
    }

    "card information and selection transmitted into snapshot" in {
      val controller = freshController()
      controller.handle(Select(List(0, 2)))

      val cards = controller.currentGame.currentRound.handcards
      val expected = cards.zipWithIndex.map { case (card, index) =>
        CardSnapshot(
          selected = Set(0, 2).contains(index),
          rank = card.rank.toString,
          color = card.color,
          symbol = card.symbol
        )
      }

      controller.createHandCards() shouldBe expected
      controller.gameSnapshot.handcards shouldBe expected
    }

    "format a multi-word hand name" in {
      val controller = freshController()
      val game = controller.currentGame

      val cards = List(
        Card(CardSymbol.SPADES, CardRank.KING),
        Card(CardSymbol.HEARTS, CardRank.KING),
        Card(CardSymbol.CLUBS, CardRank.KING)
      )

      controller.currentGame = game.copy(
        currentRound = game.currentRound.copy(handcards = cards, selected = List(0, 1, 2))
      )

      controller.createHandName() shouldBe "Three Of A Kind"
    }

    "update the game and notify observers when a selection changes" in {
      val controller = Controller()
      var updateCount = 0
      controller.add(new Observer {
        override def update(): Unit = updateCount += 1
      })

      controller.handle(Select(List(1)))
      updateCount shouldBe 1
    }

    "undo, redo, restart and provide a snapshot" in {
      val controller = Controller(Game.start(new Random(42)))

      controller.handle(Select(List(0)))
      val before = controller.currentGame

      controller.handle(Discard) // case _ -> doStep
      val after = controller.currentGame
      after should not be before

      controller.handle(Undo) // undoStep
      controller.currentGame shouldBe before

      controller.handle(Redo) // redoStep
      controller.currentGame shouldBe after

      controller.handle(Restart) // applyDirectly + clear

      val snapshot = controller.gameSnapshot // gameSnapshot + createHandCards
      snapshot.phase shouldBe Phase.Playing
      snapshot.handcards.size shouldBe 8
    }
  }

  class FailingState(error: Throwable) extends GameStateInterface {
    def phase: Phase = Phase.Playing

    def handle(action: Action, game: Game): Try[(Game, GameStateInterface)] = Failure(error)
  }

  "Controller error handling" should {

    "store a RoundError in lastError instead of throwing" in {
      val controller = new Controller()
      controller.currentState = FailingState(RoundError.NoCardsSelected)

      controller.handle(Action.Select(List(0)))

      controller.lastError shouldBe Some(RoundError.NoCardsSelected)
    }

    "rethrow unexpected failures that are not a RoundError" in {
      val controller = new Controller()
      val boom = new RuntimeException("unexpected failure")
      controller.currentState = FailingState(boom)

      val thrown = intercept[RuntimeException] {
        controller.handle(Action.Select(List(0)))
      }
      thrown shouldBe boom
    }
  }


  "Controller exit" should {

    "call exit(false) when Action.Exit is handled" in {
      var capturedFake: Option[Boolean] = None

      val controller = new Controller() {
        override def exit(fake: Boolean): Unit = {
          capturedFake = Some(fake)
        }
      }
      controller.handle(Action.Exit)
      capturedFake shouldBe Some(false)
    }

    "exit() not kill the testrun" in {
      val alive = true
      val controller = new Controller()
      controller.exit(true)
      alive shouldBe true
    }
  }

  "A Controller" should {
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

    "reach the GameWon phase after beating the final boss and support undo and restart" in {
      val controller = Controller(winningGame(Blind(BlindType.Boss, 10, 1, 8)))

      controller.handle(Action.Play)
      controller.gameSnapshot.phase shouldBe Phase.GameWon

      controller.handle(Action.Undo)
      controller.gameSnapshot.phase shouldBe Phase.Playing

      controller.handle(Action.Redo)
      controller.handle(Action.Restart)
      controller.gameSnapshot.phase shouldBe Phase.Playing
      controller.gameSnapshot.roundCounter shouldBe 1
    }
  }
}