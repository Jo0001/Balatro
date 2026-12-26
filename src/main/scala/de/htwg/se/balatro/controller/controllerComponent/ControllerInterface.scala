package de.htwg.se.balatro.controller.controllerComponent

import de.htwg.se.balatro.util.{Action, GameSnapshot, Observer}
import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.controller.storageComponent.GameStorageInterface
import de.htwg.se.balatro.model.gameComponent.GameInterface

trait ControllerInterface {
  def handle(action: Action): Unit

  def gameSnapshot(): GameSnapshot

  def add(s: Observer): Unit

  def remove(s: Observer): Unit

  def notifyObservers(): Unit
}

object ControllerInterface {
  def apply(game: GameInterface,
            storage: GameStorageInterface,
            state: GameStateInterface): ControllerInterface =
    new impl.Controller(game, storage, state)

  def remote(url: String, storage: GameStorageInterface = GameStorageInterface.memory()): ControllerInterface =
    new impl.ControllerRemote(url, storage)
}