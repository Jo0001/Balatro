package de.htwg.se.balatro.controller

import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.controller.stateComponent.stateImpl.PlayingState
import de.htwg.se.balatro.controller.storageComponent.GameStorageStrategyInterface
import de.htwg.se.balatro.controller.storageComponent.memoryStorageImpl.MemoryGameStorageStrategy
import de.htwg.se.balatro.model.Game
import de.htwg.se.balatro.util.*

import scala.util.{Failure, Success}

class Controller(startGame: Game = Game.start(), gameStorage: GameStorageStrategyInterface = new MemoryGameStorageStrategy()) extends Observable {
  var currentGame: Game = gameStorage.load().getOrElse(startGame)
  var currentState: GameStateInterface = PlayingState()
  var lastError: Option[RoundError] = None
  private val undoManager = UndoManager()

  def gameSnapshot: GameSnapshot = GameSnapshot(
    blindName = currentGame.currentRound.blind.blindType.toString,
    score = currentGame.currentRound.score,
    goal = currentGame.currentRound.blind.goal,
    reward = currentGame.currentRound.blind.reward,
    ante = currentGame.currentRound.blind.ante,
    maxAnte = currentGame.ante,
    roundCounter = currentGame.roundCounter,
    hands = currentGame.currentRound.remainingPlays,
    discards = currentGame.currentRound.remainingDiscards,
    chips = currentGame.currentRound.currentHand().chips,
    multiplier = currentGame.currentRound.currentHand().mult,
    chipsTotal = currentGame.currentRound.currentHand().chipsTotal,
    handName = createHandName(),
    handcards = createHandCards(),
    phase = currentState.phase,
    lastError = lastError,
    money = currentGame.player.money,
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
    currentGame.currentRound.handcards.zipWithIndex.map { (card, index) =>
      CardSnapshot(selected = currentGame.currentRound.selected.contains(index), rank = card.rank.toString, symbol = card.symbol, color = card.color)
    }
  }

  def createHandName(): String = {
    val hand = currentGame.currentRound.currentHand().hand.toString
    if (hand == "EMPTY") "" else hand.toLowerCase.split("_").map(_.capitalize).mkString(" ")
  }

  def exit(fake: Boolean): Unit = {
    gameStorage.save(currentGame)
    Exit.exit(fake)
  }

}