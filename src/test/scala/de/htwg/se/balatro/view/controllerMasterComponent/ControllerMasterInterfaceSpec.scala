package de.htwg.se.balatro.view.controllerMasterComponent

import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.view.controllerMasterComponent.ControllerMasterInterface
import de.htwg.se.balatro.view.controllerMasterComponent.impl.ControllerMaster
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class ControllerMasterInterfaceSpec extends AnyWordSpec with Matchers with MockFactory {

  "The ControllerMasterInterface factory" should {
    "create a ControllerMaster on port 8081 by default" in {
      val master = ControllerMasterInterface(stub[ControllerInterface])
      master shouldBe a[ControllerMaster]
      master.asInstanceOf[ControllerMaster].port shouldBe 8081
    }

    "use the given port" in {
      ControllerMasterInterface(stub[ControllerInterface], 9999).asInstanceOf[ControllerMaster].port shouldBe 9999
    }
  }
}