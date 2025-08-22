package view

import scalafx.scene.layout.{BorderPane, VBox, HBox}
import scalafx.scene.control.{Label, Button, ListView}
import scalafx.collections.ObservableBuffer
import scalafx.geometry.Insets
import controller.*
import model.*

final case class MarketplaceView(root: BorderPane, ctl: MarketplaceController):
  private val user = Users.defaultUser(ctl.currentStore)
  private val list = new ListView[String]()

  private def toLine(l: Listing, r: Restaurant): String =
    val disc = f"${l.discountedPrice}%.2f"
    val orig = f"${l.originalPrice}%.2f"
    val rate = f"${Listings.discountRate(l) * 100}%.0f%%"
    s"${l.title} [${r.name}]  RM$disc (was RM$orig, save $rate)  ${l.nutrition.calories} kcal"

  private def reload(): Unit =
    val data = ctl.allListings().map { case (l, r) => toLine(l, r) }
    list.items = ObservableBuffer.from(data)

  reload()

  val view: VBox = new VBox:
    spacing = 10
    padding = Insets(16)
    styleClass += "card"
    children = Seq(
      new Label("Marketplace, end of day deals") { styleClass += "heading" },
      list,
      new HBox:
        spacing = 8
        children = Seq(
          new Button("Refresh") { onAction = _ => reload() },
          new Button("Buy Selected, pay at restaurant"):
            onAction = _ =>
              val idx = list.getSelectionModel.getSelectedIndex
              if idx >= 0 then
                val tuple = ctl.allListings()(idx)
                val listing = tuple._1
                val p = ctl.purchase(user, listing)
                val msg = s"Recorded purchase, spent RM${p.spent}, saved RM${p.saved}"
                root.center = new VBox:
                  spacing = 10
                  padding = Insets(16)
                  styleClass += "card"
                  children = Seq(new Label(msg), new Button("Back") { onAction = _ => root.center = view })
        )
    )