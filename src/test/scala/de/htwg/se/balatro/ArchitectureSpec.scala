package de.htwg.se.balatro

import arcspec.*
import arcspec.scalatest.ArcSpec
import org.scalatest.wordspec.AnyWordSpec
import java.nio.file.Paths

object BalatroApp:
  given Scope = Scope.fromPaths(
    Paths.get(classOf[BalatroModul].getProtectionDomain.getCodeSource.getLocation.toURI))

import BalatroApp.given

class ArchitectureSpec extends AnyWordSpec, ArcSpec {

  private val model = Layer("Model", pkg"de.htwg.se.balatro.model..")
  private val view = Layer("View", pkg"de.htwg.se.balatro.view..")
  private val controller = Layer("Controller", pkg"de.htwg.se.balatro.controller..")

  "Balatro" should {
    "have a model independent of controller and view" in {
      verify(noClasses.in(pkg"de.htwg.se.balatro.model..") should
        dependOn(packages(pkg"de.htwg.se.balatro.controller..", pkg"de.htwg.se.balatro.view..")))
    }
    "have a controller independent of the view" in {
      verify(noClasses.in(pkg"de.htwg.se.balatro.controller..") should
        dependOn(pkg"de.htwg.se.balatro.view.."))
    }
    "only allow handComponent itself to use its impl" in {
      verify(classes.in(pkg"..handComponent.impl..") should onlyBeDependedOnBy(pkg"..handComponent.."))
    }
    "only allow gameComponent itself to use its impl" in {
      verify(classes.in(pkg"..gameComponent.impl..") should onlyBeDependedOnBy(pkg"..gameComponent.."))
    }
    "only allow stateComponent itself to use its impl" in {
      verify(classes.in(pkg"..stateComponent.impl..") should onlyBeDependedOnBy(pkg"..stateComponent.."))
    }
    "respect the layers" in {
      verify(layered(view, controller, model).consideringOnlyDependenciesInLayers
        .where(view).mayNotBeAccessedByAnyLayer
        .where(controller).mayOnlyBeAccessedBy(view)
        .where(model).mayOnlyBeAccessedBy(controller))
    }
    "have no cycles" in {
      verify(slices.matching(pkg"de.htwg.se.balatro.(*)..") should beFreeOfCycles)
      verify(slices.matching(pkg"de.htwg.se.balatro.*.(*)..") should beFreeOfCycles)
    }

  }
}
