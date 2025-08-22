package view

import scalafx.scene.layout.VBox
import scalafx.scene.control.Label
import controller.*
import model.*

final case class SavingsView(root: scalafx.scene.layout.BorderPane, ctl: AnalyticsController):
  private val user = Users.defaultUser(ctl.currentStore)
  private val (saved, spent) = ctl.userSavings(user)
  private val allSaved = ctl.totalMoneySaved()
  private val allSpent = ctl.totalSpent()

  private def fmt(bd: BigDecimal): String = f"${bd.toDouble}%.2f"

  val view = new VBox:
    spacing = 10
    styleClass += "card"
    children = Seq(
      new Label("Your money and food saved") { styleClass += "heading" },
      new Label(s"You saved RM${fmt(saved)}, spent RM${fmt(spent)}"),
      new Label(s"Program total saved RM${fmt(allSaved)}, total spent RM${fmt(allSpent)}")
    )