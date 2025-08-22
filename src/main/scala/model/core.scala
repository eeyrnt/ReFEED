package model

import upickle.default.{ReadWriter, macroRW, readwriter}
import upickle.default.{ReadWriter, macroRW, readwriter, read, write}
import ujson.{Num, Str, Value}
import java.time.LocalDateTime;

// upickle reader-writer for java.time.LocalDateTime, serialize as ISO-8601 string
given localDateTimeRW: ReadWriter[LocalDateTime] =
  readwriter[String].bimap[LocalDateTime](_.toString, LocalDateTime.parse)

// upickle default for scala.math.BigDecimal expects a JSON string, but our seed uses numbers.
// This RW accepts either a number or a string and writes a number.
given bigDecimalRW: ReadWriter[BigDecimal] =
  readwriter[ujson.Value].bimap[BigDecimal](
  bd => ujson.Num(bd.toDouble),
  {
    case ujson.Num(n) => BigDecimal(n)
    case ujson.Str(s) => BigDecimal(s)
    case other => throw upickle.core.Abort(s"Expected number or string for BigDecimal, got: $other")
  }
)

// Core entities
case class Restaurant(id: String, name: String, address: String)
object Restaurant:
  given rw: ReadWriter[Restaurant] = macroRW

case class NutritionalProfile(calories: Int, protein: Int, carbs: Int, fat: Int, vitamins: List[String]):
  def +(other: NutritionalProfile): NutritionalProfile =
    copy(
      calories = calories + other.calories,
      protein  = protein + other.protein,
      carbs    = carbs + other.carbs,
      fat      = fat + other.fat,
      vitamins = (vitamins ++ other.vitamins).distinct
    )
object NutritionalProfile:
  given rw: ReadWriter[NutritionalProfile] = macroRW

abstract class FoodItem:
  def title: String
  def nutrition: NutritionalProfile

sealed trait Listing extends FoodItem:
  def id: String
  def restaurantId: String
  def description: String
  def originalPrice: BigDecimal
  def discountedPrice: BigDecimal
  def expiresAt: LocalDateTime

case class SingleListing(
                          id: String,
                          restaurantId: String,
                          title: String,
                          description: String,
                          nutrition: NutritionalProfile,
                          originalPrice: BigDecimal,
                          discountedPrice: BigDecimal,
                          expiresAt: LocalDateTime
                        ) extends Listing
object SingleListing:
  given rw: ReadWriter[SingleListing] = macroRW

case class BundleListing(
                          id: String,
                          restaurantId: String,
                          title: String,
                          description: String,
                          nutrition: NutritionalProfile,
                          originalPrice: BigDecimal,
                          discountedPrice: BigDecimal,
                          expiresAt: LocalDateTime
                        ) extends Listing
object BundleListing:
  given rw: ReadWriter[BundleListing] = macroRW

// DTO for JSON persistence of polymorphic Listing
case class ListingDTO(
                       id: String,
                       restaurantId: String,
                       kind: String,
                       title: String,
                       description: String,
                       nutrition: NutritionalProfile,
                       originalPrice: BigDecimal,
                       discountedPrice: BigDecimal,
                       expiresAt: String
                     )
object ListingDTO:
  given rw: ReadWriter[ListingDTO] = macroRW

case class User(id: String, name: String)
object User:
  given rw: ReadWriter[User] = macroRW

case class Purchase(id: String, userId: String, listingId: String, spent: BigDecimal, saved: BigDecimal, timestamp: LocalDateTime)
object Purchase:
  given rw: ReadWriter[Purchase] = macroRW

case class IntakeLog(id: String, userId: String, title: String, calories: Int, takenAt: LocalDateTime, category: String)
object IntakeLog:
  given rw: ReadWriter[IntakeLog] = macroRW

case class Store(
                  restaurants: Vector[Restaurant],
                  listings: Vector[Listing],
                  users: Vector[User],
                  purchases: Vector[Purchase],
                  intakeLogs: Vector[IntakeLog]
                ):
  def withListing(newL: Listing): Store = copy(listings = listings :+ newL)
  def withPurchase(p: Purchase): Store  = copy(purchases = purchases :+ p)
  def withIntake(i: IntakeLog): Store   = copy(intakeLogs = intakeLogs :+ i)

object Store:
  import upickle.default.*
  import java.nio.file.{Files, Paths}

  private val path = Paths.get("data.json")

  private case class StoreDTO(
                               restaurants: Vector[Restaurant],
                               listings: Vector[ListingDTO],
                               users: Vector[User],
                               purchases: Vector[Purchase],
                               intakeLogs: Vector[IntakeLog]
                             )
  private given rwStoreDTO: ReadWriter[StoreDTO] = macroRW

  private def dtoToStore(dto: StoreDTO): Store =
    val lis: Vector[Listing] = dto.listings.map: d =>
      val exp = LocalDateTime.parse(d.expiresAt)
      d.kind match
        case "single" => SingleListing(d.id, d.restaurantId, d.title, d.description, d.nutrition, d.originalPrice, d.discountedPrice, exp)
        case "bundle" => BundleListing(d.id, d.restaurantId, d.title, d.description, d.nutrition, d.originalPrice, d.discountedPrice, exp)
        case other     => throw new IllegalArgumentException(s"Unknown kind: $other")
    Store(dto.restaurants, lis, dto.users, dto.purchases, dto.intakeLogs)

  private def storeToDTO(s: Store): StoreDTO =
    val lisDTO = s.listings.map:
      case s: SingleListing => ListingDTO(s.id, s.restaurantId, "single", s.title, s.description, s.nutrition, s.originalPrice, s.discountedPrice, s.expiresAt.toString)
      case b: BundleListing => ListingDTO(b.id, b.restaurantId, "bundle", b.title, b.description, b.nutrition, b.originalPrice, b.discountedPrice, b.expiresAt.toString)
    StoreDTO(s.restaurants, lisDTO, s.users, s.purchases, s.intakeLogs)

  def loadOrInit(): Store =
    if Files.exists(path) then
      val txt = Files.readString(path)
      val dto = read[StoreDTO](txt)
      dtoToStore(dto)
    else
      val seed = scala.io.Source.fromResource("seed-data.json").mkString
      val dto = read[StoreDTO](seed)
      dtoToStore(dto)

  def save(store: Store): Unit =
    val dto = storeToDTO(store)
    val txt = write(dto, indent = 2)
    Files.writeString(path, txt)