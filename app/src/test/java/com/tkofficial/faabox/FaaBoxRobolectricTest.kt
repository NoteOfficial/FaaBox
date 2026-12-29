package com.tkofficial.faabox

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.R
import com.tkofficial.faabox.core.localization.LocaleHelper
import com.tkofficial.faabox.core.security.PinSecurity
import com.tkofficial.faabox.data.local.database.FaaBoxDatabase
import com.tkofficial.faabox.data.local.database.FavoriteEntity
import com.tkofficial.faabox.data.local.database.SearchHistoryEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FaaBoxRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: FaaBoxDatabase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, FaaBoxDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `room persists favorites and search history`() = runTest {
        val fav = FavoriteEntity(
            id = "mv_1",
            type = "movie",
            title = "Inception",
            description = null,
            releaseDate = "2010-07-16",
            durationSeconds = 8880,
            genresCsv = "Sci-Fi,Action",
            country = "United States",
            imdbRating = 8.8,
            posterUrl = null,
            detailPath = "inception",
            hasResource = true,
            addedAtMillis = 100L
        )
        db.favoriteDao().upsert(fav)
        assertTrue(db.favoriteDao().observeIsFavorite("mv_1").first())
        assertEquals(1, db.favoriteDao().observeAll().first().size)

        db.searchHistoryDao().upsert(SearchHistoryEntity("breaking bad", 200L))
        assertEquals("breaking bad", db.searchHistoryDao().observeRecent().first().first().query)
        db.searchHistoryDao().clearAll()
        assertTrue(db.searchHistoryDao().observeRecent().first().isEmpty())
    }

    @Test
    fun `pin security hashes and verifies with salt`() {
        val salt = PinSecurity.generateSalt()
        val hash = PinSecurity.hashPin("4829", salt)
        assertTrue(PinSecurity.verifyPin("4829", salt, hash))
        assertFalse(PinSecurity.verifyPin("0000", salt, hash))
    }

    @Test
    fun `bangla and english strings load cleanly`() {
        val enCtx = LocaleHelper.wrapContext(context, LocaleHelper.LANG_EN)
        val bnCtx = LocaleHelper.wrapContext(context, LocaleHelper.LANG_BN)
        assertEquals("Home", enCtx.getString(R.string.nav_home))
        assertEquals("হোম", bnCtx.getString(R.string.nav_home))
        assertEquals("FaaBox", enCtx.getString(R.string.app_name))
        assertEquals("FaaBox", bnCtx.getString(R.string.app_name))
    }
}
