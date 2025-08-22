package view

import scalafx.scene.layout.VBox
import scalafx.scene.control.Label
import controller.*

final case class EducationView(root: scalafx.scene.layout.BorderPane, ctl: EducationController):
  private val tips  = ctl.nutrientTips.map{ case (n,t) => s"$n: $t"}.mkString("\n")
  private val susts = ctl.sustainability.map(s => s"• $s").mkString("\n")

  val view = new VBox:
    spacing = 10
    styleClass += "card"
    children = Seq(
      new Label("Nutrition education") { styleClass += "heading" },
      new Label(tips),
      new Label("Sustainable agriculture, how you can help") { styleClass += "heading" },
      new Label(susts)
    )