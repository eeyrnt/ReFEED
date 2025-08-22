import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.layout.BorderPane
import scalafx.scene.image.Image

import view.*
import controller.*
import model.*

object Main extends JFXApp3:
  override def start(): Unit =
    val store = Store.loadOrInit()
    val marketCtl = MarketplaceController(store)
    val intakeCtl  = IntakeController(store)
    val analyticsCtl = AnalyticsController(store)
    val eduCtl = EducationController()

    // Use a distinct name to avoid clashing with Scene.root
    val appRoot = new BorderPane()
    appRoot.styleClass += "content-area"

    // permanent sidebar
    val sidebar = MainMenu(appRoot, marketCtl, intakeCtl, analyticsCtl, eduCtl)

    // center pages (constructors take only (root, controller))
    val dashboard    = DashboardView(appRoot, intakeCtl)
    val marketplace  = MarketplaceView(appRoot, marketCtl)
    val listingForm  = RestaurantListingForm(appRoot, marketCtl)
    val intakeLog    = IntakeLogView(appRoot, intakeCtl, () => appRoot.center = dashboard.view)
    val analytics    = AnalyticsView(appRoot, analyticsCtl)
    val savings      = SavingsView(appRoot, analyticsCtl)
    val education    = EducationView(appRoot, eduCtl)

    stage = new JFXApp3.PrimaryStage:
      title = "ReFEED"
      icons.add(new Image("https://upload.wikimedia.org/wikipedia/commons/1/12/Leaf_icon_02.svg"))
      scene = new Scene(1200, 800):
        stylesheets.add(getClass.getResource("/styles.css").toExternalForm)
        // assign scene root explicitly
        root = appRoot

    // place sidebar and default center after scene creation
    appRoot.left = sidebar.view
    appRoot.center = dashboard.view

    // wire sidebar to swap center content
    sidebar.bindNavigation(
      onOverview   = () => appRoot.center = dashboard.view,
      onMarketplace= () => appRoot.center = marketplace.view,
      onAddListing = () => appRoot.center = listingForm.view,
      onIntakeLog  = () => appRoot.center = intakeLog.view,
      onAnalytics  = () => appRoot.center = analytics.view,
      onSavings    = () => appRoot.center = savings.view,
      onEducation  = () => appRoot.center = education.view
    )