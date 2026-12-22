package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.DealRepository
import com.example.data.DeliveryMethod
import com.example.data.DeliveryRequest
import com.example.data.DeliveryStatus
import com.example.data.OfferStatus
import com.example.ui.DealBazarUiState
import com.example.ui.DealFilter
import com.example.ui.screens.SellerScreen
import com.example.ui.theme.DealBazarTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-420dpi")
class SellerAcceptFlowTest {

  @get:Rule
  val composeRule = createComposeRule()

  private lateinit var db: AppDatabase
  private lateinit var repository: DealRepository

  @Before
  fun setup() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    db = androidx.room.Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    repository = DealRepository(db.dealDao())
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun full_claim_accept_confirm_location_and_delivery_flow(): Unit = runBlocking {
    repository.ensureSeeded()
    val products = repository.products.first()
    val offers = repository.offers.first()

    assertTrue("Expected seeded products", products.isNotEmpty())
    assertEquals(1, offers.size)

    val claimed = offers.first()
    assertEquals(OfferStatus.CLAIMED, claimed.status)
    assertTrue(products.any { it.id == claimed.productId })

    // Seller accepts discount -> Shop confirm unlocked
    val accepted = repository.acceptOfferAsSeller(claimed.id, "Approved")
    assertNotNull(accepted)
    assertEquals(OfferStatus.ACCEPTED, accepted!!.status)
    assertEquals(144.00, accepted.discountedPrice, 0.001)

    // Buyer confirms shop & sends delivery location
    val order = repository.confirmOfferAndSendLocation(
      offerId = accepted.id,
      delivery = DeliveryRequest(
        address = "Thamel Marg, Kathmandu",
        landmark = "Near Fire and Ice",
        buyerPhone = "9800000001",
        method = DeliveryMethod.EXPRESS_DELIVERY,
        latitude = 27.7154,
        longitude = 85.3123,
      ),
    )
    assertNotNull(order)
    assertEquals(DeliveryStatus.LOCATION_SENT, order!!.deliveryStatus)
    assertEquals(148.50, order.totalPaid, 0.001)
    assertEquals(36.00, order.totalSaved, 0.001)
    assertEquals("Thamel Marg, Kathmandu", order.deliveryAddress)

    val confirmedOffer = repository.offers.first().first { it.id == accepted.id }
    assertEquals(OfferStatus.CONFIRMED, confirmedOffer.status)
    assertEquals(27.7154, confirmedOffer.deliveryLatitude!!, 0.0001)

    // Seller starts delivery
    val dispatched = repository.updateOrderDeliveryStatus(order.id, DeliveryStatus.OUT_FOR_DELIVERY)
    assertEquals(DeliveryStatus.OUT_FOR_DELIVERY, dispatched!!.deliveryStatus)

    // Seller marks delivered -> linked offer becomes PURCHASED
    val delivered = repository.updateOrderDeliveryStatus(order.id, DeliveryStatus.DELIVERED)
    assertEquals(DeliveryStatus.DELIVERED, delivered!!.deliveryStatus)
    val finishedOffer = repository.offers.first().first { it.id == accepted.id }
    assertEquals(OfferStatus.PURCHASED, finishedOffer.status)
    assertEquals(DeliveryStatus.DELIVERED, finishedOffer.deliveryStatus)
  }

  @Test
  fun seller_accept_counter_and_buyer_accept_counter_unlock_shop_option(): Unit = runBlocking {
    repository.ensureSeeded()
    val secondProduct = repository.products.first()[1]

    val requested = repository.submitDiscountRequest(secondProduct, 25, "Please give 25% off")
    assertEquals(OfferStatus.CLAIMED, requested.status)

    val countered = repository.counterOfferAsSeller(requested.id, 15, "Can do 15%")
    assertNotNull(countered)
    assertEquals(OfferStatus.COUNTERED, countered!!.status)
    assertEquals(15, countered.counterDiscountPercent)

    val acceptedByBuyer = repository.acceptCounterOfferAsBuyer(countered.id)
    assertNotNull(acceptedByBuyer)
    assertEquals(OfferStatus.ACCEPTED, acceptedByBuyer!!.status)
    assertEquals(15, acceptedByBuyer.requestedDiscountPercent)
    assertEquals(80.75, acceptedByBuyer.discountedPrice, 0.001)

    // Seller accepting a countered offer locks in counter percentage
    val requested2 = repository.submitDiscountRequest(secondProduct, 30, "Second offer")
    val countered2 = repository.counterOfferAsSeller(requested2.id, 18, "Best 18%")
    val sellerAcceptedCounter = repository.acceptOfferAsSeller(countered2!!.id, "OK 18%")
    assertEquals(OfferStatus.ACCEPTED, sellerAcceptedCounter!!.status)
    assertEquals(18, sellerAcceptedCounter.requestedDiscountPercent)
  }

  @Test
  fun seller_screen_displays_sent_location_and_start_delivery_button(): Unit = runBlocking {
    repository.ensureSeeded()
    val products = repository.products.first()
    val initialOffer = repository.offers.first().first()
    val acceptedOffer = repository.acceptOfferAsSeller(initialOffer.id, "Unlocked")!!
    val confirmedOrder = repository.confirmOfferAndSendLocation(
      offerId = acceptedOffer.id,
      delivery = DeliveryRequest(
        address = "Lakeside Road, Pokhara",
        landmark = "Opposite boat dock",
        buyerPhone = "9811111111",
        method = DeliveryMethod.HOME_DELIVERY,
        latitude = 28.2096,
        longitude = 83.9595,
      ),
    )!!

    val state = DealBazarUiState(
      products = products,
      offers = repository.offers.first(),
      orders = listOf(confirmedOrder),
      dealFilter = DealFilter.DELIVERIES,
      isLoading = false,
    )

    var advancedDelivery = false

    composeRule.setContent {
      DealBazarTheme {
        SellerScreen(
          uiState = state,
          onAcceptOffer = {},
          onOpenCounterDialog = {},
          onDeclineOffer = {},
          onOpenUnlockedShop = {},
          onOpenReadyDeals = {},
          onAdvanceDelivery = { advancedDelivery = true },
          onGoToBrowse = {},
        )
      }
    }

    composeRule.onNodeWithText("Lakeside Road, Pokhara").assertIsDisplayed()
    composeRule.onNodeWithTag("seller_open_map_btn_${confirmedOrder.id}").assertIsDisplayed()
    composeRule.onNodeWithTag("seller_call_buyer_btn_${confirmedOrder.id}").assertIsDisplayed()
    composeRule.onNodeWithTag("seller_delivery_action_btn_${confirmedOrder.id}")
      .assertIsDisplayed()
      .performClick()
    assertTrue("Expected tapping Start Delivery to advance order status", advancedDelivery)
  }

  @Test
  fun add_product_persists_in_room_and_appears_in_shop(): Unit = runBlocking {
    repository.ensureSeeded()
    val beforeCount = repository.products.first().size

    val created = repository.addProduct(
      name = "Portable Bluetooth Speaker",
      category = "Audio",
      sellerName = "Kathmandu Sound",
      description = "Waterproof speaker with 20h battery",
      originalPrice = 150.0,
      maxDiscountPercent = 30,
      imageKey = "headphones",
      stockCount = 12,
    )

    val allProducts = repository.products.first()
    assertEquals(beforeCount + 1, allProducts.size)
    assertTrue(allProducts.any { it.id == created.id && it.name == "Portable Bluetooth Speaker" })
    assertEquals(30, created.maxDiscountPercent)

    val dealProduct = repository.addProduct(
      name = "Travel Backpack",
      category = "Accessories",
      sellerName = "Peak Gear",
      description = "Weatherproof daypack",
      originalPrice = 100.0,
      maxDiscountPercent = 25,
      imageKey = "watch",
      stockCount = 8,
      initialClaimPercent = 20,
    )
    val offers = repository.offers.first()
    val createdOffer = offers.firstOrNull { it.productId == dealProduct.id }
    assertNotNull("Expected direct discount deal to appear in My Deals", createdOffer)
    assertEquals(OfferStatus.CLAIMED, createdOffer!!.status)
    assertEquals(80.0, createdOffer.discountedPrice, 0.001)
  }
}
