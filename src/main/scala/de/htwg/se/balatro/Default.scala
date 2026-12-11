package de.htwg.se.balatro

import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.controller.controllerComponent.controllerImpl.Controller
import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.controller.stateComponent.stateImpl.PlayingState
import de.htwg.se.balatro.controller.storageComponent.GameStorageStrategyInterface
import de.htwg.se.balatro.controller.storageComponent.fileStorageImpl.FileGameStorageStrategy
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.model.gameComponent.gameImpl.Game
import de.htwg.se.balatro.model.handComponent.handImpl.HandEvaluator

object Default {
  given GameStorageStrategyInterface = new FileGameStorageStrategy()
  given GameInterface = Game.start(new HandEvaluator())
  given GameStateInterface = new PlayingState()
  given ControllerInterface = Controller()

}
