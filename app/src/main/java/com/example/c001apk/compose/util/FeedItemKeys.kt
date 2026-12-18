package com.example.c001apk.compose.util

import com.example.c001apk.compose.logic.model.FeedArticleContentBean
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.lang.ref.WeakReference

object FeedItemKeys {

    private val SHARED_GSON = Gson()
    private val SUPPORTED_ARTICLE_TYPES = setOf("text", "image", "shareUrl")
    private const val KEY_CACHE_CAPACITY = 16
    private val keyCacheLock = Any()
    private val keyCache = ArrayDeque<Pair<WeakReference<List<HomeFeedResponse.Data>>, List<String>>>(KEY_CACHE_CAPACITY)
    private val DEDUP_ID_FALLBACK_TYPES = setOf(
        "feed",
        "feed_reply",
        "notification",
        "message",
        "collection",
        "user",
        "apk",
        "product",
        "topic",
    )

    /**
     * Returns cached collision-free LazyColumn/LazyGrid keys for an immutable response list snapshot,
     * avoiding repeated HashMap allocations when LazyListScope re-evaluates during scroll/footer changes.
     */
    fun getCachedUniqueItemKeys(items: List<HomeFeedResponse.Data>): List<String> {
        synchronized(keyCacheLock) {
            val iterator = keyCache.iterator()
            while (iterator.hasNext()) {
                val entry = iterator.next()
                val cachedList = entry.first.get()
                if (cachedList == null) {
                    iterator.remove()
                } else if (cachedList === items && entry.second.size == items.size) {
                    return entry.second
                }
            }
        }
        val computed = buildUniqueItemKeys(items)
        synchronized(keyCacheLock) {
            if (keyCache.size >= KEY_CACHE_CAPACITY) {
                keyCache.removeFirst()
            }
            keyCache.addLast(WeakReference(items) to computed)
        }
        return computed
    }

    /**
     * Generates deterministic, collision-free LazyColumn/LazyGrid keys for heterogeneous Coolapk items.
     */
    fun buildUniqueItemKeys(items: List<HomeFeedResponse.Data>): List<String> {
        val seen = HashMap<String, Int>(items.size)
        return items.mapIndexed { index, item ->
            val baseId = item.entityId?.takeIf { it.isNotBlank() }
                ?: item.id?.takeIf { it.isNotBlank() }
                ?: item.url?.takeIf { it.isNotBlank() }
            val rawKey = if (baseId != null) {
                "${item.entityType.orEmpty()}_${baseId}_${item.dateline ?: 0L}_${item.fuid.orEmpty()}_${item.likeUid.orEmpty()}"
            } else {
                "${item.entityType.orEmpty()}_${item.entityTemplate.orEmpty()}_$index"
            }
            val count = seen[rawKey] ?: 0
            seen[rawKey] = count + 1
            if (count == 0) rawKey else "${rawKey}#$count"
        }
    }

    /**
     * Deduplicates feed/list responses by non-blank entityId (or entityType+id for known record types),
     * while preserving anonymous card items (e.g. titleCard / iconLinkGridCard) whose entityId is null.
     */
    fun deduplicateFeedItems(items: List<HomeFeedResponse.Data>): List<HomeFeedResponse.Data> {
        if (items.size <= 1) return items
        val seen = HashSet<String>(items.size)
        val result = ArrayList<HomeFeedResponse.Data>(items.size)
        for (item in items) {
            val entityId = item.entityId?.takeIf { it.isNotBlank() }
            val dedupKey = when {
                entityId != null -> "eid:$entityId"
                !item.id.isNullOrBlank() && item.entityType in DEDUP_ID_FALLBACK_TYPES ->
                    "id:${item.entityType.orEmpty()}:${item.id}"
                else -> null
            }
            if (dedupKey == null || seen.add(dedupKey)) {
                result.add(item)
            }
        }
        return result
    }

    /**
     * Parses Coolapk article JSON (`message_raw_output`) safely, filters supported block types,
     * and guarantees every item receives a non-null, non-blank, unique LazyColumn key even when
     * Gson's UnsafeAllocator leaves the Kotlin default `key` field as null.
     */
    fun parseFeedArticleContent(rawOutput: String?, gson: Gson = SHARED_GSON): List<FeedArticleContentBean> {
        if (rawOutput.isNullOrBlank() || rawOutput == "null") return emptyList()
        val parsedList = runCatching {
            val listType = object : TypeToken<List<FeedArticleContentBean?>?>() {}.type
            gson.fromJson<List<FeedArticleContentBean?>>(rawOutput, listType)
        }.getOrNull().orEmpty()

        val seenKeys = HashSet<String>()
        return parsedList.asSequence()
            .filterNotNull()
            .filter { it.type in SUPPORTED_ARTICLE_TYPES }
            .mapIndexed { index, item ->
                val ensured = item.ensureKey(index)
                val baseKey = ensured.resolvedKey(index)
                if (seenKeys.add(baseKey)) {
                    ensured
                } else {
                    val uniqueKey = "${baseKey}_$index"
                    seenKeys.add(uniqueKey)
                    ensured.copy(key = uniqueKey)
                }
            }
            .toList()
    }
}
