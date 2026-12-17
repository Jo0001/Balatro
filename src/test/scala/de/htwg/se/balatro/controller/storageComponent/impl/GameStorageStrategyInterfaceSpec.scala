package de.htwg.se.balatro.controller.storageComponent.impl

import de.htwg.se.balatro.controller.storageComponent.GameStorageStrategyInterface
import de.htwg.se.balatro.controller.storageComponent.impl.FileGameStorageStrategy
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class GameStorageStrategyInterfaceSpec extends AnyWordSpec with Matchers{

  "The GameStorageStrategyInterface factory" should {
    "create a file storage" in {
      GameStorageStrategyInterface.file() shouldBe a[FileGameStorageStrategy]
    }

    "create a memory storage" in {
      GameStorageStrategyInterface.memory() shouldBe a[MemoryGameStorageStrategy]
    }
  }

}
