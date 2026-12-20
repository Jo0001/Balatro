package de.htwg.se.balatro

import com.google.inject.{AbstractModule, Provides, Singleton}
import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.controller.storageComponent.GameStorageInterface
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.model.handComponent.HandEvaluatorInterface
import de.htwg.se.balatro.view.webServerComponent.WebServerInterface
import net.codingwell.scalaguice.ScalaModule

class BalatroModulServer(storage: GameStorageInterface = GameStorageInterface.jsonFile()) extends AbstractModule with ScalaModule {
  override def configure(): Unit = {
    bind(classOf[GameStorageInterface]).toInstance(storage)
    bind(classOf[GameInterface]).toInstance(GameInterface(HandEvaluatorInterface()))
    bind(classOf[GameStateInterface]).toInstance(GameStateInterface())
  }

  @Provides
  @Singleton
  def provideController(game: GameInterface,
                        storage: GameStorageInterface,
                        state: GameStateInterface): ControllerInterface = {
    ControllerInterface(game, storage, state)
  }

  @Provides
  def provideWebServer(controller: ControllerInterface): WebServerInterface =
    WebServerInterface(controller)
}

