package com.example.c001apk.compose.util

import com.example.c001apk.compose.logic.model.FeedArticleContentBean
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.base.BaseViewModelTest.Companion.testFeed
import com.example.c001apk.compose.ui.feed.FeedViewModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedItemKeysAndArticleTest {

    @Test
    fun buildUniqueItemKeys_resolvesDuplicatesAndNullIdsDeterministically() {
        val items = listOf(
            testFeed(id = "100", entityId = "e1", entityType = "feed", dateline = 10L),
            testFeed(id = "100", entityId = "e1", entityType = "feed", dateline = 10L),
            testFeed(id = "100", entityId = "e1", entityType = "feed", dateline = 10L),
            testFeed(id = null, entityId = null, entityType = "card", entityTemplate = "titleCard"),
            testFeed(id = null, entityId = null, entityType = "card", entityTemplate = "titleCard"),
            testFeed(id = null, entityId = null, entityType = "card", url = "/page?url=hot"),
        )

        val keys = FeedItemKeys.buildUniqueItemKeys(items)
        assertEquals(items.size, keys.size)
        assertEquals(items.size, keys.toSet().size)
        assertEquals("feed_e1_10__", keys[0])
        assertEquals("feed_e1_10__#1", keys[1])
        assertEquals("feed_e1_10__#2", keys[2])
        assertTrue(keys[3].startsWith("card_titleCard_"))
        assertTrue(keys[4].startsWith("card_titleCard_"))
        assertTrue(keys[5].contains("/page?url=hot"))

        val cached = FeedItemKeys.getCachedUniqueItemKeys(items)
        assertEquals(keys, cached)
        assertSame(cached, FeedItemKeys.getCachedUniqueItemKeys(items))
    }

    @Test
    fun deduplicateFeedItems_removesDuplicateEntityIdsButPreservesAnonymousCards() {
        val items = listOf(
            testFeed(id = null, entityId = null, entityType = "card", entityTemplate = "titleCard", title = "A"),
            testFeed(id = "1", entityId = "e1", entityType = "feed"),
            testFeed(id = null, entityId = null, entityType = "card", entityTemplate = "iconLinkGridCard", title = "B"),
            testFeed(id = "1", entityId = "e1", entityType = "feed"),
            testFeed(id = "2", entityId = null, entityType = "feed"),
            testFeed(id = "2", entityId = null, entityType = "feed"),
            testFeed(id = null, entityId = null, entityType = "card", entityTemplate = "noMoreDataCard", title = "C"),
        )

        val deduped = FeedItemKeys.deduplicateFeedItems(items)
        assertEquals(5, deduped.size)
        assertEquals(listOf("A", null, "B", null, "C"), deduped.map { it.title })
        assertEquals(listOf(null, "1", null, "2", null), deduped.map { it.id })
    }

    @Test
    fun parseFeedArticleContent_sanitizesGsonNullKeysAndFiltersUnsupportedTypes() {
        val json = """
            [
              {"type":"text","message":"第一段正文"},
              {"type":"image","url":"https://image.coolapk.com/a.jpg","description":"配图"},
              {"type":"unknown","message":"应被忽略"},
              {"type":"shareUrl","url":"https://example.com","title":"分享卡片"},
              null
            ]
        """.trimIndent()

        // Confirm raw Gson indeed leaves key as null when omitted in JSON
        val rawType = object : TypeToken<List<FeedArticleContentBean?>>() {}.type
        val rawParsed = Gson().fromJson<List<FeedArticleContentBean?>>(json, rawType)
        assertNull(rawParsed[0]?.key)

        // parseFeedArticleContent must assign non-null, non-blank, unique keys and filter types
        val parsed = FeedItemKeys.parseFeedArticleContent(json)
        assertEquals(3, parsed.size)
        assertEquals(listOf("text", "image", "shareUrl"), parsed.map { it.type })
        for ((index, bean) in parsed.withIndex()) {
            assertNotNull(bean.key)
            assertFalse(bean.key.isNullOrBlank())
            assertFalse(bean.resolvedKey(index).isBlank())
        }
        assertEquals(3, parsed.map { it.key }.toSet().size)

        // Malformed / null / blank JSON must safely return emptyList
        assertTrue(FeedItemKeys.parseFeedArticleContent(null).isEmpty())
        assertTrue(FeedItemKeys.parseFeedArticleContent("").isEmpty())
        assertTrue(FeedItemKeys.parseFeedArticleContent("null").isEmpty())
        assertTrue(FeedItemKeys.parseFeedArticleContent("{broken json").isEmpty())
    }

    @Test
    fun calculateArticleHeaderItemSize_matchesArticleItemSlotCount() {
        val minimal = testFeed(id = "1")
        assertEquals(2, FeedViewModel.calculateArticleHeaderItemSize(minimal, 0))
        // header + 3 articles + bottom = 5
        assertEquals(5, FeedViewModel.calculateArticleHeaderItemSize(minimal, 3))

        val withTitleAndCover = testFeed(
            id = "2",
            title = "长文标题",
            messageCover = "https://image.coolapk.com/cover.jpg",
        )
        // header + title + cover + 2 articles + bottom = 6
        assertEquals(6, FeedViewModel.calculateArticleHeaderItemSize(withTitleAndCover, 2))

        val full = testFeed(
            id = "3",
            title = "完整长文",
            messageCover = "https://image.coolapk.com/cover.jpg",
            targetRow = HomeFeedResponse.TargetRow("t1", null, "数码", "/t/1", "topic", "topic"),
        )
        // header + title + cover + 4 articles + bottom + rows = 9
        assertEquals(9, FeedViewModel.calculateArticleHeaderItemSize(full, 4))
    }
}
