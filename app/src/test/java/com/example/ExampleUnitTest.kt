package com.example

import com.example.ui.navigation.Screen
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testBottomNavItemsInitialization() {
    val items = Screen.bottomNavItems
    assertEquals(5, items.size)
    items.forEach { screen ->
      assertNotNull("Screen should not be null", screen)
      assertNotNull("Route should not be null", screen.route)
      assertNotNull("Title should not be null", screen.title)
      assertNotNull("Selected icon should not be null", screen.selectedIcon)
      assertNotNull("Unselected icon should not be null", screen.unselectedIcon)
      assertTrue("Route should not be empty", screen.route.isNotEmpty())
    }
    assertEquals("home", Screen.Home.route)
    assertEquals("create_bill", Screen.CreateBill.route)
    assertEquals("history", Screen.History.route)
    assertEquals("vehicles", Screen.Vehicles.route)
    assertEquals("settings", Screen.Settings.route)
  }

  @Test
  fun testScreenFromRoute() {
    assertEquals(Screen.CreateBill, Screen.fromRoute("create_bill"))
    assertEquals(Screen.History, Screen.fromRoute("history"))
    assertEquals(Screen.Vehicles, Screen.fromRoute("vehicles"))
    assertEquals(Screen.Settings, Screen.fromRoute("settings"))
    assertEquals(Screen.Home, Screen.fromRoute("home"))
    assertEquals(Screen.Home, Screen.fromRoute("unknown_route"))
    assertEquals(Screen.Home, Screen.fromRoute(null))
  }
}
