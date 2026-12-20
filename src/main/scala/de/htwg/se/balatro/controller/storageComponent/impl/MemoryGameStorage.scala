package de.htwg.se.balatro.controller.storageComponent.impl

import de.htwg.se.balatro.controller.storageComponent.GameStorageInterface
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.util.GameSnapshot

import scala.util.{Failure, Success, Try}

class MemoryGameStorage(initial: Option[GameSnapshot] = None) extends GameStorageInterface {
  private var stored: Option[GameSnapshot] = initial
  def save(game: GameSnapshot): Try[Unit] = { stored = Some(game); Success(()) }
  def load(): Try[GameSnapshot] = stored.map(Success(_)).getOrElse(Failure(new NoSuchElementException("no gamestate")))
}