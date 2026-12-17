package de.htwg.se.balatro.view.guiComponent.impl

import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.view.guiComponent.GUIInterface
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class GUIInterfaceSpec extends AnyWordSpec with Matchers with MockFactory {

  "The GUIInterface factory" should {
    "create a GUI" in {
      GUIInterface(stub[ControllerInterface]) shouldBe a[GUI]
    }
  }
}