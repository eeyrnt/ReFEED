## ReFEED
ReFEED is a food sustainability and nutrition tracking application built with **ScalaFX**. It helps users log their daily food intake, save money and reduce food waste by connecting them with discounted food items from restaurants and community listings.

---

## 🚀 Features

* **Authentication**: Login and signup with validation.
* **Dashboard**: Personalized overview with weekly intake log, today’s calorie progress, and money saved.
* **Marketplace**:

  * Discounted near-expiry food from restaurants.
  * Community listings for homemade, unused, or near-expiry food.
  * Nutritional info available via card flip.
  * Validation prevents users from buying their own listings.
* **Listings**: Create new food listings with calorie and expiry data.
* **Intake Tracking**: Add meals, view intake history, and compare against ideal daily calorie intake.
* **Account Management**: Update email, phone number, username, and password (with password validation).
* **UI Layout**: Sidebar navigation, user header with logout, dynamic content swapping.

---

## 🛠 Tech Stack

* **Language**: Scala
* **Framework**: ScalaFX (JavaFX wrapper for Scala)
* **Architecture**: MVC pattern (Models, Views, Controllers)
* **UI**: Programmatic construction with ScalaFX components (no FXML used)

---

## 📂 Project Structure

```plaintext
ReFEED/
│── src/main/scala/
│   ├── controllers/    # Controllers handling logic and validation
│   ├── models/         # Data classes (users, intake, marketplace listings)
│   ├── views/          # ScalaFX UI components
│   └── ReFEEDApp.scala # Main entry point
│
│── build.sbt           # SBT build configuration
│── README.md           # Project documentation
```

---

## ⚡ Installation & Running

1. Install [Scala](https://www.scala-lang.org/download/) and [sbt](https://www.scala-sbt.org/).
2. Clone this repository:

   ```bash
   git clone https://github.com/yourusername/ReFEED.git
   cd ReFEED
   ```
3. Run the application:

   ```bash
   sbt run
   ```

---

## ✅ Strengths

* Fully object-oriented design with encapsulation, inheritance, and polymorphism.
* Strong data validation for user input and marketplace logic.
* Clean modular separation of controllers, models, and views.
* Focus on **sustainability + nutrition tracking** in one application.

---

## ⚠️ Limitations

* Currently no persistent database (data may reset per session).
* Marketplace is simplified and does not include payment functionality.
* UI is desktop-focused and not optimized for mobile.

---

## 🚧 Future Roadmap

* [ ] Database integration for persistent data storage.
* [ ] Add payment handling for marketplace transactions.
* [ ] Enhance UI with responsive design.
* [ ] Add AI-based food and nutrition recommendations.

---

## 🤝 Contributing

Contributions are welcome! To get started:

1. Fork the repo.
2. Create a new branch (`feature/your-feature`).
3. Commit your changes.
4. Push to your fork and open a pull request.

---

