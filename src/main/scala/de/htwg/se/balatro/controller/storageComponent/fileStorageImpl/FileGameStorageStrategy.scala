package de.htwg.se.balatro.controller.storageComponent.fileStorageImpl

import de.htwg.se.balatro.controller.storageComponent.GameStorageStrategyInterface
import de.htwg.se.balatro.model.gameComponent.GameInterface

import java.io.{FileInputStream, FileOutputStream, ObjectInputStream, ObjectOutputStream}
import scala.util.{Try, Using}

class FileGameStorageStrategy(path: String = "savegame.ser") extends GameStorageStrategyInterface {
  def save(game: GameInterface): Try[Unit] =
    Using(new ObjectOutputStream(new FileOutputStream(path))) { oos =>
      oos.writeObject(game)
    }

  def load(): Try[GameInterface] =
    Using(new ObjectInputStream(new FileInputStream(path))) { ois =>
      ois.readObject().asInstanceOf[GameInterface]
    }
}