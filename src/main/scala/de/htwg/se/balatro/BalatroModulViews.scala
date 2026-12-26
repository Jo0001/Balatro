package de.htwg.se.balatro

import com.google.inject.{AbstractModule, Provides}
import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.view.discordPresenceComponent.DiscordPresenceInterface
import de.htwg.se.balatro.view.guiComponent.GUIInterface
import de.htwg.se.balatro.view.tuiComponent.TUIInterface
import de.htwg.se.balatro.view.webServerComponent.WebServerInterface
import net.codingwell.scalaguice.ScalaModule

class BalatroModulViews extends AbstractModule with ScalaModule {

  @Provides
  def provideTUI(controller: ControllerInterface): TUIInterface =
    TUIInterface(controller)

  @Provides
  def provideGUI(controller: ControllerInterface): GUIInterface =
    GUIInterface(controller)

  @Provides
  def provideDiscordPresence(controller: ControllerInterface): DiscordPresenceInterface =
    DiscordPresenceInterface(controller)

  @Provides
  def provideWebServer(controller: ControllerInterface): WebServerInterface =
    WebServerInterface(controller)
}