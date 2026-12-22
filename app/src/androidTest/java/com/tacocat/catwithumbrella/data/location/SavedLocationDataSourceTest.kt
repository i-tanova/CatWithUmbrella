package com.tacocat.catwithumbrella.data.location

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.tacocat.catwithumbrella.domain.model.Location
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SavedLocationDataSourceTest {
    @get:Rule val folder = TemporaryFolder()

    @Test
    fun savesAndReadsLastLocation() = runBlocking {
        val job = Job()
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(job + Dispatchers.IO)) {
            folder.root.resolve("test.preferences_pb")
        }
        try {
            val source = SavedLocationDataSource(store)
            assertNull(source.location.first())
            val location = Location(37.7749, -122.4194)
            source.save(location)
            assertEquals(location, source.location.first())
        } finally {
            job.cancelAndJoin()
        }
    }
}
