package view

import scalafx.scene.layout.VBox
import scalafx.scene.control.Label
import controller.*

final case class AnalyticsView(root: scalafx.scene.layout.BorderPane, ctl: AnalyticsController):
  private val units = ctl.totalWastagePreventedUnits()

  val view = new VBox:
    spacing = 10
    styleClass += "card"
    children = Seq(
      new Label("Impact, wastage prevented") { styleClass += "heading" },
      new Label(s"Food units diverted from waste: ${units}")
    )