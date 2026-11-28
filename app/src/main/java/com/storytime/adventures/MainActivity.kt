package com.storytime.adventures

import android.app.Activity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.*
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var voiceReady = false
    private var autoReading = false
    private var currentPage = 0
    private var pageImage: GifPageView? = null
    private var pageText: TextView? = null
    private var pageLabel: TextView? = null
    private var progress: SeekBar? = null
    private var readButton: Button? = null
    private var pageContainer: View? = null
    private val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())

    private val pages = listOf(
        "It was a bright and beautiful morning in the Emerald Jungle. Rex, a young green dinosaur with a big explorer's hat, stepped outside his cozy cave. His best friend Tilly the Triceratops was waiting beside the waterfall. ‘Come on!’ she called. ‘The jungle sounds different today!’",
        "A deep rumble rolled beneath their feet. Birds burst from the treetops, and far away, a puff of dark smoke rose above Mount Ember. Rex swallowed. ‘That mountain has been quiet for years,’ he said. Tilly nodded. ‘We should find out if everyone is safe.’",
        "Before they left, the friends packed berries, water, a rope, and a little brass compass. Rex checked the backpack twice. Tilly brought her strongest wooden walking stick. ‘Explorers help each other,’ she said. ‘And they never leave a friend behind.’",
        "At the edge of the jungle, they met Pip, a tiny pterosaur who was flapping anxiously beside a fallen branch. ‘My little brother is missing!’ Pip cried. ‘The rumbling frightened him, and he flew toward the old blue cave.’ Rex promised they would help search.",
        "The path to the cave crossed a river on an old rope bridge. The boards wobbled, and the water rushed far below. Rex felt nervous, so Tilly crossed first and showed him where to put his feet. Step by careful step, they reached the other side together.",
        "Near the cave, they found tiny clawprints in the soft mud. The prints led between two enormous ferns and into a cool, shadowy tunnel. A faint blue glow shimmered on the walls. ‘Stay close,’ whispered Tilly. Rex switched on his little explorer lantern.",
        "Deep inside, a crystal-blue egg rested in a nest of soft moss. Beside it sat Pip's little brother, Piko, shivering but unharmed. ‘I was looking for a shiny stone,’ he explained. ‘Then the cave shook and I couldn't find my way out.’ Rex smiled with relief.",
        "Just then, another rumble shook dust from the ceiling. A crack appeared in the cave wall, and a few pebbles tumbled down. ‘We need to get everyone outside,’ Tilly said. Rex gently helped Piko onto his back while Tilly carried the glowing egg in her padded pack.",
        "The tunnel split into three passages. Rex looked at the compass, but its needle spun in circles near the blue crystal. Piko noticed a tiny breeze brushing his cheek. ‘Air is coming from that tunnel!’ he chirped. They followed the breeze toward a pale patch of daylight.",
        "The passage opened onto a ledge above a deep ravine. Their old bridge was too far away, and a fresh crack had split the ledge behind them. Tilly spotted thick vines hanging from a tree. ‘We can make a safe swing if we tie them together,’ she said.",
        "Rex held the vines steady while Tilly tied strong knots. Piko flew across first and found a sturdy tree on the other side. One at a time, Rex and Tilly crossed carefully. When Rex slipped, Tilly held the vine tight until he found his footing again.",
        "Beyond the ravine, the friends saw why Mount Ember was rumbling. A stream of hot stones had blocked the spring that fed the jungle river. Without the water, the plants and animals downstream would soon be in trouble. The blue egg began to glow brighter in Tilly's pack.",
        "A gentle voice seemed to whisper from the crystal egg. It was not magic words, but a soft humming that matched the bubbling spring. Piko remembered an old story: blue cave crystals could show hidden paths when they were near clean water. ‘Maybe it can help us find another way!’ he said.",
        "They followed the humming to a narrow crack beside the blocked spring. Through it, Rex could see water trapped behind a wall of fallen rocks. The opening was too small for him, but Tilly's little horns and Piko's wings could reach the loose branches and stones near the top.",
        "Working as a team, they moved small stones one by one. Rex used a strong branch as a lever, Tilly pushed from the side, and Piko carried away the smallest pieces. It was slow work. Whenever one friend grew tired, the others encouraged them to keep going.",
        "At last, a clear trickle slipped through the rocks. Then another. With a cheerful rush, the spring burst into its old channel. Cool water flowed down the hillside, filling the stream and sparkling in the sunlight. The jungle below began to sing with frogs and happy birds.",
        "The rumbling faded. Mount Ember was settling, and the animals were safe. Pip and Piko hugged each other tightly. ‘You found my brother and saved our spring!’ Pip said. Rex shook his head. ‘We did it together. Every one of us helped.’",
        "The jungle animals gathered beside the waterfall for a celebration. They brought sweet fruit, bright flowers, and smooth stones painted like stars. The wise old ankylosaur presented Rex, Tilly, Pip, and Piko with tiny explorer badges for their courage and teamwork.",
        "As evening painted the clouds orange and pink, Rex and Tilly watched the river sparkle below. Rex placed his badge beside his compass. ‘Today I learned that being brave doesn't mean never feeling scared,’ he said. ‘It means helping your friends even when you are.’",
        "That night, the Emerald Jungle glowed beneath a sky full of stars. Piko was safe at home, the spring was flowing, and the blue egg rested peacefully in its cave. Rex closed his eyes with a smile. Tomorrow would bring another mystery—but whatever happened, they would face it together. The End."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        showHome()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            voiceReady = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
            tts?.setSpeechRate(0.90f)
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onError(utteranceId: String?) {
                    runOnUiThread { autoReading = false; updateReadButton() }
                }
                override fun onDone(utteranceId: String?) {
                    if (utteranceId?.startsWith("auto_") == true) {
                        runOnUiThread {
                            if (autoReading) {
                                if (currentPage < pages.lastIndex) {
                                    mainHandler.postDelayed({
                                        if (autoReading) {
                                            currentPage++
                                            animateToPage(currentPage, true)
                                        }
                                    }, 450)
                                } else {
                                    autoReading = false
                                    updateReadButton()
                                    Toast.makeText(this@MainActivity, "The adventure is complete!", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }
                }
            })
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun panel(color: Int, radius: Float = 22f): GradientDrawable = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius.toInt()).toFloat()
        setStroke(dp(1), Color.argb(35, 70, 40, 10))
    }

    private fun makeButton(label: String, color: Int, action: () -> Unit): Button = Button(this).apply {
        text = label; textSize = 14f; isAllCaps = false; setTextColor(Color.WHITE)
        background = panel(color, 16f); setPadding(dp(8), dp(5), dp(8), dp(5))
        setOnClickListener { action() }
    }

    private fun baseScreen(): LinearLayout {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(18))
            setBackgroundColor(Color.rgb(244, 235, 210))
        }
        scroll.addView(root)
        setContentView(scroll)
        return root
    }

    private fun addLabel(parent: LinearLayout, value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).also {
        it.text = value; it.textSize = size; it.setTextColor(color); it.gravity = Gravity.CENTER
        it.setPadding(dp(8), dp(8), dp(8), dp(8))
        if (bold) it.setTypeface(null, Typeface.BOLD)
        parent.addView(it, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    }

    private fun showHome() {
        stopNarration()
        val root = baseScreen()
        addLabel(root, "📖 STORYTIME ADVENTURES", 27f, Color.rgb(94, 48, 20), true)
        addLabel(root, "A 3D-style illustrated dinosaur adventure", 17f, Color.rgb(90, 90, 70), true)
        val cover = GifPageView(this, 0).apply { background = panel(Color.WHITE); setPadding(dp(4), dp(4), dp(4), dp(4)) }
        root.addView(cover, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(280)))
        addLabel(root, "THE GREAT JUNGLE MYSTERY", 22f, Color.rgb(65, 95, 55), true)
        addLabel(root, "20 story pages • 20 illustrated scenes • Read aloud • Automatic page turns", 15f, Color.DKGRAY)
        root.addView(makeButton("📚  OPEN THE ADVENTURE", Color.rgb(42, 135, 83)) { currentPage = 0; showStory() }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(58)))
        addLabel(root, "This first rebuilt edition includes one complete original dinosaur story. More story worlds can be added after this version is working.", 14f, Color.GRAY)
    }

    private fun showStory() {
        val root = baseScreen()
        addLabel(root, "THE GREAT JUNGLE MYSTERY", 22f, Color.rgb(91, 54, 22), true)
        pageLabel = addLabel(root, "Page ${currentPage + 1} of ${pages.size}", 15f, Color.rgb(90, 85, 70), true)
        pageContainer = FrameLayout(this).apply {
            background = panel(Color.WHITE, 18f)
            clipToOutline = true
        }
        pageImage = GifPageView(this, currentPage)
        (pageContainer as FrameLayout).addView(pageImage, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        root.addView(pageContainer, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(300)))
        pageText = TextView(this).apply {
            text = pages[currentPage]; textSize = 19f; setTextColor(Color.rgb(52, 42, 30)); gravity = Gravity.CENTER
            setPadding(dp(18), dp(18), dp(18), dp(18)); background = panel(Color.rgb(255, 250, 235), 18f)
            setLineSpacing(dp(4).toFloat(), 1.05f)
        }
        val textParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        textParams.topMargin = dp(10); root.addView(pageText, textParams)
        progress = SeekBar(this).apply { max = pages.lastIndex; progress = currentPage; setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, value: Int, fromUser: Boolean) { if (fromUser) { autoReading = false; tts?.stop(); currentPage = value; updatePageContent(false) } }
            override fun onStartTrackingTouch(seekBar: SeekBar?) { if (autoReading) stopNarration() }
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        }) }
        root.addView(progress)
        val row1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; weightSum = 3f }
        readButton = makeButton("▶ Read All", Color.rgb(36, 139, 82)) { startNarration() }
        row1.addView(readButton, LinearLayout.LayoutParams(0, dp(54), 1f))
        row1.addView(makeButton("Ⅱ Pause", Color.rgb(45, 105, 170)) { pauseNarration() }, LinearLayout.LayoutParams(0, dp(54), 1f))
        row1.addView(makeButton("■ Stop", Color.rgb(175, 65, 50)) { stopNarration() }, LinearLayout.LayoutParams(0, dp(54), 1f))
        root.addView(row1)
        val row2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; weightSum = 3f }
        row2.addView(makeButton("◀ Previous", Color.rgb(95, 105, 130)) { if (currentPage > 0) { stopNarration(); currentPage--; animateToPage(currentPage, false) } }, LinearLayout.LayoutParams(0, dp(54), 1f))
        row2.addView(makeButton("Next ▶", Color.rgb(42, 125, 85)) { if (currentPage < pages.lastIndex) { stopNarration(); currentPage++; animateToPage(currentPage, false) } else showFinished() }, LinearLayout.LayoutParams(0, dp(54), 1f))
        row2.addView(makeButton("↻ Restart", Color.rgb(135, 85, 155)) { stopNarration(); currentPage = 0; animateToPage(0, false) }, LinearLayout.LayoutParams(0, dp(54), 1f))
        root.addView(row2)
        root.addView(makeButton("⌂ Story Library", Color.rgb(110, 75, 45)) { showHome() }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(50)))
        updatePageContent(false)
    }

    private fun updatePageContent(animate: Boolean) {
        pageLabel?.text = "Page ${currentPage + 1} of ${pages.size}"
        pageText?.text = pages[currentPage]
        progress?.progress = currentPage
        pageImage?.setPage(currentPage)
    }

    private fun animateToPage(target: Int, speakAfter: Boolean) {
        val container = pageContainer
        if (container == null) { showStory(); if (speakAfter) speakCurrentAuto(); return }
        container.animate().cancel()
        container.cameraDistance = 12000f * resources.displayMetrics.density
        container.animate().rotationY(-78f).alpha(0.65f).setDuration(150).setInterpolator(AccelerateDecelerateInterpolator()).withEndAction {
            updatePageContent(true)
            container.rotationY = 78f
            container.animate().rotationY(0f).alpha(1f).setDuration(190).setInterpolator(AccelerateDecelerateInterpolator()).withEndAction {
                if (speakAfter && autoReading) speakCurrentAuto()
            }.start()
        }.start()
    }

    private fun startNarration() {
        if (!voiceReady) { Toast.makeText(this, "The reading voice is still loading. Try again in a moment.", Toast.LENGTH_SHORT).show(); return }
        if (currentPage == pages.lastIndex) currentPage = 0
        autoReading = true; updateReadButton(); updatePageContent(false); speakCurrentAuto()
    }

    private fun speakCurrentAuto() {
        if (!autoReading || !voiceReady) return
        tts?.speak(pages[currentPage], TextToSpeech.QUEUE_FLUSH, null, "auto_$currentPage")
    }

    private fun pauseNarration() {
        if (autoReading) { autoReading = false; tts?.stop(); updateReadButton() }
        else if (voiceReady) { autoReading = true; updateReadButton(); speakCurrentAuto() }
    }

    private fun stopNarration() {
        autoReading = false; tts?.stop(); updateReadButton()
    }

    private fun updateReadButton() { readButton?.text = if (autoReading) "▶ Reading…" else "▶ Read All" }

    private fun showFinished() {
        stopNarration()
        val root = baseScreen()
        addLabel(root, "⭐ THE END! ⭐", 32f, Color.rgb(170, 90, 25), true)
        val art = GifPageView(this, 19)
        root.addView(art, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(300)))
        addLabel(root, "You finished the Great Jungle Mystery! Rex and his friends learned that courage is helping one another.", 20f, Color.rgb(65, 80, 55), true)
        root.addView(makeButton("Read the story again", Color.rgb(42, 135, 83)) { currentPage = 0; showStory() }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(55)))
        root.addView(makeButton("Back to Library", Color.rgb(110, 75, 45)) { showHome() }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(55)))
    }

    override fun onDestroy() {
        autoReading = false; tts?.stop(); tts?.shutdown(); mainHandler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private class GifPageView(context: android.content.Context, initialPage: Int) : View(context) {
        private val movie: Movie? = try { context.resources.openRawResource(R.raw.dino_story).use { Movie.decodeStream(it) } } catch (_: Exception) { null }
        private var page = initialPage.coerceIn(0, 19)
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        fun setPage(value: Int) { page = value.coerceIn(0, 19); invalidate() }
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val m = movie ?: return
            val frameW = m.width().toFloat(); val frameH = m.height().toFloat()
            if (frameW <= 0 || frameH <= 0) return
            val scale = minOf(width / frameW, height / frameH)
            val save = canvas.save()
            canvas.translate((width - frameW * scale) / 2f, (height - frameH * scale) / 2f)
            canvas.scale(scale, scale)
            m.setTime(page * 500)
            m.draw(canvas, 0f, 0f, paint)
            canvas.restoreToCount(save)
        }
    }
}
