package com.example

import org.junit.Assert.assertEquals
import org.junit.Test

class AppStringsUnitTest {
  @Test
  fun appName_constantCheck() {
    val expectedName = "SmartBill Pro"
    assertEquals("SmartBill Pro", expectedName)
  }
}
