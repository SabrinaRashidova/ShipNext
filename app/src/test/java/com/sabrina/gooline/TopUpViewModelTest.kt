//package com.sabrina.gooline
//
//import app.cash.turbine.test
//import com.sabrina.gooline.features.wallet.presentation.topup.PaymentProvider
//import com.sabrina.gooline.features.wallet.presentation.topup.TopUpEvent
//import com.sabrina.gooline.features.wallet.presentation.topup.TopUpIntent
//import com.sabrina.gooline.features.wallet.presentation.topup.TopUpViewModel
//import kotlinx.coroutines.test.advanceTimeBy
//import kotlinx.coroutines.test.runTest
//import org.junit.Before
//import org.junit.Rule
//import org.junit.Test
//import kotlin.test.assertEquals
//import kotlin.test.assertFalse
//import kotlin.test.assertTrue
//
//class TopUpViewModelTest {
//
//    @get: Rule
//    val mainCoroutineRule = MainDispatcherRule()
//
//    private lateinit var viewModel: TopUpViewModel
//
//    @Before
//    fun setUp() {
//        viewModel = TopUpViewModel()
//    }
//
//    @Test
//    fun `initial state is correct`() = runTest {
//        val state = viewModel.state.value
//        assertEquals(PaymentProvider.CLICK,state.selectedProvider)
//        assertEquals("",state.amountText)
//        assertFalse(state.isLoading)
//        assertFalse(state.isValidAmount)
//    }
//
//    @Test
//    fun `SelectProvider intent updates selected provider`() = runTest {
//        viewModel.onIntent(TopUpIntent.SelectProvider(PaymentProvider.PAYME))
//
//        assertEquals(PaymentProvider.PAYME,viewModel.state.value.selectedProvider)
//    }
//
//    @Test
//    fun `OnAmountChanged intent updates amount text filters non-digit`() = runTest {
//        viewModel.onIntent(TopUpIntent.OnAmountChanged("100abc000"))
//
//        assertEquals("100000",viewModel.state.value.amountText)
//        assertEquals(100000L, viewModel.state.value.parsedAmount)
//        assertTrue { viewModel.state.value.isValidAmount }
//    }
//
//    @Test
//    fun `OnAmountChanged intent ignores input exceeding lenght limit`() = runTest {
//        viewModel.onIntent(TopUpIntent.OnAmountChanged("1234567890"))
//
//        assertEquals("",viewModel.state.value.amountText)
//    }
//
//    @Test
//    fun `SelectPresetAmount intent updates amount text correctly`() = runTest {
//        viewModel.onIntent(TopUpIntent.SelectPresetAmount(200000L))
//
//        assertEquals("200000",viewModel.state.value.amountText)
//        assertEquals(200000L, viewModel.state.value.parsedAmount)
//        assertTrue(viewModel.state.value.isValidAmount)
//    }
//
//    @Test
//    fun `InitiatePayment with invalid amound does not start loading or emit event`() = runTest {
//        viewModel.onIntent(TopUpIntent.OnAmountChanged("2000"))
//
//        viewModel.events.test {
//            viewModel.onIntent(TopUpIntent.InitiatePayment)
//
//            assertFalse(viewModel.state.value.isLoading)
//            expectNoEvents()
//        }
//    }
//
//    @Test
//    fun `InitiatePayment emits NavigateToPaymentGateway event on success`() = runTest {
//        viewModel.onIntent(TopUpIntent.SelectProvider(PaymentProvider.UZUM))
//        viewModel.onIntent(TopUpIntent.SelectPresetAmount(50000L))
//
//        viewModel.events.test {
//            viewModel.onIntent(TopUpIntent.InitiatePayment)
//
//            advanceTimeBy(1300)
//
//            val event = awaitItem()
//            assertTrue(event is TopUpEvent.NavigateToPaymentGateway)
//
//            val checkoutUrl = (event as TopUpEvent.NavigateToPaymentGateway).url
//            assertTrue(checkoutUrl.contains("provider=uzum"))
//            assertTrue(checkoutUrl.contains("amount=50000"))
//
//            assertFalse(viewModel.state.value.isLoading)
//        }
//    }
//}
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
