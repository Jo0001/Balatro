package de.htwg.se.balatro.controller.storageComponent.impl

import de.htwg.se.balatro.controller.storageComponent.GameStorageInterface
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.util.GameSnapshot

import java.io.{FileInputStream, FileOutputStream, ObjectInputStream, ObjectOutputStream}
import scala.util.{Try, Using}

class FileGameStorage(path: String = "savegame.ser") extends GameStorageInterface {
  def save(game: GameSnapshot): Try[Unit] =
    Using(new ObjectOutputStream(new FileOutputStream(path))) { oos =>
      oos.writeObject(game)
    }

  def load(): Try[GameSnapshot] =
    Using(new ObjectInputStream(new FileInputStream(path))) { ois =>
      ois.readObject().asInstanceOf[GameSnapshot]
    }
}