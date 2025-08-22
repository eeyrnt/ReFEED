package view

import scalafx.scene.layout.VBox
import scalafx.scene.control.Label
import controller.*
import model.*
import java.time.LocalDate

final case class DashboardView(root: scalafx.scene.layout.BorderPane, ctl: IntakeController):
  private val user = Users.defaultUser(ctl.currentStore)
  private val today = LocalDate.now()
  private val total = ctl.dailyTotal(user, today)
  private val advice = ctl.advise(total)
  private val history = ctl.history(user)
  private val historyLines = history.map{ case (d, c) => s"${d.toString}  ${c} kcal"}.mkString("\n")

  val view = new VBox:
    spacing = 10
    styleClass += "card"
    children = Seq(
      new Label("Daily Dashboard") { styleClass += "heading" },
      new Label(s"Today total: ${total} kcal"),
      new Label(s"Advice: ${advice}") { styleClass += "subtitle" },
      new Label("Previous days:"),
      new Label(historyLines)
    )