package de.htwg.se.balatro.controller.storageComponent.memoryStorageImpl

import de.htwg.se.balatro.controller.storageComponent.GameStorageStrategyInterface
import de.htwg.se.balatro.controller.storageComponent.impl.FileGameStorageStrategy
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class GameStorageStrategyInterfaceSpec extends AnyWordSpec with Matchers{

  "The GameStorageStrategyInterface factory" should {
    "create a working GameStorageStrategy" in {
      GameStorageStrategyInterface() shouldBe a[FileGameStorageStrategy]
    }
  }

}
