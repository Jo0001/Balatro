package de.htwg.se.balatro.controller.storageComponent.memoryStorageImpl

import de.htwg.se.balatro.controller.storageComponent.impl.MemoryGameStorageStrategy
import de.htwg.se.balatro.model.gameComponent.GameInterface
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import scala.util.{Failure, Success}

class MemoryGameStorageStrategySpec extends AnyWordSpec with Matchers with MockFactory {

  "A MockGameStorageStrategy" when {

    "created without an initial game" should {
      "fail to load with a NoSuchElementException" in {
        val storage = new MemoryGameStorageStrategy()
        val result = storage.load()
        result shouldBe a[Failure[?]]
        result.failed.get shouldBe a[NoSuchElementException]
        result.failed.get.getMessage shouldBe "no gamestate"
      }
    }

    "created with an initial game" should {
      "load that game" in {
        val game = mock[GameInterface]
        val storage = new MemoryGameStorageStrategy(Some(game))
        storage.load() shouldBe Success(game)
      }
    }

    "save is called" should {
      "return Success" in {
        val game = mock[GameInterface]
        val storage = new MemoryGameStorageStrategy()
        storage.save(game) shouldBe Success(())
      }
      "make the game loadable" in {
        val game = mock[GameInterface]
        val storage = new MemoryGameStorageStrategy()
        storage.save(game)
        storage.load() shouldBe Success(game)
      }
      "overwrite a previously stored game" in {
        val game1 = mock[GameInterface]
        val game2 = mock[GameInterface]
        val storage = new MemoryGameStorageStrategy(Some(game1))
        storage.save(game2)
        storage.load() shouldBe Success(game2)
      }
    }
  }
}
