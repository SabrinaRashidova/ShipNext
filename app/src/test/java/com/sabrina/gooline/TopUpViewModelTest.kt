//package com.sabrina.gooline
//
//import app.cash.turbine.test
//import com.sabrina.gooline.features.wallet.domain.repository.TopUpCheckoutRepository
//import com.sabrina.gooline.features.wallet.presentation.topup.PaymentProvider
//import com.sabrina.gooline.features.wallet.presentation.topup.TopUpEvent
//import com.sabrina.gooline.features.wallet.presentation.topup.TopUpIntent
//import com.sabrina.gooline.features.wallet.presentation.topup.TopUpViewModel
//import kotlinx.coroutines.CompletableDeferred
//import kotlinx.coroutines.test.runCurrent
//import kotlinx.coroutines.test.runTest
//import org.junit.Rule
//import org.junit.Test
//import kotlin.test.assertEquals
//import kotlin.test.assertFalse
//import kotlin.test.assertIs
//import kotlin.test.assertTrue
//
//class TopUpViewModelTest {
//    @get:Rule
//    val mainCoroutineRule = MainDispatcherRule()
//
//    @Test
//    fun `valid amount opens returned provider checkout`() = runTest {
//        val checkout = FakeTopUpCheckout(Result.success("https://checkout.example/session"))
//        val viewModel = TopUpViewModel(checkout)
//        viewModel.onIntent(TopUpIntent.SelectProvider(PaymentProvider.UZUM))
//        viewModel.onIntent(TopUpIntent.SelectPresetAmount(50_000L))
//
//        viewModel.events.test {
//            viewModel.onIntent(TopUpIntent.InitiatePayment)
//            runCurrent()
//            assertEquals(
//                TopUpEvent.NavigateToPaymentGateway("https://checkout.example/session"),
//                awaitItem()
//            )
//            assertEquals(50_000L, checkout.amount)
//            assertEquals(PaymentProvider.UZUM.displayName, checkout.provider)
//            assertFalse(viewModel.state.value.isLoading)
//        }
//    }
//
//    @Test
//    fun `invalid amount does not request checkout`() = runTest {
//        val checkout = FakeTopUpCheckout(Result.success("https://checkout.example/session"))
//        val viewModel = TopUpViewModel(checkout)
//
//        viewModel.onIntent(TopUpIntent.OnAmountChanged("4999"))
//        viewModel.onIntent(TopUpIntent.InitiatePayment)
//
//        assertEquals(0, checkout.calls)
//        assertFalse(viewModel.state.value.isLoading)
//    }
//
//    @Test
//    fun `failed checkout displays error and clears loading`() = runTest {
//        val checkout = FakeTopUpCheckout(Result.failure(IllegalStateException("Provider unavailable")))
//        val viewModel = TopUpViewModel(checkout)
//        viewModel.onIntent(TopUpIntent.SelectPresetAmount(10_000L))
//
//        viewModel.events.test {
//            viewModel.onIntent(TopUpIntent.InitiatePayment)
//            runCurrent()
//            assertEquals(TopUpEvent.ShowError("Provider unavailable"), awaitItem())
//            assertEquals("Provider unavailable", viewModel.state.value.errorMessage)
//            assertFalse(viewModel.state.value.isLoading)
//        }
//    }
//
//    @Test
//    fun `rapid submit taps only create one checkout request`() = runTest {
//        val completion = CompletableDeferred<Result<String>>()
//        val checkout = FakeTopUpCheckout(completion = completion)
//        val viewModel = TopUpViewModel(checkout)
//        viewModel.onIntent(TopUpIntent.SelectPresetAmount(10_000L))
//
//        viewModel.events.test {
//            viewModel.onIntent(TopUpIntent.InitiatePayment)
//            viewModel.onIntent(TopUpIntent.InitiatePayment)
//            runCurrent()
//
//            assertEquals(1, checkout.calls)
//            assertTrue(viewModel.state.value.isLoading)
//            completion.complete(Result.success("https://checkout.example/session"))
//            runCurrent()
//            assertIs<TopUpEvent.NavigateToPaymentGateway>(awaitItem())
//        }
//    }
//
//    @Test
//    fun `provider selection updates state`() = runTest {
//        val viewModel = TopUpViewModel(FakeTopUpCheckout(Result.success("unused")))
//
//        viewModel.onIntent(TopUpIntent.SelectProvider(PaymentProvider.PAYME))
//
//        assertEquals(PaymentProvider.PAYME, viewModel.state.value.selectedProvider)
//    }
//
//    // Codex change: use a deterministic checkout fake to cover provider success, failure and duplicate taps.
//    private class FakeTopUpCheckout(
//        private val result: Result<String>? = null,
//        private val completion: CompletableDeferred<Result<String>>? = null
//    ) : TopUpCheckoutRepository {
//        var calls = 0
//        var amount: Long? = null
//        var provider: String? = null
//
//        override suspend fun createCheckout(amount: Long, provider: String): Result<String> {
//            calls++
//            this.amount = amount
//            this.provider = provider
//            return completion?.await() ?: requireNotNull(result)
//        }
//    }
//}
