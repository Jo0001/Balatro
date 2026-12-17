package de.htwg.se.balatro.controller.storageComponent

import de.htwg.se.balatro.controller.storageComponent.impl.MemoryGameStorageStrategy
import de.htwg.se.balatro.model.gameComponent.GameInterface

import scala.util.Try

trait GameStorageStrategyInterface {
  def save(game: GameInterface): Try[Unit]

  def load(): Try[GameInterface]
}

object GameStorageStrategyInterface {
  def file(): GameStorageStrategyInterface = new impl.FileGameStorageStrategy()
  def memory(): GameStorageStrategyInterface = new impl.MemoryGameStorageStrategy()
}
