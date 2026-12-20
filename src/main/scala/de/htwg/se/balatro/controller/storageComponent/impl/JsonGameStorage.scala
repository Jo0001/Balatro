package de.htwg.se.balatro.controller.storageComponent.impl

import de.htwg.se.balatro.controller.storageComponent.GameStorageInterface
import de.htwg.se.balatro.util.GameSnapshot
import play.api.libs.json.Json

import java.io.{File, PrintWriter}
import scala.io.Source
import scala.util.Try

class JsonGameStorage(path: String = "savegame.json") extends GameStorageInterface {
  def save(game: GameSnapshot): Try[Unit] = Try {
    val gameSnapshotJSON = Json.toJson(game)
    val pw = new PrintWriter(new File(path))
    pw.write(Json.prettyPrint(gameSnapshotJSON))
    pw.close()
  }

  def load(): Try[GameSnapshot] = Try {
    Json.parse(Source.fromFile(path).getLines().mkString).as[GameSnapshot]
  }

}
