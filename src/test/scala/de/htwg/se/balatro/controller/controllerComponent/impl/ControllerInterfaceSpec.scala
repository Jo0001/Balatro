package de.htwg.se.balatro.controller.controllerComponent.impl

import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.controller.storageComponent.impl.MemoryGameStorage
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.model.handComponent.HandEvaluatorInterface
import de.htwg.se.balatro.util.Phase
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import java.net.ServerSocket

class ControllerInterfaceSpec extends AnyWordSpec with Matchers {

  "The ControllerInterface factory" should {
    "create a working controller" in {
      val controller = ControllerInterface(
        GameInterface(HandEvaluatorInterface()),
        new MemoryGameStorage(),
        GameStateInterface())
      controller.gameSnapshot().phase shouldBe Phase.Playing
    }

    "fail with a clear message if the master cannot be reached" in {
      val socket = new ServerSocket(0) // 0 = OS tells the free port
      val port = socket.getLocalPort
      socket.close()

      val error = intercept[IllegalStateException] {
        ControllerInterface.remote(s"ws://localhost:$port/ws")
      }
      error.getMessage should include("Cannot reach the master")
    }
  }
}