package model

import java.time.LocalDateTime
import java.util.UUID

object Listings:
  def createSingle(restaurantId: String, title: String, description: String, np: NutritionalProfile,
                   original: BigDecimal, discounted: BigDecimal, expiresAt: LocalDateTime): SingleListing =
    SingleListing(UUID.randomUUID().toString, restaurantId, title, description, np, original, discounted, expiresAt)

  def createBundle(restaurantId: String, title: String, description: String, np: NutritionalProfile,
                   original: BigDecimal, discounted: BigDecimal, expiresAt: LocalDateTime): BundleListing =
    BundleListing(UUID.randomUUID().toString, restaurantId, title, description, np, original, discounted, expiresAt)

  def discountRate(l: Listing): Double =
    if l.originalPrice == 0 then 0.0 else (1.0 - (l.discountedPrice.toDouble / l.originalPrice.toDouble))

  def isExpired(l: Listing, now: LocalDateTime): Boolean = l.expiresAt.isBefore(now)