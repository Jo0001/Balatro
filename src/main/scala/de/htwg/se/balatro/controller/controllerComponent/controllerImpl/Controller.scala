package de.htwg.se.balatro.controller.controllerComponent.controllerImpl

import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.controller.stateComponent.stateImpl.PlayingState
import de.htwg.se.balatro.controller.storageComponent.GameStorageStrategyInterface
import de.htwg.se.balatro.controller.storageComponent.memoryStorageImpl.MemoryGameStorageStrategy
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.util.*

import scala.util.{Failure, Success}

class Controller(startGame: GameInterface, gameStorage: GameStorageStrategyInterface = new MemoryGameStorageStrategy()) extends Observable with ControllerInterface{
  var currentGame: GameInterface = gameStorage.load().getOrElse(startGame)
  var currentState: GameStateInterface = PlayingState()
  var lastError: Option[RoundError] = None
  private val undoManager = UndoManager()

  def gameSnapshot: GameSnapshot = GameSnapshot(
    blindName = currentGame.blindType.toString,
    score = currentGame.score,
    goal = currentGame.goal,
    reward = currentGame.reward,
    ante = currentGame.blindAnte,
    maxAnte = currentGame.maxAnte,
    roundCounter = currentGame.roundCounter,
    hands = currentGame.remainingPlays,
    discards = currentGame.remainingDiscards,
    chips = currentGame.currentHand.chips,
    multiplier = currentGame.currentHand.mult,
    chipsTotal = currentGame.currentHand.chipsTotal,
    handName = createHandName(),
    handcards = createHandCards(),
    phase = currentState.phase,
    lastError = lastError,
    money = currentGame.money,
    deckView = currentGame.cardAvailable(),
  )

  def handle(action: Action): Unit = {
    action match {
      case Action.Undo =>
        undoManager.undoStep()
      case Action.Redo =>
        undoManager.redoStep()
      case Action.Select(_) | Action.ViewDeck | Action.Back | Action.SortRank | Action.SortSuit =>
        applyDirectly(action)
      case Action.Restart =>
        applyDirectly(action)
        undoManager.clear()
      case Action.Exit =>
        exit(false)
      case _ =>
        undoManager.doStep(new HandleCommand(this, action))
    }
    notifyObservers()
  }

  private def applyDirectly(action: Action): Unit = {
    currentState.handle(action, currentGame) match {
      case Success((game, state)) =>
        currentGame = game
        currentState = state
        lastError = None
      case Failure(error: RoundError) =>
        lastError = Some(error)
      case Failure(other) =>
        throw other
    }
  }

  def createHandCards(): List[CardSnapshot] = {
    currentGame.handCards.zipWithIndex.map { (card, index) =>
      CardSnapshot(selected = currentGame.selected.contains(index), rank = card.rank.toString, symbol = card.symbol, color = card.color)
    }
  }

  def createHandName(): String = {
    val hand = currentGame.currentHand.hand.toString
    if (hand == "EMPTY") "" else hand.toLowerCase.split("_").map(_.capitalize).mkString(" ")
  }

  def exit(fake: Boolean): Unit = {
    gameStorage.save(currentGame)
    Exit.exit(fake)
  }

}