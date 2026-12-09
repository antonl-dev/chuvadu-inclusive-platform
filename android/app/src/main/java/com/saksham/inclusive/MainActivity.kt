package com.saksham.inclusive

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var prefs: PrefsManager
    private lateinit var adapter: ResourceAdapter
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var isReadingPage = false

    private var currentCategory = Category.ALL
    private var currentNeed = SupportNeed.ALL
    private var currentQuery = ""

    private lateinit var rootLayout: LinearLayout
    private lateinit var headerLayout: LinearLayout
    private lateinit var a11yToolbar: HorizontalScrollView
    private lateinit var tvTitle: TextView
    private lateinit var tvSubtitle: TextView
    private lateinit var tvResultsCount: TextView
    private lateinit var tvEmpty: TextView
    private lateinit var etSearch: EditText
    private lateinit var btnReadPage: Button
    private lateinit var btnContrast: Button
    private lateinit var btnSimple: Button
    private lateinit var catSavedBtn: Button
    private lateinit var recycler: RecyclerView

    private val languageTags = listOf("en", "hi", "ta")
    private val languageLabels = listOf("English", "हिन्दी", "தமிழ்")

    private val voiceSearchLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull().orEmpty()
            if (spoken.isNotEmpty()) {
                etSearch.setText(spoken)
                etSearch.setSelection(spoken.length)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = PrefsManager(this)
        tts = TextToSpeech(this, this)

        bindViews()
        setupRecycler()
        setupLanguageSpinner()
        setupNeedSpinner()
        setupCategoryButtons()
        setupAccessibilityToolbar()
        setupSearchAndVoice()

        applyThemeColors()
        refreshList()
    }

    private fun bindViews() {
        rootLayout = findViewById(R.id.root_layout)
        headerLayout = findViewById(R.id.header_layout)
        a11yToolbar = findViewById(R.id.a11y_toolbar)
        tvTitle = findViewById(R.id.tv_app_title)
        tvSubtitle = findViewById(R.id.tv_app_subtitle)
        tvResultsCount = findViewById(R.id.tv_results_count)
        tvEmpty = findViewById(R.id.tv_empty)
        etSearch = findViewById(R.id.et_search)
        btnReadPage = findViewById(R.id.btn_read_page)
        btnContrast = findViewById(R.id.btn_contrast)
        btnSimple = findViewById(R.id.btn_simple)
        catSavedBtn = findViewById(R.id.cat_saved)
        recycler = findViewById(R.id.recycler_resources)
    }

    private fun setupRecycler() {
        adapter = ResourceAdapter(
            onListen = { item ->
                val text = "${item.title}. ${item.organisation}. ${item.summary}"
                speak(text)
            },
            onToggleSave = { item ->
                prefs.toggleSaved(item.id)
                refreshList()
            },
            onCall = { phone ->
                startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
            },
            onOpenUrl = { url ->
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        )
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter
    }

    private fun setupLanguageSpinner() {
        val spinner: Spinner = findViewById(R.id.spinner_lang)
        val langAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, languageLabels)
        langAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = langAdapter

        val currentTag = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        val initialIdx = languageTags.indexOfFirst { currentTag.startsWith(it) }.coerceAtLeast(0)
        spinner.setSelection(initialIdx, false)

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                val chosen = languageTags[pos]
                val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                if (!current.startsWith(chosen)) {
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(chosen))
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupNeedSpinner() {
        val spinner: Spinner = findViewById(R.id.spinner_need)
        val labels = listOf(
            getString(R.string.need_all),
            getString(R.string.need_visual),
            getString(R.string.need_hearing),
            getString(R.string.need_mobility),
            getString(R.string.need_cognitive)
        )
        val needs = listOf(
            SupportNeed.ALL,
            SupportNeed.VISUAL,
            SupportNeed.HEARING,
            SupportNeed.MOBILITY,
            SupportNeed.COGNITIVE
        )
        val needAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, labels)
        needAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = needAdapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                currentNeed = needs[pos]
                refreshList()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupCategoryButtons() {
        val mapping = listOf(
            R.id.cat_all to Category.ALL,
            R.id.cat_employment to Category.EMPLOYMENT,
            R.id.cat_education to Category.EDUCATION,
            R.id.cat_skills to Category.SKILLS,
            R.id.cat_schemes to Category.SCHEMES,
            R.id.cat_support to Category.SUPPORT,
            R.id.cat_saved to Category.SAVED
        )
        for ((viewId, cat) in mapping) {
            findViewById<Button>(viewId).setOnClickListener {
                currentCategory = cat
                refreshList()
            }
        }
    }

    private fun setupAccessibilityToolbar() {
        btnReadPage.setOnClickListener {
            if (isReadingPage) {
                tts?.stop()
                isReadingPage = false
                btnReadPage.text = getString(R.string.read_page)
            } else {
                val visible = ResourceRepository.filter(
                    category = currentCategory,
                    need = currentNeed,
                    query = currentQuery,
                    savedIds = prefs.savedIds
                )
                val speech = buildString {
                    append(getString(R.string.showing_count, visible.size))
                    append(". ")
                    visible.take(5).forEach {
                        append("${it.title}. ${it.summary}. ")
                    }
                }
                isReadingPage = true
                btnReadPage.text = getString(R.string.stop_reading)
                speak(speech)
            }
        }

        btnContrast.setOnClickListener {
            prefs.highContrast = !prefs.highContrast
            applyThemeColors()
            refreshList()
        }

        btnSimple.setOnClickListener {
            prefs.simpleView = !prefs.simpleView
            applyThemeColors()
            refreshList()
        }

        findViewById<Button>(R.id.btn_font_dec).setOnClickListener {
            prefs.fontScale = prefs.fontScale - 0.1f
            refreshList()
        }
        findViewById<Button>(R.id.btn_font_reset).setOnClickListener {
            prefs.fontScale = 1.0f
            refreshList()
        }
        findViewById<Button>(R.id.btn_font_inc).setOnClickListener {
            prefs.fontScale = prefs.fontScale + 0.1f
            refreshList()
        }
    }

    private fun setupSearchAndVoice() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentQuery = s?.toString().orEmpty()
                refreshList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        findViewById<Button>(R.id.btn_voice).setOnClickListener {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_prompt))
            }
            if (intent.resolveActivity(packageManager) != null) {
                voiceSearchLauncher.launch(intent)
            } else {
                Toast.makeText(this, R.string.voice_unavailable, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun applyThemeColors() {
        val hc = prefs.highContrast
        val bg = ContextCompat.getColor(this, if (hc) R.color.hc_bg else R.color.bg_default)
        val headerBg = ContextCompat.getColor(this, if (hc) R.color.hc_accent else R.color.primary)
        val headerFg = ContextCompat.getColor(this, if (hc) R.color.hc_accent_text else R.color.primary_text)
        val toolbarBg = ContextCompat.getColor(this, if (hc) R.color.hc_surface else R.color.surface_alt)
        val muted = ContextCompat.getColor(this, if (hc) R.color.hc_accent else R.color.text_muted)

        rootLayout.setBackgroundColor(bg)
        headerLayout.setBackgroundColor(headerBg)
        tvTitle.setTextColor(headerFg)
        tvSubtitle.setTextColor(headerFg)
        tvSubtitle.visibility = if (prefs.simpleView) View.GONE else View.VISIBLE
        a11yToolbar.setBackgroundColor(toolbarBg)
        tvResultsCount.setTextColor(muted)
        tvEmpty.setTextColor(muted)
    }

    private fun refreshList() {
        val saved = prefs.savedIds
        catSavedBtn.text = getString(R.string.cat_saved, saved.size)

        val filtered = ResourceRepository.filter(
            category = currentCategory,
            need = currentNeed,
            query = currentQuery,
            savedIds = saved
        )

        tvResultsCount.text = getString(R.string.showing_count, filtered.size)
        tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        recycler.visibility = if (filtered.isEmpty()) View.GONE else View.VISIBLE

        adapter.update(
            newItems = filtered,
            savedIds = saved,
            highContrast = prefs.highContrast,
            simpleView = prefs.simpleView,
            fontScale = prefs.fontScale
        )
    }

    private fun speak(text: String) {
        if (!ttsReady) return
        val localeTag = AppCompatDelegate.getApplicationLocales().toLanguageTags().ifEmpty { "en" }
        val locale = when {
            localeTag.startsWith("hi") -> Locale("hi", "IN")
            localeTag.startsWith("ta") -> Locale("ta", "IN")
            else -> Locale("en", "IN")
        }
        tts?.language = locale
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "saksham_tts")
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    runOnUiThread {
                        isReadingPage = false
                        btnReadPage.text = getString(R.string.read_page)
                    }
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    runOnUiThread {
                        isReadingPage = false
                        btnReadPage.text = getString(R.string.read_page)
                    }
                }
            })
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
