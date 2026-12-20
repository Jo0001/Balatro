package de.htwg.se.balatro.controller.storageComponent.impl

import de.htwg.se.balatro.controller.storageComponent.GameStorageInterface
import de.htwg.se.balatro.controller.storageComponent.impl.FileGameStorage
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class GameStorageStrategyInterfaceSpec extends AnyWordSpec with Matchers{

  "The GameStorageInterface factory" should {
    "create a file storage" in {
      GameStorageInterface.serialFile() shouldBe a[FileGameStorage]
    }

    "create a memory storage" in {
      GameStorageInterface.memory() shouldBe a[MemoryGameStorage]
    }
  }

}
