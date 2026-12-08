package de.htwg.se.balatro.controller.controllerComponent.controllerImpl

import de.htwg.se.balatro.controller.controllerComponent.controllerImpl.Controller
import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.util.*

import scala.compiletime.uninitialized
import scala.util.{Failure, Success}

class HandleCommand(controller: Controller, action: Action) extends Command {
  private var before: (GameInterface, GameStateInterface) = uninitialized
  private var after: (GameInterface, GameStateInterface) = uninitialized
  //auch nicht ohne var möglich sonst kennen undoStep und redoStep keine Neureungen

  override def doStep(): Unit = {
    before = (controller.currentGame, controller.currentState)
    controller.currentState.handle(action, controller.currentGame) match {
      case Success(result) =>
        after = result
        setHelper(after)
      case Failure(error: RoundError) =>
        after = before
        controller.lastError = Some(error)
      case Failure(other) =>
        throw other
    }
  }

  override def undoStep(): Unit = setHelper(before)

  override def redoStep(): Unit = setHelper(after)

  def setHelper(s: (GameInterface, GameStateInterface)): Unit = {
    controller.currentGame = s._1
    controller.currentState = s._2
  }
}