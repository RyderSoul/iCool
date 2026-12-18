package com.example.c001apk.compose.util

import org.junit.Assert.assertEquals
import org.junit.Test

class EmojiTextWatcherTest {

    @Test
    fun computeEmojiBounds_scalesRegularEmojiAndBadgesProportionally() {
        assertEquals(Pair(56, 56), EmojiTextWatcher.computeEmojiBounds("[哈哈哈]", 40f))
        assertEquals(Pair(84, 84), EmojiTextWatcher.computeEmojiBounds("[哈哈哈]", 60f))

        assertEquals(Pair(80, 40), EmojiTextWatcher.computeEmojiBounds("[楼主]", 40f))
        assertEquals(Pair(120, 60), EmojiTextWatcher.computeEmojiBounds("[置顶]", 60f))
        assertEquals(Pair(100, 50), EmojiTextWatcher.computeEmojiBounds("[层主]", 50f))
    }

    @Test
    fun findEmojiMatches_identifiesKnownCoolapkEmojisAndSkipsUnknown() {
        val text = "你好[哈哈哈]和[未知表情]以及[滑稽]!"
        val matches = EmojiTextWatcher.findEmojiMatches(text, 0, text.length)
        assertEquals(
            listOf(
                Triple(2, 7, "[哈哈哈]"),
                Triple(16, 20, "[滑稽]"),
            ),
            matches,
        )
    }

    @Test
    fun findAccentMatches_identifiesMentionsAndTopics() {
        val text = "回复 @cool_user-1 聊聊 #数码科技# 吧"
        val matches = EmojiTextWatcher.findAccentMatches(text, 0, text.length)
        assertEquals(2, matches.size)
        assertEquals("@cool_user-1", text.substring(matches[0].first, matches[0].second))
        assertEquals("#数码科技#", text.substring(matches[1].first, matches[1].second))
    }
}
