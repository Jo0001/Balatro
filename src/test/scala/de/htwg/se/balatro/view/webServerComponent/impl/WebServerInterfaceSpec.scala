package de.htwg.se.balatro.view.webServerComponent.impl

import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.view.webServerComponent.WebServerInterface
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class WebServerInterfaceSpec extends AnyWordSpec with Matchers with MockFactory {

  "The WebServerInterface factory" should {
        "create a WebServer" in {
            WebServerInterface(stub[ControllerInterface]) shouldBe a[WebServer]
        }
    }
}
