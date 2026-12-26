package de.htwg.se.balatro

import com.google.inject.{AbstractModule, Provides, Singleton}
import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.controller.storageComponent.GameStorageInterface
import net.codingwell.scalaguice.ScalaModule

class BalatroModulClient(url: String, storage: GameStorageInterface = GameStorageInterface.memory()) extends AbstractModule with ScalaModule {

  override def configure(): Unit = {
    install(new BalatroModulViews)
  }

  @Provides
  @Singleton
  def provideController(): ControllerInterface =
    ControllerInterface.remote(url, storage)
}