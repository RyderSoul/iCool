package com.example.c001apk.compose.util

import org.junit.Assert.assertEquals
import org.junit.Test

class ImageShowUtilTest {

    @Test
    fun getImageLp_parsesStandardCoolapkUrl() {
        assertEquals(
            Pair(1080, 1920),
            ImageShowUtil.getImageLp("https://image.coolapk.com/feed/2024/0601/abc@1080x1920.jpg")
        )
    }

    @Test
    fun getImageLp_parsesThumbnailSuffixCorrectly() {
        // Regression test: lastIndexOf('.') previously parsed "1920.jpg.s" as 1 -> Pair(1080, 1)
        assertEquals(
            Pair(1080, 1920),
            ImageShowUtil.getImageLp("https://image.coolapk.com/feed/2024/0601/abc@1080x1920.jpg.s.jpg")
        )
        assertEquals(
            Pair(1440, 3200),
            ImageShowUtil.getImageLp("https://image.coolapk.com/feed/abc@1440x3200.png.s.jpg")
        )
    }

    @Test
    fun getImageLp_ignoresQueryAndFragmentContainingXOrDot() {
        assertEquals(
            Pair(800, 600),
            ImageShowUtil.getImageLp("https://image.coolapk.com/feed/img@800x600.webp?x-oss-process=image/resize,w_400.jpg#1x2")
        )
    }

    @Test
    fun getImageLp_supportsUppercaseXAndMultipleAtSignsAndNoExtension() {
        assertEquals(
            Pair(1920, 1080),
            ImageShowUtil.getImageLp("https://image.coolapk.com/user@test/pic@1920X1080.png")
        )
        assertEquals(
            Pair(640, 480),
            ImageShowUtil.getImageLp("https://image.coolapk.com/feed/img@640x480")
        )
    }

    @Test
    fun getImageLp_invalidZeroNegativeOrPartialDimensions_fallbackAtomicallyToOneByOne() {
        assertEquals(Pair(1, 1), ImageShowUtil.getImageLp(""))
        assertEquals(Pair(1, 1), ImageShowUtil.getImageLp("https://image.coolapk.com/feed/plain.jpg"))
        assertEquals(Pair(1, 1), ImageShowUtil.getImageLp("https://image.coolapk.com/feed/img@0x1920.jpg"))
        assertEquals(Pair(1, 1), ImageShowUtil.getImageLp("https://image.coolapk.com/feed/img@1080x0.jpg"))
        assertEquals(Pair(1, 1), ImageShowUtil.getImageLp("https://image.coolapk.com/feed/img@-100x200.jpg"))
        assertEquals(Pair(1, 1), ImageShowUtil.getImageLp("https://image.coolapk.com/feed/img@1080xbad.jpg"))
        assertEquals(Pair(1, 1), ImageShowUtil.getImageLp("https://image.coolapk.com/feed/img@badx1920.jpg"))
        assertEquals(Pair(1, 1), ImageShowUtil.getImageLp("https://image.coolapk.com/feed/img@x.jpg"))
    }
}
