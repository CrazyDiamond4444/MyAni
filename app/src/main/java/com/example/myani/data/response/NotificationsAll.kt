//package com.example.myani.data.response
//
//data class NotificationsResponse(
//    val data: NotificationsData
//)
//
//data class NotificationsData(
//    val page: Page
//)
//
//data class Page(
//    val notifications: List<NotificationAll>,
//    val pageInfo: PageInfo
//)
//// Base notification sealed class
//sealed class NotificationAll {
//    abstract val id: String
//    abstract val type: NotificationType
//    abstract val createdAt: Long
//}
//
//// Notification types enum
//enum class NotificationType {
//    AIRING,
//    FOLLOWING,
//    ACTIVITY_MESSAGE,
//    ACTIVITY_MENTION,
//    ACTIVITY_REPLY,
//    ACTIVITY_REPLY_SUBSCRIBED,
//    ACTIVITY_LIKE,
//    ACTIVITY_REPLY_LIKE,
//    THREAD_COMMENT_MENTION,
//    THREAD_COMMENT_REPLY,
//    THREAD_COMMENT_SUBSCRIBED,
//    THREAD_COMMENT_LIKE,
//    THREAD_LIKE,
//    RELATED_MEDIA_ADDITION,
//    MEDIA_DATA_CHANGE,
//    MEDIA_MERGE,
//    MEDIA_DELETION
//}
//
//// Specific notification types
//data class AiringNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val contexts: List<String>?,
//    val animeId: Int,
//    val episode: Int,
//    val media: Media?
//) : NotificationAll()
//
//data class FollowingNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val context: String?,
//    val userId: Int,
//    val user: User?
//) : NotificationAll()
//
//data class ActivityMessageNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val context: String?,
//    val activityId: Int,
//    val userId: Int,
//    val user: User?
//) : NotificationAll()
//
//data class ActivityMentionNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val context: String?,
//    val activityId: Int,
//    val userId: Int,
//    val user: User?
//) : NotificationAll()
//
//data class ActivityReplyNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val context: String?,
//    val activityId: Int,
//    val userId: Int,
//    val user: User?
//) : NotificationAll()
//
//data class ActivityReplySubscribedNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val context: String?,
//    val activityId: Int,
//    val userId: Int,
//    val user: User?
//) : NotificationAll()
//
//data class ActivityLikeNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val context: String?,
//    val activityId: Int,
//    val userId: Int,
//    val user: User?
//) : NotificationAll()
//
//data class ActivityReplyLikeNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val context: String?,
//    val activityId: Int,
//    val userId: Int,
//    val user: User?
//) : NotificationAll()
//
//data class ThreadCommentMentionNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val context: String?,
//    val commentId: Int,
//    val thread: Thread?,
//    val userId: Int,
//    val user: User?
//) : NotificationAll()
//
//data class ThreadCommentReplyNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val context: String?,
//    val commentId: Int,
//    val thread: Thread?,
//    val userId: Int,
//    val user: User?
//) : NotificationAll()
//
//data class ThreadCommentSubscribedNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val context: String?,
//    val commentId: Int,
//    val thread: Thread?,
//    val userId: Int,
//    val user: User?
//) : NotificationAll()
//
//data class ThreadCommentLikeNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val context: String?,
//    val commentId: Int,
//    val thread: Thread?,
//    val userId: Int,
//    val user: User?
//) : NotificationAll()
//
//data class ThreadLikeNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val context: String?,
//    val threadId: Int,
//    val userId: Int,
//    val user: User?
//) : NotificationAll()
//
//data class RelatedMediaAdditionNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val context: String?,
//    val mediaId: Int,
//    val media: Media?
//) : NotificationAll()
//
//data class MediaDataChangeNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val context: String?,
//    val mediaId: Int,
//    val reason: String?,
//    val media: Media?
//) : NotificationAll()
//
//data class MediaMergeNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val context: String?,
//    val reason: String?,
//    val mediaId: Int,
//    val media: Media?
//) : NotificationAll()
//
//data class MediaDeletionNotification(
//    override val id: String,
//    override val type: NotificationType,
//    override val createdAt: Long,
//    val context: String?,
//    val reason: String?,
//    val deletedMediaTitle: String?
//) : NotificationAll()
//
//data class MediaTitle(
//    val userPreferred: String?
//)
//
//data class Avatar(
//    val medium: String?
//)
//
//data class Thread(
//    val id: Int,
//    val title: String?
//)
//
//// Converter class
//class NotificationConverter {
//
//    fun convertResponse(jsonString: String): NotificationsResponse {
//        val jsonMap = parseJsonString(jsonString)
//
//        // Handle different JSON structures
//        val data = when {
//            jsonMap.containsKey("data") -> jsonMap["data"] as Map<String, Any>
//            jsonMap.containsKey("Data") -> jsonMap["Data"] as Map<String, Any>
//            else -> throw IllegalArgumentException("JSON doesn't contain 'data' or 'Data' key")
//        }
//
//        val page = data["Page"] as Map<String, Any>
//
//        return NotificationsResponse(
//            data = NotificationsData(
//                page = Page(
//                    notifications = convertNotifications(page["notifications"] as List<Map<String, Any>>),
//                    pageInfo = convertPageInfo(page["pageInfo"] as Map<String, Any>)
//                )
//            )
//        )
//    }
//
//    // Alternative method for single notification from your example format
//    fun convertSingleNotification(jsonString: String): NotificationAll? {
//        val jsonMap = parseJsonString(jsonString)
//        val data = jsonMap["Data"] as? Map<String, Any> ?: return null
//        val notification = data["Notification"] as? Map<String, Any> ?: return null
//
//        // Check which notification type is present
//        val typename = notification["__typename"] as? String
//
//        return when (typename) {
//            "AiringNotification" -> {
//                val airingData = notification["onAiringNotification"] as? Map<String, Any> ?: return null
//                convertSingleAiringNotification(airingData)
//            }
//            "FollowingNotification" -> {
//                val followingData = notification["onFollowingNotification"] as? Map<String, Any> ?: return null
//                convertSingleFollowingNotification(followingData)
//            }
//            "ActivityMessageNotification" -> {
//                val activityData = notification["onActivityMessageNotification"] as? Map<String, Any> ?: return null
//                convertSingleActivityMessageNotification(activityData)
//            }
//            "ActivityReplyNotification" -> {
//                val activityData = notification["onActivityReplyNotification"] as? Map<String, Any> ?: return null
//                convertSingleActivityReplyNotification(activityData)
//            }
//            // Add other cases as needed
//            else -> null
//        }
//    }
//
//    private fun parseJsonString(jsonString: String): Map<String, Any> {
//        // Simple JSON-like string parser for the format you provided
//        // This is a basic implementation - for production use, consider using a proper JSON library
//
//        // Remove outer parentheses if present
//        val cleaned = jsonString.trim().let {
//            if (it.startsWith("Data(") && it.endsWith(")")) {
//                it.substring(5, it.length - 1)
//            } else it
//        }
//
//        return parseObject(cleaned)
//    }
//
//    private fun parseObject(str: String): Map<String, Any> {
//        val result = mutableMapOf<String, Any>()
//        var i = 0
//
//        while (i < str.length) {
//            // Skip whitespace
//            while (i < str.length && str[i].isWhitespace()) i++
//            if (i >= str.length) break
//
//            // Parse key
//            val keyStart = i
//            while (i < str.length && str[i] != '=') i++
//            if (i >= str.length) break
//
//            val key = str.substring(keyStart, i).trim()
//            i++ // skip '='
//
//            // Parse value
//            val value = parseValue(str, i)
//            result[key] = value.first
//            i = value.second
//
//            // Skip comma
//            while (i < str.length && (str[i] == ',' || str[i].isWhitespace())) i++
//        }
//
//        return result
//    }
//
//    private fun parseValue(str: String, startIndex: Int): Pair<Any, Int> {
//        var i = startIndex
//
//        // Skip whitespace
//        while (i < str.length && str[i].isWhitespace()) i++
//        if (i >= str.length) return Pair("", i)
//
//        return when {
//            str[i] == '[' -> parseList(str, i)
//            str[i].isDigit() || str[i] == '-' -> parseNumber(str, i)
//            str.substring(i).startsWith("true") -> Pair(true, i + 4)
//            str.substring(i).startsWith("false") -> Pair(false, i + 5)
//            str.substring(i).startsWith("null") -> Pair(null, i + 4)
//            str[i].isLetter() -> parseObjectOrString(str, i)
//            else -> parseString(str, i)
//        } as Pair<Any, Int>
//    }
//
//    private fun parseList(str: String, startIndex: Int): Pair<List<Any>, Int> {
//        val result = mutableListOf<Any>()
//        var i = startIndex + 1 // skip '['
//
//        while (i < str.length && str[i] != ']') {
//            // Skip whitespace and commas
//            while (i < str.length && (str[i].isWhitespace() || str[i] == ',')) i++
//            if (i >= str.length || str[i] == ']') break
//
//            val value = parseValue(str, i)
//            result.add(value.first)
//            i = value.second
//        }
//
//        return Pair(result, i + 1) // skip ']'
//    }
//
//    private fun parseNumber(str: String, startIndex: Int): Pair<Number, Int> {
//        var i = startIndex
//        val start = i
//
//        if (str[i] == '-') i++
//        while (i < str.length && (str[i].isDigit() || str[i] == '.')) i++
//
//        val numberStr = str.substring(start, i)
//        val number = if (numberStr.contains('.')) {
//            numberStr.toDouble()
//        } else {
//            numberStr.toLong()
//        }
//
//        return Pair(number, i)
//    }
//
//    private fun parseObjectOrString(str: String, startIndex: Int): Pair<Any, Int> {
//        var i = startIndex
//
//        // Look ahead to see if this is an object (has parentheses)
//        var depth = 0
//        var foundParen = false
//        var j = i
//
//        while (j < str.length) {
//            when (str[j]) {
//                '(' -> { depth++; foundParen = true }
//                ')' -> { depth--; if (depth == 0 && foundParen) break }
//                ',' -> if (depth == 0) break
//                else -> {}
//            }
//            j++
//        }
//
//        return if (foundParen) {
//            // Parse as object
//            val objectName = str.substring(i, str.indexOf('(', i))
//            val objectStart = str.indexOf('(', i) + 1
//            val objectEnd = findMatchingParen(str, objectStart - 1)
//            val objectContent = str.substring(objectStart, objectEnd)
//
//            val objectData = parseObject(objectContent)
//            Pair(objectData, objectEnd + 1)
//        } else {
//            // Parse as string until comma or end
//            val start = i
//            while (i < str.length && str[i] != ',' && str[i] != ')' && str[i] != ']') i++
//            Pair(str.substring(start, i).trim(), i)
//        }
//    }
//
//    private fun parseString(str: String, startIndex: Int): Pair<String, Int> {
//        var i = startIndex
//        val start = i
//
//        while (i < str.length && str[i] != ',' && str[i] != ')' && str[i] != ']') i++
//
//        return Pair(str.substring(start, i).trim(), i)
//    }
//
//    private fun findMatchingParen(str: String, startIndex: Int): Int {
//        var depth = 1
//        var i = startIndex + 1
//
//        while (i < str.length && depth > 0) {
//            when (str[i]) {
//                '(' -> depth++
//                ')' -> depth--
//            }
//            i++
//        }
//
//        return i - 1
//    }
//
//    private fun convertSingleAiringNotification(airingData: Map<String, Any>): AiringNotification {
//        return AiringNotification(
//            id = airingData["id"].toString(),
//            type = NotificationType.AIRING,
//            createdAt = (airingData["createdAt"] as Number).toLong(),
//            contexts = airingData["contexts"] as? List<String>,
//            animeId = (airingData["animeId"] as Number).toInt(),
//            episode = (airingData["episode"] as Number).toInt(),
//            media = convertMedia(airingData["media"] as? Map<String, Any>)
//        )
//    }
//
//    private fun convertSingleFollowingNotification(followingData: Map<String, Any>): FollowingNotification {
//        return FollowingNotification(
//            id = followingData["id"].toString(),
//            type = NotificationType.FOLLOWING,
//            createdAt = (followingData["createdAt"] as Number).toLong(),
//            context = followingData["context"] as? String,
//            userId = (followingData["userId"] as Number).toInt(),
//            user = convertUser(followingData["user"] as? Map<String, Any>)
//        )
//    }
//
//    private fun convertSingleActivityMessageNotification(activityData: Map<String, Any>): ActivityMessageNotification {
//        return ActivityMessageNotification(
//            id = activityData["id"].toString(),
//            type = NotificationType.ACTIVITY_MESSAGE,
//            createdAt = (activityData["createdAt"] as Number).toLong(),
//            context = activityData["context"] as? String,
//            activityId = (activityData["activityId"] as Number).toInt(),
//            userId = (activityData["userId"] as Number).toInt(),
//            user = convertUser(activityData["user"] as? Map<String, Any>)
//        )
//    }
//
//    private fun convertSingleActivityReplyNotification(activityData: Map<String, Any>): ActivityReplyNotification {
//        return ActivityReplyNotification(
//            id = activityData["id"].toString(),
//            type = NotificationType.ACTIVITY_REPLY,
//            createdAt = (activityData["createdAt"] as Number).toLong(),
//            context = activityData["context"] as? String,
//            activityId = (activityData["activityId"] as Number).toInt(),
//            userId = (activityData["userId"] as Number).toInt(),
//            user = convertUser(activityData["user"] as? Map<String, Any>)
//        )
//    }
//
//    private fun convertNotifications(notificationsJson: List<Map<String, Any>>): List<NotificationAll> {
//        return notificationsJson.map { notificationJson ->
//            val type = NotificationType.valueOf(notificationJson["type"] as String)
//            val id = notificationJson["id"] as String
//            val createdAt = (notificationJson["createdAt"] as Number).toLong()
//
//            when (type) {
//                NotificationType.AIRING -> AiringNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    contexts = notificationJson["contexts"] as? List<String>,
//                    animeId = (notificationJson["animeId"] as Number).toInt(),
//                    episode = (notificationJson["episode"] as Number).toInt(),
//                    media = convertMedia(notificationJson["media"] as? Map<String, Any>)
//                )
//
//                NotificationType.FOLLOWING -> FollowingNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    context = notificationJson["context"] as? String,
//                    userId = (notificationJson["userId"] as Number).toInt(),
//                    user = convertUser(notificationJson["user"] as? Map<String, Any>)
//                )
//
//                NotificationType.ACTIVITY_MESSAGE -> ActivityMessageNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    context = notificationJson["context"] as? String,
//                    activityId = (notificationJson["activityId"] as Number).toInt(),
//                    userId = (notificationJson["userId"] as Number).toInt(),
//                    user = convertUser(notificationJson["user"] as? Map<String, Any>)
//                )
//
//                NotificationType.ACTIVITY_MENTION -> ActivityMentionNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    context = notificationJson["context"] as? String,
//                    activityId = (notificationJson["activityId"] as Number).toInt(),
//                    userId = (notificationJson["userId"] as Number).toInt(),
//                    user = convertUser(notificationJson["user"] as? Map<String, Any>)
//                )
//
//                NotificationType.ACTIVITY_REPLY -> ActivityReplyNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    context = notificationJson["context"] as? String,
//                    activityId = (notificationJson["activityId"] as Number).toInt(),
//                    userId = (notificationJson["userId"] as Number).toInt(),
//                    user = convertUser(notificationJson["user"] as? Map<String, Any>)
//                )
//
//                NotificationType.ACTIVITY_REPLY_SUBSCRIBED -> ActivityReplySubscribedNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    context = notificationJson["context"] as? String,
//                    activityId = (notificationJson["activityId"] as Number).toInt(),
//                    userId = (notificationJson["userId"] as Number).toInt(),
//                    user = convertUser(notificationJson["user"] as? Map<String, Any>)
//                )
//
//                NotificationType.ACTIVITY_LIKE -> ActivityLikeNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    context = notificationJson["context"] as? String,
//                    activityId = (notificationJson["activityId"] as Number).toInt(),
//                    userId = (notificationJson["userId"] as Number).toInt(),
//                    user = convertUser(notificationJson["user"] as? Map<String, Any>)
//                )
//
//                NotificationType.ACTIVITY_REPLY_LIKE -> ActivityReplyLikeNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    context = notificationJson["context"] as? String,
//                    activityId = (notificationJson["activityId"] as Number).toInt(),
//                    userId = (notificationJson["userId"] as Number).toInt(),
//                    user = convertUser(notificationJson["user"] as? Map<String, Any>)
//                )
//
//                NotificationType.THREAD_COMMENT_MENTION -> ThreadCommentMentionNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    context = notificationJson["context"] as? String,
//                    commentId = (notificationJson["commentId"] as Number).toInt(),
//                    thread = convertThread(notificationJson["thread"] as? Map<String, Any>),
//                    userId = (notificationJson["userId"] as Number).toInt(),
//                    user = convertUser(notificationJson["user"] as? Map<String, Any>)
//                )
//
//                NotificationType.THREAD_COMMENT_REPLY -> ThreadCommentReplyNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    context = notificationJson["context"] as? String,
//                    commentId = (notificationJson["commentId"] as Number).toInt(),
//                    thread = convertThread(notificationJson["thread"] as? Map<String, Any>),
//                    userId = (notificationJson["userId"] as Number).toInt(),
//                    user = convertUser(notificationJson["user"] as? Map<String, Any>)
//                )
//
//                NotificationType.THREAD_COMMENT_SUBSCRIBED -> ThreadCommentSubscribedNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    context = notificationJson["context"] as? String,
//                    commentId = (notificationJson["commentId"] as Number).toInt(),
//                    thread = convertThread(notificationJson["thread"] as? Map<String, Any>),
//                    userId = (notificationJson["userId"] as Number).toInt(),
//                    user = convertUser(notificationJson["user"] as? Map<String, Any>)
//                )
//
//                NotificationType.THREAD_COMMENT_LIKE -> ThreadCommentLikeNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    context = notificationJson["context"] as? String,
//                    commentId = (notificationJson["commentId"] as Number).toInt(),
//                    thread = convertThread(notificationJson["thread"] as? Map<String, Any>),
//                    userId = (notificationJson["userId"] as Number).toInt(),
//                    user = convertUser(notificationJson["user"] as? Map<String, Any>)
//                )
//
//                NotificationType.THREAD_LIKE -> ThreadLikeNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    context = notificationJson["context"] as? String,
//                    threadId = (notificationJson["threadId"] as Number).toInt(),
//                    userId = (notificationJson["userId"] as Number).toInt(),
//                    user = convertUser(notificationJson["user"] as? Map<String, Any>)
//                )
//
//                NotificationType.RELATED_MEDIA_ADDITION -> RelatedMediaAdditionNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    context = notificationJson["context"] as? String,
//                    mediaId = (notificationJson["mediaId"] as Number).toInt(),
//                    media = convertMedia(notificationJson["media"] as? Map<String, Any>)
//                )
//
//                NotificationType.MEDIA_DATA_CHANGE -> MediaDataChangeNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    context = notificationJson["context"] as? String,
//                    mediaId = (notificationJson["mediaId"] as Number).toInt(),
//                    reason = notificationJson["reason"] as? String,
//                    media = convertMedia(notificationJson["media"] as? Map<String, Any>)
//                )
//
//                NotificationType.MEDIA_MERGE -> MediaMergeNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    context = notificationJson["context"] as? String,
//                    reason = notificationJson["reason"] as? String,
//                    mediaId = (notificationJson["mediaId"] as Number).toInt(),
//                    media = convertMedia(notificationJson["media"] as? Map<String, Any>)
//                )
//
//                NotificationType.MEDIA_DELETION -> MediaDeletionNotification(
//                    id = id,
//                    type = type,
//                    createdAt = createdAt,
//                    context = notificationJson["context"] as? String,
//                    reason = notificationJson["reason"] as? String,
//                    deletedMediaTitle = notificationJson["deletedMediaTitle"] as? String
//                )
//            }
//        }
//    }
//
//    private fun convertPageInfo(pageInfoJson: Map<String, Any>): PageInfo {
//        return PageInfo(
//            total = (pageInfoJson["total"] as? Number)?.toInt(),
//            currentPage = (pageInfoJson["currentPage"] as? Number)?.toInt(),
//            lastPage = (pageInfoJson["lastPage"] as? Number)?.toInt(),
//            hasNextPage = pageInfoJson["hasNextPage"] as? Boolean,
//            perPage = (pageInfoJson["perPage"] as? Number)?.toInt()
//        )
//    }
//
//    private fun convertMedia(mediaJson: Map<String, Any>?): Media? {
//        return mediaJson?.let {
//            Media(
//                title = convertMediaTitle(it["title"] as? Map<String, Any>),
//                coverImage = convertCoverImage(it["coverImage"] as? Map<String, Any>),
//                bannerImage = it["bannerImage"] as? String,
//                genres = it["genres"] as? List<String> ?: emptyList(),
//                episodes = (it["episodes"] as? Number)?.toInt(),
//                averageScore = (it["averageScore"] as? Number)?.toInt(),
//                meanScore = (it["meanScore"] as? Number)?.toInt(),
//                id = (it["id"] as? Number)?.toInt(),
//                isAdult = it["isAdult"] as? Boolean ?: false,
//                isFavourite = it["isFavourite"] as? Boolean ?: false,
//                isFavouriteBlocked = it["isFavouriteBlocked"] as? Boolean ?: false,
//                status = it["status"] as? String
//            )
//        }
//    }
//
//    private fun convertMediaTitle(titleJson: Map<String, Any>?): Title? {
//        return titleJson?.let {
//            Title(
//                userPreferred = it["userPreferred"] as? String,
//                english = it["english"] as? String,
//                native = it["native"] as? String,
//                romaji = it["romaji"] as? String
//            )
//        }
//    }
//
//    private fun convertCoverImage(coverImageJson: Map<String, Any>?): CoverImage? {
//        return coverImageJson?.let {
//            CoverImage(
//                medium = it["medium"] as? String,
//                large = it["large"] as? String,
//                color = it["color"] as? String,
//                extraLarge = it["extraLarge"] as? String
//            )
//        }
//    }
//
//    private fun convertUser(userJson: Map<String, Any>?): User? {
//        return userJson?.let {
//            User(
//                name = it["name"] as? String,
//                avatar = convertAvatar(it["avatar"] as? Map<String, Any>),
//                id = (it["id"] as? Number)?.toInt()
//            )
//        }
//    }
//
//    private fun convertAvatar(avatarJson: Map<String, Any>?): CharacterImage? {
//        return avatarJson?.let {
//            CharacterImage(
//                medium = it["medium"] as? String,
//                large = it["large"] as? String
//            )
//        }
//    }
//
//    private fun convertThread(threadJson: Map<String, Any>?): Thread? {
//        return threadJson?.let {
//            Thread(
//                id = (it["id"] as Number).toInt(),
//                title = it["title"] as? String
//            )
//        }
//    }
//}