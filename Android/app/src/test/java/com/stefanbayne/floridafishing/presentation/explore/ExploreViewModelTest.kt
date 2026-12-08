package com.stefanbayne.floridafishing.presentation.explore

import androidx.lifecycle.SavedStateHandle
import com.stefanbayne.floridafishing.domain.location.SpotLocationSource
import com.stefanbayne.floridafishing.domain.spot.FishingSpot
import com.stefanbayne.floridafishing.domain.spot.SpotCatalog
import com.stefanbayne.floridafishing.domain.spot.SpotPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Checks the statewide search, regional filters, and bookmarks carried forward from the five-spot catalog. */
@OptIn(ExperimentalCoroutinesApi::class)
class ExploreViewModelTest {
    private val island = FishingSpot(
        id = "island-pier", name = "The Island Pier", town = "Okaloosa Island",
        region = FishingSpot.Region.NORTHWEST_FLORIDA, access = FishingSpot.Access.PIER,
        coordinate = FishingSpot.Coordinate(30.3935, -86.5924),
        parking = "Boardwalk visitor parking", directionsQuery = "The Boardwalk, Fort Walton Beach, FL",
        parkingCoordinate = null, fees = "Fishing pass", hours = "Check operator hours", license = "Included in pass",
        licenseCovered = true, accessNote = "", sources = emptyList(), checkedOn = "Dec 6, 2026",
        tideStation = null, waterStation = null,
    )
    private val keys = island.copy(
        id = "keys-shore", name = "Bayside Park", town = "Key West", access = FishingSpot.Access.SHORE,
        region = FishingSpot.Region.FLORIDA_KEYS, directionsQuery = "Visitor lot, Key West",
        parkingCoordinate = FishingSpot.Coordinate(24.56, -81.78), licenseCovered = false,
    )

    @Test
    fun `search widens the region and clearing the query restores its towns and selection`() = withModel { model, _ ->
        assertEquals(FishingSpot.Region.NORTHWEST_FLORIDA, model.state.value.region)
        assertEquals(listOf("Okaloosa Island"), model.state.value.towns)
        assertEquals(island.id, model.state.value.selectedSpot?.id)

        model.updateQuery("key shore")
        assertEquals(keys.id, model.state.value.selectedSpot?.id)
        assertEquals(listOf("Key West", "Okaloosa Island"), model.state.value.towns)
        model.updateQuery("  ")
        assertEquals(island.id, model.state.value.selectedSpot?.id)
        model.updateQuery("boardwalk")
        assertEquals(island.id, model.state.value.visibleSpots.single().id)

        model.selectRegion(null)
        model.selectSpot(keys.id)
        model.selectTown("Key West")
        assertEquals(keys.id, model.state.value.selectedSpot?.id)
        model.selectFilter(ExploreFilter.LICENSE_COVERED)
        assertTrue(model.state.value.visibleSpots.isEmpty())
        assertNull(model.state.value.selectedSpot)
        model.clearFilters()
        assertEquals(listOf(island.id, keys.id), model.state.value.visibleSpots.map { it.id })

        model.selectTown("Okaloosa Island")
        model.selectRegion(FishingSpot.Region.FLORIDA_KEYS)
        assertNull(model.state.value.town)
        assertEquals("", model.state.value.query)
        assertEquals(keys.id, model.state.value.visibleSpots.single().id)
    }

    @Test
    fun `existing bookmarks survive a catalog removal and direct parking coordinates take priority`() = withModel { model, preferences ->
        assertEquals(listOf(island.id), model.state.value.savedSpots.map { it.id })
        assertTrue(model.state.value.hasUnavailableSavedSpots)
        assertEquals(listOf("liza-jackson", island.id), preferences.savedIds)

        val destination = model.spot(keys.id)!!.directionsUrl.toHttpUrl().queryParameter("destination")
        assertEquals("24.56,-81.78", destination)
        assertEquals(island.directionsQuery, model.spot(island.id)!!.directionsUrl.toHttpUrl().queryParameter("destination"))
        assertEquals("America/New_York", model.spot(keys.id)!!.timeZone.id)
        assertEquals("America/Chicago", model.spot(island.id)!!.timeZone.id)
        model.setSatellite(true)
        assertTrue(preferences.satellite)
        assertTrue(model.state.value.satellite)
    }

    @Test
    fun `verified access filters combine with search and stay in saved state until cleared`() {
        val accessibleShore = keys.copy(hasFreeEntry = true, hasAccessibleFishingArea = true)
        val freePier = keys.copy(id = "keys-pier", access = FishingSpot.Access.PIER, hasFreeEntry = true)
        val savedState = SavedStateHandle(mapOf("accessibleFishingOnly" to true))

        withModel(listOf(island, accessibleShore, freePier), savedState) { model, _ ->
            model.selectRegion(null)
            assertEquals(listOf(accessibleShore.id), model.state.value.visibleSpots.map { it.id })
            assertTrue(model.state.value.hasFilters)

            model.setFreeEntryOnly(true)
            assertEquals(true, savedState.get<Boolean>("freeEntryOnly"))
            assertEquals(listOf(accessibleShore.id), model.state.value.visibleSpots.map { it.id })
            model.selectFilter(ExploreFilter.PIER)
            assertTrue(model.state.value.visibleSpots.isEmpty())

            model.setAccessibleFishingOnly(false)
            assertEquals(false, savedState.get<Boolean>("accessibleFishingOnly"))
            model.updateQuery("key west")
            assertEquals(freePier.id, model.state.value.selectedSpot?.id)

            model.clearFilters()
            assertNull(savedState.get<Boolean>("freeEntryOnly"))
            assertNull(savedState.get<Boolean>("accessibleFishingOnly"))
            assertFalse(model.state.value.hasFilters)
            assertEquals(listOf(accessibleShore.id, freePier.id), model.state.value.visibleSpots.map { it.id })
        }
    }

    private fun withModel(
        spots: List<FishingSpot> = listOf(island, keys),
        savedState: SavedStateHandle = SavedStateHandle(),
        check: (ExploreViewModel, SpotPreferences) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val preferences = object : SpotPreferences {
                override var savedIds = listOf("liza-jackson", island.id)
                override var appearance = SpotPreferences.Appearance.SYSTEM
                override var satellite = false
            }
            val model = ExploreViewModel(
                SpotCatalog { spots }, preferences,
                SpotLocationSource { SpotLocationSource.Result.Unavailable }, savedState,
            )
            runCurrent()
            check(model, preferences)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
