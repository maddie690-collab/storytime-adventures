
package com.storytime.adventures

import android.app.Activity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*
import android.view.ViewGroup
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var voiceReady = false
    private var currentPage = 0
    private var currentStory: Story? = null

    private val stories = listOf(
        Story("Dino's Big Adventure", "🦖", "Dinosaurs",
            listOf(
                "One sunny morning, Rex the little dinosaur woke up in a big green jungle.",
                "Rex heard a strange noise behind a giant tree. What could it be?",
                "It was his friend Triceratops! They decided to explore the jungle together.",
                "They discovered a beautiful waterfall and played in the cool water.",
                "As the sun went down, Rex went home happy. Tomorrow would bring another adventure!"
            )
        ),
        Story("The Monster Truck Race", "🚙", "Trucks",
            listOf(
                "Max was a big blue monster truck with enormous wheels.",
                "Today was the biggest race in town!",
                "Max raced over hills, splashed through mud and jumped over a ramp.",
                "He helped a little truck that got stuck in the mud.",
                "Everyone cheered. Max learned that being a good friend was better than winning!"
            )
        ),
        Story("Super Sam Saves the Day", "🦸", "Superheroes",
            listOf(
                "Sam had a secret. He was a superhero with super strength!",
                "One morning, he heard a kitten crying high up in a tree.",
                "Sam flew up and gently rescued the little kitten.",
                "Everyone clapped and thanked their superhero friend.",
                "Sam smiled. Helping others was his favorite superpower!"
            )
        ),
        Story("Rocket's Space Trip", "🚀", "Space",
            listOf(
                "Billy climbed into his shiny red rocket ship.",
                "Three, two, one... BLAST OFF!",
                "He zoomed past the moon and waved at a friendly alien.",
                "They explored a planet covered in colorful stars.",
                "Billy returned home just in time for bedtime. What a wonderful trip!"
            )
        )
    )

    data class Story(
        val title: String,
        val emoji: String,
        val category: String,
        val pages: List<String>
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        showHome()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            voiceReady = tts?.setLanguage(Locale.US) !=
                TextToSpeech.LANG_MISSING_DATA
        }
    }

    private fun makeBackground(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = 30f
        }
    }

    private fun addText(
        parent: LinearLayout,
        text: String,
        size: Float,
        color: Int = Color.BLACK,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(16, 14, 16, 14)
            parent.addView(this)
        }
    }

    private fun makeButton(
        text: String,
        color: Int,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            background = makeBackground(color)
            setOnClickListener { action() }
        }
    }

    private fun newScreen(): LinearLayout {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 24)
            setBackgroundColor(Color.rgb(255, 248, 230))
        }
        scroll.addView(root)
        setContentView(scroll)
        return root
    }

    private fun showHome() {
        stopReading()
        val root = newScreen()

        addText(root, "🌟 STORYTIME ADVENTURES 🌟",
            25f, Color.rgb(50, 75, 140), true)

        addText(root, "Welcome, Little Explorer!",
            22f, Color.rgb(220, 100, 35), true)

        addText(root, "What adventure should we go on today?",
            17f)

        addText(root, "CHOOSE YOUR WORLD", 19f,
            Color.rgb(50, 75, 140), true)

        val categories = listOf(
            "🦖 Dinosaurs",
            "🚙 Monster Trucks",
            "🦸 Superheroes",
            "🚒 Rescue Vehicles",
            "🏴‍☠️ Pirates",
            "🚀 Space Adventures",
            "🐊 Wild Animals",
            "🐉 Dragons"
        )

        categories.forEach { category ->
            root.addView(makeButton(
                category,
                Color.rgb(65, 135, 185)
            ) {
                showStories(category)
            })
        }

        addText(root, "📚 PICK A STORY", 21f,
            Color.rgb(220, 100, 35), true)

        stories.forEach { story ->
            addText(root, "${story.emoji}  ${story.title}",
                18f, Color.rgb(55, 80, 120), true)

            root.addView(makeButton(
                "READ THIS BOOK",
                Color.rgb(65, 155, 100)
            ) {
                openStory(story)
            })
        }

        root.addView(makeButton(
            "✨ Create a Brand-New Story",
            Color.rgb(130, 85, 180)
        ) {
            showCreateMessage()
        })
    }

    private fun showStories(category: String) {
        val root = newScreen()

        addText(root, category, 26f,
            Color.rgb(50, 75, 140), true)

        val matching = when {
            category.contains("Dinosaur") ->
                stories.filter { it.category == "Dinosaurs" }
            category.contains("Truck") ||
                category.contains("Rescue") ->
                stories.filter { it.category == "Trucks" }
            category.contains("Superhero") ->
                stories.filter { it.category == "Superheroes" }
            category.contains("Space") ->
                stories.filter { it.category == "Space" }
            else -> stories
        }

        matching.forEach { story ->
            addText(root, "${story.emoji} ${story.title}",
                20f, Color.rgb(50, 75, 140), true)
            root.addView(makeButton("Open Book",
                Color.rgb(65, 155, 100)) {
                openStory(story)
            })
        }

        root.addView(makeButton("🏠 Home",
            Color.rgb(65, 135, 185)) {
            showHome()
        })
    }

    private fun openStory(story: Story) {
        currentStory = story
        currentPage = 0
        showPage()
    }

    private fun showPage() {
        val story = currentStory ?: return
        val root = newScreen()

        addText(root, story.emoji, 65f)

        addText(root, story.title, 25f,
            Color.rgb(50, 75, 140), true)

        addText(root,
            "Page ${currentPage + 1} of ${story.pages.size}",
            16f, Color.GRAY)

        val page = TextView(this).apply {
            text = story.pages[currentPage]
            textSize = 23f
            setTextColor(Color.rgb(45, 45, 45))
            gravity = Gravity.CENTER
            setPadding(25, 35, 25, 35)
            background = makeBackground(Color.WHITE)
        }

        root.addView(page,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                300
            ))

        root.addView(makeButton(
            "🔊 READ THIS PAGE",
            Color.rgb(65, 155, 100)
        ) {
            speak(story.pages[currentPage])
        })

        root.addView(makeButton(
            "⏹ Stop Reading",
            Color.rgb(190, 85, 65)
        ) {
            stopReading()
        })

        root.addView(makeButton(
            "⬅ Previous Page",
            Color.rgb(65, 135, 185)
        ) {
            if (currentPage > 0) {
                currentPage--
                showPage()
            }
        })

        root.addView(makeButton(
            "Next Page ➡",
            Color.rgb(65, 135, 185)
        ) {
            if (currentPage < story.pages.size - 1) {
                currentPage++
                showPage()
            } else {
                showFinished()
            }
        })

        root.addView(makeButton(
            "🏠 Back to Library",
            Color.rgb(130, 85, 180)
        ) {
            showHome()
        })
    }

    private fun speak(text: String) {
        if (voiceReady) {
            tts?.speak(
                text,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "story_page"
            )
        }
    }

    private fun stopReading() {
        tts?.stop()
    }

    private fun showFinished() {
        stopReading()
        val root = newScreen()

        addText(root, "⭐ THE END! ⭐",
            30f, Color.rgb(220, 100, 35), true)

        addText(root, "Great job, little explorer!",
            23f)

        addText(root, "Ready for another adventure?",
            20f)

        root.addView(makeButton("📚 Choose Another Book",
            Color.rgb(65, 155, 100)) {
            showHome()
        })
    }

    private fun showCreateMessage() {
        val root = newScreen()

        addText(root, "✨ New Adventures Coming Soon!",
            25f, Color.rgb(130, 85, 180), true)

        addText(root,
            "Soon you will be able to ask for any adventure and AI will create a brand-new illustrated story just for you!",
            20f)

        root.addView(makeButton("Back to Library",
            Color.rgb(65, 135, 185)) {
            showHome()
        })
    }

    override fun onDestroy() {
        stopReading()
        tts?.shutdown()
        super.onDestroy()
    }
}
