package com.example.c001apk.compose.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpannableStringBuilderUtilTest {

    @Test
    fun isPlainText_emptyAndOrdinaryText_returnsTrue() {
        assertTrue(SpannableStringBuilderUtil.isPlainText("", showEmoji = true))
        assertTrue(SpannableStringBuilderUtil.isPlainText("", showEmoji = false))
        assertTrue(SpannableStringBuilderUtil.isPlainText("今天天气不错\n换个行试试 123!", showEmoji = true))
        assertTrue(SpannableStringBuilderUtil.isPlainText("Plain ASCII text with (parens) and ] bracket", showEmoji = true))
    }

    @Test
    fun isPlainText_htmlTagsAndEntities_returnsFalseRegardlessOfShowEmoji() {
        val anchor = """<a class="feed-link-url" href="https://coolapk.com">链接</a>"""
        assertFalse(SpannableStringBuilderUtil.isPlainText(anchor, showEmoji = true))
        assertFalse(SpannableStringBuilderUtil.isPlainText(anchor, showEmoji = false))

        assertFalse(SpannableStringBuilderUtil.isPlainText("a < b", showEmoji = false))
        assertFalse(SpannableStringBuilderUtil.isPlainText("Tom &amp; Jerry", showEmoji = false))
        assertFalse(SpannableStringBuilderUtil.isPlainText("A & B", showEmoji = true))
        assertFalse(SpannableStringBuilderUtil.isPlainText("line1<br/>line2", showEmoji = false))
    }

    @Test
    fun isPlainText_emojiAndBadgeTokens_respectsShowEmojiFlag() {
        assertFalse(SpannableStringBuilderUtil.isPlainText("真不错[哈哈哈]", showEmoji = true))
        assertTrue(SpannableStringBuilderUtil.isPlainText("真不错[哈哈哈]", showEmoji = false))

        assertFalse(SpannableStringBuilderUtil.isPlainText("[楼主] 回复你", showEmoji = true))
        assertTrue(SpannableStringBuilderUtil.isPlainText("[楼主] 回复你", showEmoji = false))

        assertFalse(SpannableStringBuilderUtil.isPlainText("末尾左括号[", showEmoji = true))
        assertTrue(SpannableStringBuilderUtil.isPlainText("末尾左括号[", showEmoji = false))

        assertFalse(SpannableStringBuilderUtil.isPlainText("[置顶]", showEmoji = true))
        assertTrue(SpannableStringBuilderUtil.isPlainText("[置顶]", showEmoji = false))
    }

    @Test
    fun isPlainText_mixedLinkAndEmoji_returnsFalseEvenWhenShowEmojiDisabled() {
        val mixed = """[滑稽] <a href="/u/123">@酷友</a>"""
        assertFalse(SpannableStringBuilderUtil.isPlainText(mixed, showEmoji = true))
        assertFalse(SpannableStringBuilderUtil.isPlainText(mixed, showEmoji = false))
    }
}
