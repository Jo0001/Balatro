package de.htwg.se.balatro.controller.storageComponent.memoryStorageImpl

import de.htwg.se.balatro.controller.storageComponent.GameStorageStrategyInterface
import de.htwg.se.balatro.model.Game

import scala.util.{Failure, Success, Try}

class MemoryGameStorageStrategy(initial: Option[Game] = None) extends GameStorageStrategyInterface {
  private var stored: Option[Game] = initial
  def save(game: Game): Try[Unit] = { stored = Some(game); Success(()) }
  def load(): Try[Game] = stored.map(Success(_)).getOrElse(Failure(new NoSuchElementException("no gamestate")))
}