package de.htwg.se.balatro.controller.storageComponent

import de.htwg.se.balatro.model.gameComponent.GameInterface

import scala.util.Try

trait GameStorageStrategyInterface {
  def save(game: GameInterface): Try[Unit]

  def load(): Try[GameInterface]
}

object GameStorageStrategyInterface {
  def apply(): GameStorageStrategyInterface = new impl.FileGameStorageStrategy()
}
