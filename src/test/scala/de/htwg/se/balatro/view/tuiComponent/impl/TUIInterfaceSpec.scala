package de.htwg.se.balatro.view.tuiComponent.impl

import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.view.tuiComponent.TUIInterface
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class TUIInterfaceSpec extends AnyWordSpec with Matchers with MockFactory {

  "The TUIInterface factory" should {
    "create a TUI" in {
      TUIInterface(stub[ControllerInterface]) shouldBe a[TUI]
    }
  }
}
