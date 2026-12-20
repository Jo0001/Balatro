package de.htwg.se.balatro.controller.storageComponent.impl

import de.htwg.se.balatro.controller.storageComponent.impl.MemoryGameStorage
import de.htwg.se.balatro.util.{GameSnapshot, Phase}
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import scala.util.{Failure, Success}

class MemoryGameStorageSpec extends AnyWordSpec with Matchers with MockFactory {

  val snapshot = GameSnapshot("Small", 0, 100, 3, 1, 8, 1, 4, 4, 0, 0, 0, "", List(), Phase.Playing, None, 0, List())

  "A MockGameStorageStrategy" when {

    "created without an initial game" should {
      "fail to load with a NoSuchElementException" in {
        val storage = new MemoryGameStorage()
        val result = storage.load()
        result shouldBe a[Failure[?]]
        result.failed.get shouldBe a[NoSuchElementException]
        result.failed.get.getMessage shouldBe "no gamestate"
      }
    }

    "created with an initial game" should {
      "load that game" in {
        val game = snapshot
        val storage = new MemoryGameStorage(Some(game))
        storage.load() shouldBe Success(game)
      }
    }

    "save is called" should {
      "return Success" in {
        val game = snapshot
        val storage = new MemoryGameStorage()
        storage.save(game) shouldBe Success(())
      }
      "make the game loadable" in {
        val game = snapshot
        val storage = new MemoryGameStorage()
        storage.save(game)
        storage.load() shouldBe Success(game)
      }
      "overwrite a previously stored game" in {
        val game1 = snapshot
        val game2 = snapshot.copy(score = 50)
        val storage = new MemoryGameStorage(Some(game1))
        storage.save(game2)
        storage.load() shouldBe Success(game2)
      }
    }
  }
}