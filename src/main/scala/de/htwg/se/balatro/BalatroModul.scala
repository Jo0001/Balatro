package de.htwg.se.balatro

import com.google.inject.{AbstractModule, Provides}
import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.controller.storageComponent.GameStorageInterface
import de.htwg.se.balatro.view.discordPresenceComponent.DiscordPresenceInterface
import de.htwg.se.balatro.view.guiComponent.GUIInterface
import de.htwg.se.balatro.view.tuiComponent.TUIInterface
import net.codingwell.scalaguice.ScalaModule

class BalatroModul(storage: GameStorageInterface = GameStorageInterface.jsonFile()) extends AbstractModule with ScalaModule {

  override def configure(): Unit = {
    install(new BalatroModulServer(storage))
  }

  @Provides
  def provideTUI(controller: ControllerInterface): TUIInterface =
    TUIInterface(controller)

  @Provides
  def provideGUI(controller: ControllerInterface): GUIInterface =
    GUIInterface(controller)

  @Provides
  def provideDiscordPresence(controller: ControllerInterface): DiscordPresenceInterface =
    DiscordPresenceInterface(controller)
}