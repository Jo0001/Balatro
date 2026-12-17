package de.htwg.se.balatro

import com.google.inject.{AbstractModule, Singleton}
import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.controller.controllerComponent.controllerImpl.Controller
import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.controller.storageComponent.GameStorageStrategyInterface
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.model.handComponent.HandEvaluatorInterface
import de.htwg.se.balatro.view.webServerComponent.WebServerInterface
import de.htwg.se.balatro.view.webServerComponent.webServerImpl.WebServer
import net.codingwell.scalaguice.ScalaModule

class BalatroModulServer extends AbstractModule with ScalaModule {
  override def configure(): Unit = {
    bind(classOf[ControllerInterface]).to(classOf[Controller]).in(classOf[Singleton])
    bind(classOf[GameStorageStrategyInterface]).toInstance(GameStorageStrategyInterface())
    bind(classOf[GameInterface]).toInstance(GameInterface(HandEvaluatorInterface()))
    bind(classOf[GameStateInterface]).toInstance(GameStateInterface())
    bind(classOf[WebServerInterface]).to(classOf[WebServer])
  }
}