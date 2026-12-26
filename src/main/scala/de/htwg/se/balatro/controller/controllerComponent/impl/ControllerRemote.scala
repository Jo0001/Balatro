package de.htwg.se.balatro.controller.controllerComponent.impl

import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.controller.storageComponent.GameStorageInterface
import de.htwg.se.balatro.util.*
import play.api.libs.json.Json

import java.net.URI
import java.net.http.{HttpClient, WebSocket}
import java.time.Duration
import java.util.concurrent.{CompletionStage, TimeUnit, TimeoutException}
import scala.concurrent.duration.*
import scala.concurrent.{Await, Promise}
import scala.util.{Failure, Success, Try}


class ControllerRemote(url: String, gameStorage: GameStorageInterface = GameStorageInterface.memory()) extends Observable with ControllerInterface {
  private val firstSnapshot = Promise[GameSnapshot]()
  @volatile private var latest: Option[GameSnapshot] = None // @volatile= visible in all threads
  @volatile private var closedByUs = false

  private val socket: WebSocket = connect()

  // the master sends the state right after connecting, the views need it at startup
  latest = Some(
    try Await.result(firstSnapshot.future, 5.seconds)
    catch {
      case _: TimeoutException => throw new IllegalStateException(s"The master at $url sent no game state")
    })

  def gameSnapshot(): GameSnapshot = latest.get

  def handle(action: Action): Unit = {
    action match {
      case Action.Exit =>
        // only leave, the master keeps running and does the saving
        closedByUs = true
        socket.sendClose(WebSocket.NORMAL_CLOSURE, "bye")
        Exit.exit()
      case Action.UnknownCommand => // nothing to send
      case other =>
        // no notifyObservers here: the master answers with a new snapshot, and that updates the views.
        // the JDK allows only one send at a time, so wait until the last one is done
        synchronized {
          socket.sendText(Json.toJson(other).toString, true).join()
        }
    }
  }

  private def connect(): WebSocket = {
    val listener = new WebSocket.Listener {
      // a text message can arrive in several parts, only the last one has last == true
      private val buffer = new StringBuilder

      override def onOpen(ws: WebSocket): Unit = ws.request(1)

      override def onText(ws: WebSocket, data: CharSequence, last: Boolean): CompletionStage[?] = {
        buffer.append(data)
        if (last) {
          val text = buffer.toString
          buffer.clear()
          receive(text)
        }
        ws.request(1)
        null
      }

      override def onClose(ws: WebSocket, statusCode: Int, reason: String): CompletionStage[?] = {
        connectionLost(s"closed by the master ($statusCode)")
        null
      }

      override def onError(ws: WebSocket, error: Throwable): Unit =
        connectionLost(String.valueOf(error.getMessage))
    }

    try {
      HttpClient.newHttpClient().newWebSocketBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .buildAsync(URI.create(url), listener)
        .get(5, TimeUnit.SECONDS)
    } catch {
      case e: Exception => throw new IllegalStateException(s"Cannot reach the master at $url: ${e.getMessage}", e)
    }
  }

  // runs in the thread of the network connection
  private def receive(text: String): Unit =
    Try(Json.parse(text).as[GameSnapshot]) match {
      case Success(snapshot) =>
        latest = Some(snapshot)
        firstSnapshot.trySuccess(snapshot)
        notifyObservers()
        gameStorage.save(gameSnapshot())
      case Failure(e) =>
        System.err.println(s"[Remote] Could not read the game state: ${e.getMessage}")
    }

  private def connectionLost(reason: String): Unit =
    if (!closedByUs) {
      System.err.println(s"[Remote] Connection to the master lost: $reason")
      Exit.exit()
    }
}