package com.example.c001apk.compose.ui.feed.reply

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Outline
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.View.OnTouchListener
import android.view.View.VISIBLE
import android.view.ViewOutlineProvider
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.ActivityOptionsCompat
import androidx.core.graphics.ColorUtils
import androidx.core.view.HapticFeedbackConstantsCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsAnimationCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.ImageViewCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager2.widget.ViewPager2
import coil.load
import com.example.c001apk.compose.BuildConfig
import com.example.c001apk.compose.R
import com.example.c001apk.compose.ThemeMode
import com.example.c001apk.compose.ThemeType
import com.example.c001apk.compose.constant.Constants
import com.example.c001apk.compose.databinding.ActivityReplyBinding
import com.example.c001apk.compose.databinding.ItemCaptchaBinding
import com.example.c001apk.compose.logic.datastore.UserPreferencesCompat
import com.example.c001apk.compose.logic.model.OSSUploadPrepareModel
import com.example.c001apk.compose.logic.repository.UserPreferencesRepository
import com.example.c001apk.compose.ui.feed.reply.emoji.EmojiPagerAdapter
import com.example.c001apk.compose.ui.theme.DarkIosColors
import com.example.c001apk.compose.ui.theme.IosColors
import com.example.c001apk.compose.ui.theme.LightIosColors
import com.example.c001apk.compose.ui.theme.PureBlackIosColors
import com.example.c001apk.compose.util.CookieUtil
import com.example.c001apk.compose.util.CookieUtil.materialYou
import com.example.c001apk.compose.util.EmojiTextWatcher
import com.example.c001apk.compose.util.EmojiUtils
import com.example.c001apk.compose.util.EmojiUtils.coolBList
import com.example.c001apk.compose.util.EmojiUtils.emojiList
import com.example.c001apk.compose.util.FastDeleteAtUserKeyListener
import com.example.c001apk.compose.util.OSSUtil
import com.example.c001apk.compose.util.OSSUtil.toHex
import com.example.c001apk.compose.util.OnTextInputListener
import com.example.c001apk.compose.util.OssUploadUtil.ossUpload
import com.example.c001apk.compose.util.dp
import com.example.c001apk.compose.util.makeToast
import com.example.c001apk.compose.view.SmoothInputLayout
import com.google.android.material.color.DynamicColors
import com.google.android.material.color.MaterialColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import kotlin.math.abs


/*
* Copyright (C) 2018 AlexMofer
*
* Licensed under the Apache License, Version 2.0 (the "License");
* you may not use this file except in compliance with the License.
* You may obtain a copy of the License at
*
*      http://www.apache.org/licenses/LICENSE-2.0
*
* Unless required by applicable law or agreed to in writing, software
* distributed under the License is distributed on an "AS IS" BASIS,
* WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
* See the License for the specific language governing permissions and
* limitations under the License.
*/ /**
 * 输入面板
 */

@AndroidEntryPoint
class ReplyActivity : AppCompatActivity(),
    View.OnClickListener, OnTouchListener, SmoothInputLayout.OnVisibilityChangeListener,
    SmoothInputLayout.OnKeyboardChangeListener {

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    private lateinit var binding: ActivityReplyBinding
    private val viewModel by viewModels<ReplyViewModel>()
    private val type: String? by lazy { intent.getStringExtra("type") }
    private val rid: String? by lazy { intent.getStringExtra("rid") }
    private val username: String? by lazy { intent.getStringExtra("username") }

    private val targetType: String? by lazy { intent.getStringExtra("targetType") }
    private val targetId: String? by lazy { intent.getStringExtra("targetId") }
    private val title: String? by lazy { intent.getStringExtra("title") }

    private val imm by lazy {
        getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    }
    private var currentIos: IosColors = if (CookieUtil.isDarkMode) DarkIosColors else LightIosColors
    private var currentAccentArgb: Int = currentIos.accentGreen.toArgb()
    private val indicatorDividers = ArrayList<View>()
    private val recentList = ArrayList<List<Pair<String, Int>>>()
    private val list = listOf(recentList, emojiList, coolBList)
    private lateinit var pickMultipleMedia: ActivityResultLauncher<PickVisualMediaRequest>
    private var uriList: MutableList<Uri> = ArrayList()
    private var imageList = ArrayList<OSSUploadPrepareModel>()
    private var typeList = ArrayList<String>()
    private var md5List = ArrayList<ByteArray?>()
    private var dialog: AlertDialog? = null
    private var emojiTextWatcher: EmojiTextWatcher? = null
    private lateinit var atTopicResultLauncher: ActivityResultLauncher<Intent>
    private var isFromAt = false
    private var lastLeftInset = 0
    private var lastTopInset = 0
    private var lastRightInset = 0
    private var lastNavBottomInset = 0
    private var lastImeBottomInset = 0
    private var lastImeVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        delegate.localNightMode = if (CookieUtil.isDarkMode) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }
        if (materialYou)
            DynamicColors.applyToActivityIfAvailable(this)
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding = ActivityReplyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel.type = type
        viewModel.rid = rid

        initView()
        setupWindowInsets()
        initEditText()
        initPage()
        initEmojiPanel()
        applyIosSheetColors(currentIos, currentAccentArgb)
        initObserve()
        initPhotoPick()
        initAtUser()
    }

    private fun initAtUser() {
        atTopicResultLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult())
            { result: ActivityResult ->
                if (result.resultCode == RESULT_OK) {
                    val list = result.data?.getStringExtra("data")
                    if (isFromAt) {
                        isFromAt = false
                        with(binding.editText.selectionStart) {
                            binding.editText.editableText.replace(this - 1, this, list)
                        }
                    } else {
                        binding.editText.editableText.append(list)
                    }
                }
            }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch(Dispatchers.Main) {
            delay(150)
            showInput()
        }
    }


    private fun initPhotoPick() {
        pickMultipleMedia =
            registerForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(9)) { uris ->
                if (uris.isNotEmpty()) {
                    val remaining = (9 - uriList.size).coerceAtLeast(0)
                    if (remaining == 0) {
                        Toast.makeText(this, "最多选择 9 张图片", Toast.LENGTH_SHORT).show()
                        return@registerForActivityResult
                    }
                    if (uris.size > remaining) {
                        Toast.makeText(this, "最多选择 9 张图片", Toast.LENGTH_SHORT).show()
                    }
                    val targetUris = uris.take(remaining)
                    lifecycleScope.launch {
                        runCatching {
                            val preparedList = OSSUtil.prepareImagesForUpload(contentResolver, targetUris)
                            if (preparedList.isEmpty()) {
                                makeToast("无法读取所选图片信息")
                                return@launch
                            }
                            val thumbRadiusPx = 10.dp.toFloat()
                            preparedList.forEach { prepared ->
                                val md5Hex = prepared.md5.toHex()
                                val mime = prepared.mimeType
                                val ext = if (mime.startsWith("image/")) mime.substring(6) else "jpg"

                                typeList.add(mime)
                                md5List.add(prepared.md5)
                                imageList.add(
                                    OSSUploadPrepareModel(
                                        name = "${UUID.randomUUID().toString().replace("-", "")}.$ext",
                                        resolution = "${prepared.width}x${prepared.height}",
                                        md5 = md5Hex,
                                    )
                                )
                                uriList.add(prepared.uri)

                                val safeH = prepared.height.coerceAtLeast(1)
                                val thumbWidth = (56.dp * prepared.width.toFloat() / safeH.toFloat())
                                    .toInt()
                                    .coerceIn(42.dp, 120.dp)
                                val imageView = ImageView(this@ReplyActivity).apply {
                                    scaleType = ImageView.ScaleType.CENTER_CROP
                                    clipToOutline = true
                                    outlineProvider = object : ViewOutlineProvider() {
                                        override fun getOutline(view: View, outline: Outline) {
                                            outline.setRoundRect(0, 0, view.width, view.height, thumbRadiusPx)
                                        }
                                    }
                                    layoutParams = LinearLayout.LayoutParams(thumbWidth, 56.dp).apply {
                                        setMargins(6.dp, 0, 0, 0)
                                    }
                                    setOnClickListener {
                                        val idx = binding.imageLayout.indexOfChild(this)
                                        if (idx in uriList.indices) {
                                            binding.imageLayout.removeViewAt(idx)
                                            uriList.removeAt(idx)
                                            typeList.removeAt(idx)
                                            md5List.removeAt(idx)
                                            imageList.removeAt(idx)
                                            if (uriList.isEmpty()) {
                                                viewModel.replyAndFeedData.remove("pic")
                                            }
                                            binding.imageLayout.isVisible = uriList.isNotEmpty()
                                        }
                                    }
                                }
                                imageView.load(prepared.uri) {
                                    crossfade(true)
                                }
                                binding.imageLayout.addView(imageView)
                            }
                            binding.imageLayout.isVisible = uriList.isNotEmpty()
                        }.onFailure {
                            MaterialAlertDialogBuilder(this@ReplyActivity)
                                .setTitle("获取图片信息失败")
                                .setMessage(it.message)
                                .setPositiveButton("确定", null)
                                .show()
                        }
                    }
                }
                binding.imageLayout.isVisible = uriList.isNotEmpty()
            }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun initView() {
        binding.emojiBtn?.setOnClickListener(this)
        binding.imageBtn.setOnClickListener(this)
        binding.atBtn.setOnClickListener(this)
        binding.tagBtn.setOnClickListener(this)
        binding.atBtn.isVisible = false
        binding.tagBtn.isVisible = false
        binding.keyboardBtn?.setOnClickListener(this)
        binding.checkBox.setOnClickListener(this)
        binding.publish.setOnClickListener(this)
        binding.editText.setOnTouchListener(this)
        binding.out.setOnTouchListener(this)
        (binding.main as? SmoothInputLayout)?.setOnVisibilityChangeListener(this)
        (binding.main as? SmoothInputLayout)?.setOnKeyboardChangeListener(this)
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, windowInsets ->
            val sysBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime())
            val imeVisible = windowInsets.isVisible(WindowInsetsCompat.Type.ime())

            lastLeftInset = sysBars.left
            lastTopInset = sysBars.top
            lastRightInset = sysBars.right
            lastNavBottomInset = sysBars.bottom
            lastImeBottomInset = ime.bottom
            lastImeVisible = imeVisible

            (binding.main as? SmoothInputLayout)?.onImeInsetsChanged(imeVisible, ime.bottom)
            applyCurrentSheetInsets(imeBottomOverride = if (imeVisible) ime.bottom else 0)
            windowInsets
        }

        ViewCompat.setWindowInsetsAnimationCallback(
            binding.root,
            object : WindowInsetsAnimationCompat.Callback(DISPATCH_MODE_CONTINUE_ON_SUBTREE) {
                override fun onProgress(
                    insets: WindowInsetsCompat,
                    runningAnimations: MutableList<WindowInsetsAnimationCompat>,
                ): WindowInsetsCompat {
                    val smooth = binding.main as? SmoothInputLayout
                    val switchingToEmoji = smooth != null &&
                        (smooth.isEmojiPanelOpen || smooth.isPendingEmojiPanel)
                    if (!switchingToEmoji) {
                        val imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
                        applyCurrentSheetInsets(imeBottomOverride = imeBottom)
                    }
                    return insets
                }

                override fun onEnd(animation: WindowInsetsAnimationCompat) {
                    applyCurrentSheetInsets(
                        imeBottomOverride = if (lastImeVisible) lastImeBottomInset else 0
                    )
                }
            }
        )
        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun applyCurrentSheetInsets(imeBottomOverride: Int) {
        val smooth = binding.main as? SmoothInputLayout
        if (smooth != null) {
            val emojiVisible = binding.emojiLayout.isVisible
            val effectiveImeBottom = if (emojiVisible) 0 else imeBottomOverride
            binding.main.setPadding(lastLeftInset, lastTopInset, lastRightInset, effectiveImeBottom)
            val inputBottomPad = if (emojiVisible) {
                0
            } else {
                (lastNavBottomInset - effectiveImeBottom).coerceAtLeast(0)
            }
            binding.inputLayout.setPadding(0, 0, 0, inputBottomPad)
            binding.emojiLayout.setPadding(0, 0, 0, lastNavBottomInset)
        } else {
            binding.main.setPadding(lastLeftInset, lastTopInset, lastRightInset, imeBottomOverride)
            val bottomPad = (lastNavBottomInset - imeBottomOverride).coerceAtLeast(0)
            binding.bottomLayout?.setPadding(0, 0, 0, bottomPad)
        }
    }

    private fun resolveAccentArgb(prefs: UserPreferencesCompat, ios: IosColors): Int {
        if (prefs.materialYou) {
            return MaterialColors.getColor(
                this,
                com.google.android.material.R.attr.colorPrimary,
                ios.accentGreen.toArgb(),
            )
        }
        if (prefs.themeType == ThemeType.Default) {
            return ios.accentGreen.toArgb()
        }
        val idx = ThemeType.entries.indexOf(prefs.themeType)
        val seedLong = Constants.seedColors.getOrNull(idx)
            ?: prefs.seedColor.trim().takeIf { it.length == 6 }?.let { "FF$it".toLongOrNull(16) }
        return seedLong?.toInt() ?: ios.accentGreen.toArgb()
    }

    private fun updatePublishPillStyle() {
        val hasText = binding.editText.text?.toString()?.trim()?.isNotEmpty() == true
        val enabled = hasText && !viewModel.isSubmitting.value && dialog?.isShowing != true
        binding.publish.isClickable = enabled
        val pill = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 999.dp.toFloat()
            setColor(
                if (enabled) currentAccentArgb else currentIos.surfaceElevated.toArgb()
            )
        }
        binding.publish.background = pill
        val onAccentArgb = if (ColorUtils.calculateLuminance(currentAccentArgb) > 0.55) {
            LightIosColors.labelPrimary.toArgb()
        } else {
            currentIos.mediaOverlayContent.toArgb()
        }
        binding.publish.setTextColor(
            if (enabled) onAccentArgb else currentIos.labelTertiary.toArgb()
        )
        updateCounter()
    }

    /** Live "n/500" counter shown inline on the option row (replaces TextInputLayout's own row). */
    private fun updateCounter() {
        val length = binding.editText.text?.length ?: 0
        binding.counter.text = "$length/$MAX_REPLY_LENGTH"
        binding.counter.setTextColor(
            if (length >= MAX_REPLY_LENGTH) currentIos.accentRed.toArgb()
            else currentIos.labelTertiary.toArgb()
        )
    }

    private fun applyIosSheetColors(ios: IosColors, accentArgb: Int, fontScale: Float = 1f) {
        currentIos = ios
        currentAccentArgb = accentArgb

        val sheetCorner = 24.dp.toFloat()
        val sheetBg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(ios.surfaceCard.toArgb())
            cornerRadii = floatArrayOf(
                sheetCorner, sheetCorner,
                sheetCorner, sheetCorner,
                0f, 0f,
                0f, 0f,
            )
            setStroke(1, ios.cardBorder.toArgb())
        }
        if (binding.main is SmoothInputLayout) {
            binding.inputLayout.background = sheetBg
            binding.emojiLayout.setBackgroundColor(ios.surfaceCard.toArgb())
        } else {
            binding.bottomLayout?.background = sheetBg
        }

        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightNavigationBars = !ios.isDark
        }

        binding.title.setTextColor(ios.labelPrimary.toArgb())
        val targetTextSizePx = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP,
            15f * fontScale,
            resources.displayMetrics,
        )
        if (abs(binding.editText.textSize - targetTextSizePx) > 0.1f) {
            binding.editText.setTextSize(TypedValue.COMPLEX_UNIT_PX, targetTextSizePx)
        }
        binding.editText.setTextColor(ios.labelPrimary.toArgb())
        binding.editText.setHintTextColor(ios.labelTertiary.toArgb())
        binding.editText.highlightColor = ColorUtils.setAlphaComponent(accentArgb, 96)
        binding.editText.setPadding(12.dp, 10.dp, 12.dp, 10.dp)
        emojiTextWatcher?.updateEmojiSize(binding.editText.textSize, binding.editText.editableText)
        emojiTextWatcher?.updateAccentColor(accentArgb, binding.editText.editableText)
        // iOS filled field: tinted surface, no outline ring in either state (focus = caret only).
        val fieldRadius = 12.dp.toFloat()
        binding.textInputLayout.apply {
            boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE
            setBoxCornerRadii(fieldRadius, fieldRadius, fieldRadius, fieldRadius)
            boxBackgroundColor = ios.surfaceElevated.toArgb()
            boxStrokeWidth = 0
            boxStrokeWidthFocused = 0
            setBoxStrokeColorStateList(
                ColorStateList(
                    arrayOf(
                        intArrayOf(android.R.attr.state_focused),
                        intArrayOf(),
                    ),
                    intArrayOf(
                        accentArgb,
                        ios.cardBorder.toArgb(),
                    ),
                )
            )
            defaultHintTextColor = ColorStateList.valueOf(ios.labelTertiary.toArgb())
            hintTextColor = ColorStateList.valueOf(accentArgb)
            counterTextColor = ColorStateList.valueOf(ios.labelTertiary.toArgb())
        }
        binding.checkBox.setTextColor(ios.labelSecondary.toArgb())
        binding.checkBox.compoundDrawableTintList = ColorStateList.valueOf(accentArgb)
        binding.grabber?.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 999.dp.toFloat()
            setColor(ios.labelTertiary.toArgb())
        }

        val hairlineColor = ios.separatorHairline.toArgb()
        binding.line?.setBackgroundColor(hairlineColor)
        binding.line2.setBackgroundColor(hairlineColor)
        indicatorDividers.forEach { it.setBackgroundColor(hairlineColor) }

        val iconTint = ColorStateList.valueOf(ios.labelSecondary.toArgb())
        listOfNotNull(
            binding.emojiBtn,
            binding.imageBtn,
            binding.atBtn,
            binding.tagBtn,
            binding.keyboardBtn,
        ).forEach { btn ->
            ImageViewCompat.setImageTintList(btn, iconTint)
        }

        updatePublishPillStyle()
        refreshEmojiTabStyles(binding.emojiPanel.currentItem)
    }

    private fun refreshEmojiTabStyles(selectedPosition: Int) {
        for (i in 0 until binding.indicator.childCount) {
            val child = binding.indicator.getChildAt(i)
            if (child is TextView) {
                val tabIndex = i / 2
                val selected = tabIndex == selectedPosition
                child.background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 999.dp.toFloat()
                    setColor(
                        if (selected) currentIos.surfaceElevated.toArgb() else Color.TRANSPARENT
                    )
                }
                child.setTextColor(
                    if (selected) currentIos.labelPrimary.toArgb()
                    else currentIos.labelSecondary.toArgb()
                )
            }
        }
    }

    private fun initObserve() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                userPreferencesRepository.data.collect { prefs ->
                    val systemNight =
                        (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                            Configuration.UI_MODE_NIGHT_YES
                    val isDark = when (prefs.themeMode) {
                        ThemeMode.ALWAYS_ON -> true
                        ThemeMode.ALWAYS_OFF -> false
                        else -> systemNight
                    }
                    val ios = when {
                        !isDark -> LightIosColors
                        prefs.pureBlack -> PureBlackIosColors
                        else -> DarkIosColors
                    }
                    val fontScale = prefs.fontScale.takeIf { it > 0f } ?: 1f
                    applyIosSheetColors(ios, resolveAccentArgb(prefs, ios), fontScale)
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.isSubmitting.collect {
                    updatePublishPillStyle()
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.CREATED) {
                viewModel.uploadImage.collect { responseData ->
                    responseData?.let {
                        viewModel.replyAndFeedData["pic"] =
                            responseData.fileInfo.joinToString(separator = ",") {
                                responseData.uploadPrepareInfo.uploadImagePrefix + "/" + it.uploadFileName
                            }
                        ossUpload(
                            this@ReplyActivity, responseData, uriList, typeList, md5List,
                            iOnSuccess = {
                                Log.i("OSSUpload", "uploadAllSuccess")
                                if (type == "createFeed")
                                    viewModel.onPostCreateFeed()
                                else
                                    viewModel.onPostReply()
                            },
                            iOnFailure = {
                                Log.i("OSSUpload", "uploadFailed")
                                runOnUiThread {
                                    closeDialog()
                                    Toast.makeText(
                                        this@ReplyActivity,
                                        "图片上传失败",
                                        Toast.LENGTH_SHORT
                                    )
                                        .show()
                                }
                            },
                            closeDialog = {
                                closeDialog()
                            }
                        )
                        viewModel.resetUpload()
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.CREATED) {
                viewModel.recentList.collect {
                    viewModel.size = it.size
                    viewModel.last = it.lastOrNull()?.data
                    if (binding.emojiPanel.currentItem == 0 && recentList.isNotEmpty())
                        return@collect
                    recentList.clear()
                    if (it.isEmpty()) {
                        if (viewModel.isInit) {
                            viewModel.isInit = false
                            binding.emojiPanel.setCurrentItem(1, false)
                        }
                        recentList.add(0, emptyList())
                    } else {
                        recentList.add(0, it.map { item ->
                            Pair(item.data, EmojiUtils.emojiMap[item.data] ?: R.mipmap.ic_launcher)
                        })
                    }
                    binding.emojiPanel.adapter?.notifyItemChanged(0)
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.CREATED) {
                viewModel.postFinished.collect {
                    if (it) {
                        closeDialog()
                        val intent = Intent()
                        if (type == "createFeed") {
                            this@ReplyActivity.makeToast("发布成功")
                        } else {
                            intent.putExtra("response_data", viewModel.responseData)
                        }
                        setResult(RESULT_OK, intent)
                        finish()
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.CREATED) {
                viewModel.captchaImg.collect { img ->
                    img?.let {
                        closeDialog()
                        val binding = ItemCaptchaBinding.inflate(
                            LayoutInflater.from(this@ReplyActivity), null, false
                        )
                        binding.captchaImg.setImageBitmap(img)
                        binding.captchaText.highlightColor = ColorUtils.setAlphaComponent(
                            MaterialColors.getColor(
                                this@ReplyActivity,
                                com.google.android.material.R.attr.colorPrimaryDark,
                                0
                            ), 128
                        )
                        MaterialAlertDialogBuilder(this@ReplyActivity).apply {
                            setView(binding.root)
                            setTitle("安全验证")
                            setNegativeButton("取消", null)
                            setPositiveButton("验证并继续") { _, _ ->
                                viewModel.requestValidateData = HashMap()
                                viewModel.requestValidateData["type"] = "err_request_captcha"
                                viewModel.requestValidateData["code"] =
                                    binding.captchaText.text.toString()
                                viewModel.requestValidateData["mobile"] = ""
                                viewModel.requestValidateData["idcard"] = ""
                                viewModel.requestValidateData["name"] = ""
                                viewModel.onPostRequestValidate()
                            }
                        }.create().apply {
                            window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
                            binding.captchaText.requestFocus()
                        }.show()
                        viewModel.resetCaptcha()
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.CREATED) {
                viewModel.toastText.collect { text ->
                    text?.let {
                        this@ReplyActivity.makeToast(it)
                        viewModel.resetToast()
                        closeDialog()
                    }
                }
            }
        }

    }

    private fun closeDialog() {
        dialog?.dismiss()
        dialog = null
        if (::binding.isInitialized) {
            updatePublishPillStyle()
        }
    }

    private fun initPage() {
        binding.checkBox.text = if (type == "createFeed") "仅自己可见"
        else "回复并转发"
        binding.title.text = if (type == "createFeed") "发布动态"
        else "回复"
        // Replies are short: 3 lines by default (layout). New posts keep a roomier 4-line field.
        if (type == "createFeed" && binding.main is SmoothInputLayout) {
            binding.editText.minLines = 4
            binding.editText.maxLines = 8
        }
        if (type != "createFeed" && !username.isNullOrEmpty())
            binding.editText.hint = "回复: $username"
        binding.publish.isClickable = false
        title?.let {
            binding.editText.editableText.append("#${title}# ")
        }
    }

    private fun initEmojiPanel() {
        for (i in 0..2) {
            binding.indicator.addView(
                TextView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.MATCH_PARENT
                    ).apply {
                        weight = 1f
                        setMargins(4.dp, 5.dp, 4.dp, 5.dp)
                    }
                    gravity = Gravity.CENTER
                    text = listOf("最近", "默认", "酷币")[i]
                    textSize = 13f
                    setOnClickListener {
                        binding.emojiPanel.setCurrentItem(i, false)
                    }
                    if (i == 0 && BuildConfig.DEBUG) {
                        setOnLongClickListener {
                            viewModel.deleteAll()
                            true
                        }
                    }
                }
            )
            if (i != 2) {
                val divider = View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        1,
                        LinearLayout.LayoutParams.MATCH_PARENT
                    ).apply {
                        setMargins(0, 10.dp, 0, 10.dp)
                    }
                    setBackgroundColor(currentIos.separatorHairline.toArgb())
                }
                indicatorDividers.add(divider)
                binding.indicator.addView(divider)
            }
        }
        binding.emojiPanel.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                refreshEmojiTabStyles(position)
            }
        })

        binding.emojiPanel.adapter = EmojiPagerAdapter(
            list,
            onClickEmoji = {
                with(binding.editText) {
                    if (it == "[c001apk]") {
                        onBackSpace()
                    } else {
                        editableText.replace(selectionStart, selectionEnd, it)
                        viewModel.updateRecentEmoji(it)
                    }
                }
            },
            onCountStart = {
                countDownTimer.start()
            },
            onCountStop = {
                countDownTimer.cancel()
            }
        )
    }

    private val countDownTimer: CountDownTimer = object : CountDownTimer(100000, 50) {
        override fun onTick(millisUntilFinished: Long) {
            onBackSpace()
        }

        override fun onFinish() {}
    }

    private fun onBackSpace() {
        dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
        ViewCompat.performHapticFeedback(binding.editText, HapticFeedbackConstantsCompat.CONFIRM)
    }

    private fun initEditText() {
        binding.editText.apply {
            highlightColor = ColorUtils.setAlphaComponent(currentAccentArgb, 96)
            val watcher = EmojiTextWatcher(
                this@ReplyActivity,
                binding.editText.textSize,
                currentAccentArgb,
            ) {
                updatePublishPillStyle()
            }
            emojiTextWatcher = watcher
            addTextChangedListener(watcher)
            addTextChangedListener(OnTextInputListener("@") {
                isFromAt = true
                launchAtTopic("user")
            })
            setOnKeyListener(FastDeleteAtUserKeyListener)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        closeDialog()
        countDownTimer.cancel()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
    }

    private fun showInput() {
        binding.editText.requestFocus()
        binding.editText.requestFocusFromTouch()
        WindowCompat.getInsetsController(window, binding.editText).show(WindowInsetsCompat.Type.ime())
        if (binding.main is SmoothInputLayout)
            (binding.main as? SmoothInputLayout)?.showKeyboard()
        else
            imm.showSoftInput(binding.editText, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun showEmoji() {
        (binding.main as? SmoothInputLayout)?.showEmojiPanel(true)
    }

    @SuppressLint("InflateParams")
    override fun onClick(view: View) {
        when (view.id) {
            R.id.atBtn -> {
                ViewCompat.performHapticFeedback(view, HapticFeedbackConstantsCompat.CONFIRM)
                launchAtTopic("user")
            }

            R.id.tagBtn -> {
                ViewCompat.performHapticFeedback(view, HapticFeedbackConstantsCompat.CONFIRM)
                launchAtTopic("topic")
            }

            R.id.imageBtn -> {
                ViewCompat.performHapticFeedback(view, HapticFeedbackConstantsCompat.CONFIRM)
                launchPick()
            }

            R.id.keyboardBtn -> {
                ViewCompat.performHapticFeedback(view, HapticFeedbackConstantsCompat.CONFIRM)
                with(binding.main as? SmoothInputLayout) {
                    if (binding.emojiLayout.isVisible) {
                        this?.closeEmojiPanel()
                    } else if (this?.isKeyBoardOpen == true) {
                        closeKeyboard(false)
                    } else {
                        showInput()
                    }
                }
            }

            R.id.emojiBtn -> {
                ViewCompat.performHapticFeedback(view, HapticFeedbackConstantsCompat.CONFIRM)
                if (binding.emojiBtn?.isSelected == true) {
                    showInput()
                } else {
                    showEmoji()
                }
            }

            R.id.checkBox ->
                ViewCompat.performHapticFeedback(view, HapticFeedbackConstantsCompat.CONFIRM)

            R.id.publish -> {
                if (viewModel.isSubmitting.value || dialog?.isShowing == true) return
                val messageText = binding.editText.text?.toString().orEmpty()
                if (messageText.trim().isEmpty()) return
                showDialog()
                if (type == "createFeed") {
                    viewModel.replyAndFeedData["id"] = ""
                    viewModel.replyAndFeedData["message"] = messageText
                    viewModel.replyAndFeedData["type"] = "feed"
                    viewModel.replyAndFeedData["status"] =
                        if (binding.checkBox.isChecked) "-1" else "1"

                    targetType?.let {
                        if (it == "apk")
                            viewModel.replyAndFeedData["type"] = "comment"
                        viewModel.replyAndFeedData["targetType"] = it
                    }
                    targetId?.let {
                        viewModel.replyAndFeedData["targetId"] = it
                    }

                    viewModel.replyAndFeedData.remove("pic")
                    if (uriList.isNotEmpty()) {
                        viewModel.onPostOSSUploadPrepare(imageList)
                    } else {
                        viewModel.onPostCreateFeed()
                    }
                } else {
                    viewModel.replyAndFeedData["message"] = messageText
                    viewModel.replyAndFeedData["replyAndForward"] =
                        if (binding.checkBox.isChecked) "1" else "0"
                    viewModel.replyAndFeedData.remove("pic")
                    if (uriList.isNotEmpty()) {
                        viewModel.onPostOSSUploadPrepare(imageList)
                    } else {
                        viewModel.onPostReply()
                    }
                }
            }

        }
    }

    @SuppressLint("InflateParams")
    private fun showDialog() {
        closeDialog()
        dialog = MaterialAlertDialogBuilder(
            this,
            R.style.ThemeOverlay_MaterialAlertDialog_Rounded
        ).apply {
            setView(
                LayoutInflater.from(this@ReplyActivity)
                    .inflate(R.layout.dialog_refresh, null, false)
            )
            setCancelable(false)
        }.create()
        dialog?.show()
        updatePublishPillStyle()
        val decorView: View? = dialog?.window?.decorView
        val paddingTop: Int = decorView?.paddingTop ?: 0
        val paddingBottom: Int = decorView?.paddingBottom ?: 0
        val paddingLeft: Int = decorView?.paddingLeft ?: 0
        val paddingRight: Int = decorView?.paddingRight ?: 0
        val width = 80.dp + paddingLeft + paddingRight
        val height = 80.dp + paddingTop + paddingBottom
        dialog?.window?.setLayout(width, height)
    }

    private fun launchAtTopic(type: String) {
        /* val intent = Intent(this, AtTopicActivity::class.java)
         intent.putExtra("type", type)
         val options = ActivityOptionsCompat.makeCustomAnimation(
             this, R.anim.right_in, R.anim.left_out
         )
         atTopicResultLauncher.launch(intent, options)*/
    }

    private fun launchPick() {
        (binding.main as? SmoothInputLayout)?.closeKeyboard(false)
        val options = ActivityOptionsCompat.makeCustomAnimation(
            this, R.anim.anim_bottom_sheet_slide_up, R.anim.anim_bottom_sheet_slide_down
        )
        try {
            pickMultipleMedia.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                options
            )
        } catch (e: ActivityNotFoundException) {
            makeToast("Activity Not Found")
            e.printStackTrace()
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouch(view: View, motionEvent: MotionEvent): Boolean {
        when (view.id) {
            R.id.out -> {
                finish()
            }
        }
        return false
    }

    override fun onVisibilityChange(visibility: Int) { // 0->visible, 8->gone
        binding.emojiBtn?.isSelected = visibility == VISIBLE
        binding.emojiBtn?.setImageResource(
            if (visibility == VISIBLE) R.drawable.outline_keyboard_show_24
            else R.drawable.outline_emoji_emotions_24
        )
        if (binding.emojiBtn?.isSelected == true)
            binding.keyboardBtn?.setImageResource(R.drawable.outline_keyboard_hide_24)
        if (binding.emojiBtn?.isSelected == false && (binding.main as? SmoothInputLayout)?.isKeyBoardOpen == false)
            binding.keyboardBtn?.setImageResource(R.drawable.outline_keyboard_show_24)
        applyCurrentSheetInsets(
            imeBottomOverride = if (lastImeVisible) lastImeBottomInset else 0
        )
    }

    override fun onKeyboardChanged(open: Boolean) {
        binding.keyboardBtn?.setImageResource(
            if (open || binding.emojiBtn?.isSelected == true) R.drawable.outline_keyboard_hide_24
            else R.drawable.outline_keyboard_show_24
        )
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(
            R.anim.anim_bottom_sheet_slide_up,
            R.anim.anim_bottom_sheet_slide_down
        )
    }

}
private const val MAX_REPLY_LENGTH = 500
