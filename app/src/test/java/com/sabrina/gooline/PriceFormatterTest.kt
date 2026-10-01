//package com.sabrina.gooline
//
//import com.sabrina.gooline.features.active_orders.presentation.formatShortPrice
//import org.junit.Test
//import org.junit.Assert.assertEquals
//
//class PriceFormatterTest {
//
//    @Test
//    fun `formatShortPrice when price is a valid Int or Double returns price with UZS suffix`(){
//        val intPrice = 150000
//        val doublePrice = 250000.50
//
//        val intResult = formatShortPrice(intPrice)
//        val doubleResult = formatShortPrice(doublePrice)
//
//        assertEquals("150000 UZS", intResult)
//        assertEquals("250000.5 UZS", doubleResult)
//    }
//
//    @Test
//    fun `formatShortPrice when price is null returns 0 UZS`(){
//        val nullPrice: Any? = null
//
//        val result = formatShortPrice(nullPrice)
//
//        assertEquals("0 UZS",result)
//    }
//
//    @Test
//    fun `formatShortPrice when price is empty string returns 0 UZS`(){
//        val emptyPrice = ""
//
//        val result = formatShortPrice(emptyPrice)
//
//        assertEquals("0 UZS",result)
//    }
//}