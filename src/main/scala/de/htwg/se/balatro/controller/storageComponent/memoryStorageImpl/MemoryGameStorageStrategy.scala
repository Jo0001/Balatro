package de.htwg.se.balatro.controller.storageComponent.memoryStorageImpl

import de.htwg.se.balatro.controller.storageComponent.GameStorageStrategyInterface
import de.htwg.se.balatro.model.gameComponent.GameInterface

import scala.util.{Failure, Success, Try}

class MemoryGameStorageStrategy(initial: Option[GameInterface] = None) extends GameStorageStrategyInterface {
  private var stored: Option[GameInterface] = initial
  def save(game: GameInterface): Try[Unit] = { stored = Some(game); Success(()) }
  def load(): Try[GameInterface] = stored.map(Success(_)).getOrElse(Failure(new NoSuchElementException("no gamestate")))
}