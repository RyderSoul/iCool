package com.example.c001apk.compose.util

import com.example.c001apk.compose.constant.Constants.API_VERSION
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.constant.Constants.VERSION_CODE
import com.example.c001apk.compose.constant.Constants.VERSION_NAME

/**
 * Created by bggRGjQaUbCoE on 2024/6/3
 */
object CookieUtil {

    @Volatile var SESSID = EMPTY_STRING
    @Volatile var isPreGetLoginParam = false
    @Volatile var isGetLoginParam = false
    @Volatile var isTryLogin = false
    @Volatile var isGetCaptcha = false
    @Volatile var isGetSmsLoginParam = false
    @Volatile var isGetSmsToken = false

    @Volatile var atme: Int? = null
    @Volatile var atcommentme: Int? = null
    @Volatile var feedlike: Int? = null
    @Volatile var contacts_follow: Int? = null
    @Volatile var message: Int? = null
    @Volatile var notification: Int = 0

    @Volatile var isLogin = false
    @Volatile var szlmId = EMPTY_STRING
    @Volatile var xAppDevice = EMPTY_STRING
    @Volatile var uid = EMPTY_STRING
    @Volatile var username = EMPTY_STRING
    @Volatile var token = EMPTY_STRING
    @Volatile var userAgent = EMPTY_STRING
    @Volatile var sdkInt = EMPTY_STRING
    @Volatile var versionName = VERSION_NAME
    @Volatile var versionCode = VERSION_CODE
    @Volatile var apiVersion = API_VERSION
    @Volatile var imageQuality = 0
    @Volatile var showEmoji = true
    @Volatile var imageFilter = true
    @Volatile var isDarkMode = false
    @Volatile var showSquare = true
    @Volatile var openInBrowser = false
    @Volatile var recordHistory = true
    @Volatile var materialYou = false

}