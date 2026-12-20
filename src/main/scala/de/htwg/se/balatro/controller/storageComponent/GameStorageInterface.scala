package de.htwg.se.balatro.controller.storageComponent

import de.htwg.se.balatro.controller.storageComponent.impl.{JsonGameStorage, MemoryGameStorage}
import de.htwg.se.balatro.util.GameSnapshot

import scala.util.Try

trait GameStorageInterface {
  def save(game: GameSnapshot): Try[Unit]

  def load(): Try[GameSnapshot]
}

object GameStorageInterface {
  def serialFile(): GameStorageInterface = new impl.FileGameStorage()

  def jsonFile(): GameStorageInterface = new JsonGameStorage()

  def memory(): GameStorageInterface = new impl.MemoryGameStorage()
}
