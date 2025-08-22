package controller

import model.*
import java.time.LocalDateTime

final case class MarketplaceController(private var store: Store):
  def allListings(now: LocalDateTime = LocalDateTime.now()): Vector[(Listing, Restaurant)] =
    val byId = store.restaurants.map(r => r.id -> r).toMap
    store.listings.filterNot(l => Listings.isExpired(l, now)).flatMap: l =>
      byId.get(l.restaurantId).map(r => (l, r))

  def restaurants(): Vector[Restaurant] = store.restaurants

  def addListing(listing: Listing): Unit =
    store = store.withListing(listing)
    Store.save(store)

  def purchase(user: User, listing: Listing): Purchase =
    val spent = listing.discountedPrice
    val saved = listing.originalPrice - listing.discountedPrice
    val p = Purchases.record(user.id, listing.id, spent, saved)
    store = store.withPurchase(p)
    Store.save(store)
    p

  def currentStore: Store = store