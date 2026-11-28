
package com.storytime.adventures

import android.app.Activity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.view.Gravity
import android.widget.*
import java.util.Locale
import kotlin.random.Random

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var voiceReady = false
    private var currentPage = 0
    private var currentStory: Story? = null

    private val categories = listOf(
        "Dinosaurs", "Monster Trucks", "Superheroes",
        "Rescue Vehicles", "Pirates", "Space Adventures",
        "Wild Animals", "Dragons"
    )

    data class Story(
        val title: String,
        val category: String,
        val hero: String,
        val pages: List<String>
    )

    private data class World(
        val hero: String,
        val friend: String,
        val place: String,
        val problem: String,
        val special: String,
        val reward: String
    )

    private val worlds = mapOf(
        "Dinosaurs" to World(
            "Rex the young dinosaur", "Tilly the Triceratops",
            "the Emerald Jungle", "a mysterious rumbling beneath the mountain",
            "a glowing blue dinosaur egg", "the Great Jungle Explorer medal"
        ),
        "Monster Trucks" to World(
            "Crusher the blue monster truck", "Mighty Mia the pink truck",
            "Thunder Valley", "a broken bridge blocking the big race",
            "a powerful golden engine part", "the Friendship Racing Trophy"
        ),
        "Superheroes" to World(
            "Captain Comet", "Spark the brave sidekick",
            "the amazing city of Starville", "a giant machine making the city lose its power",
            "a mysterious crystal of courage", "the Golden Hero Badge"
        ),
        "Rescue Vehicles" to World(
            "Rescue Rex the fire truck", "Officer Olive the police car",
            "the busy town of Sunnyville", "a storm that has trapped people and animals",
            "a powerful rescue beacon", "the Brave Helper Medal"
        ),
        "Pirates" to World(
            "Captain Finn", "First Mate Penny",
            "the sparkling Seven Seas", "a treasure map with a missing piece",
            "an ancient golden compass", "the Pirate Explorer's Treasure"
        ),
        "Space Adventures" to World(
            "Commander Leo", "Zippy the friendly robot",
            "the Galaxy of Wonders", "a planet whose stars have mysteriously disappeared",
            "a magical star crystal", "the Galactic Explorer Award"
        ),
        "Wild Animals" to World(
            "Leo the young lion", "Maya the clever elephant",
            "the Great Wild Savannah", "a dried-up watering hole",
            "a hidden underground spring", "the Wildlife Guardian Medal"
        ),
        "Dragons" to World(
            "Ember the little dragon", "Willow the forest fairy",
            "the Enchanted Dragon Kingdom", "a magical storm covering the kingdom",
            "a rainbow fire crystal", "the Dragon Guardian Crown"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        showHome()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            voiceReady = result == TextToSpeech.LANG_AVAILABLE ||
                result == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
                result == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
        }
    }

    private fun background(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = 28f
        }
    }

    private fun addText(
        parent: LinearLayout,
        value: String,
        size: Float,
        color: Int = Color.BLACK,
        bold: Boolean = false
    ): TextView {
        val view = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            setPadding(14, 12, 14, 12)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
        parent.addView(view)
        return view
    }

    private fun addButton(
        parent: LinearLayout,
        value: String,
        color: Int,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = value
            textSize = 16f
            setTextColor(Color.WHITE)
            background = background(color)
            setPadding(12, 10, 12, 10)
            setOnClickListener { action() }
        }
        parent.addView(button)
    }

    private fun newScreen(): LinearLayout {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 24)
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
        addText(root,
            "Pick a world. A brand-new adventure is waiting!",
            17f)

        categories.forEach { category ->
            addButton(root, category, Color.rgb(65, 135, 185)) {
                createStory(category)
            }
        }

        addButton(root, "🎲 Surprise Me!", Color.rgb(130, 85, 180)) {
            createStory(categories.random())
        }

        addText(root,
            "Every adventure has 20 illustrated pages!",
            16f, Color.rgb(50, 100, 75), true)
    }

    private fun createStory(category: String) {
        stopReading()
        val world = worlds[category] ?: return
        val pages = buildPages(world)
        val titles = listOf(
            "The Great Jungle Mystery",
            "The Amazing Rescue Mission",
            "The Secret of the Hidden Valley",
            "The Adventure of a Lifetime",
            "The Mystery of the Magic Crystal",
            "The Great Friendship Quest",
            "The Wonderful Discovery",
            "The Secret Treasure Adventure"
        )
        currentStory = Story(
            titles.random(),
            category,
            world.hero,
            pages
        )
        currentPage = 0
        showPage()
    }

    private fun buildPages(w: World): List<String> {
        val names = listOf(
            "Rex", "Mia", "Sam", "Charlie", "Alex",
            "Max", "Buddy", "Jamie", "Riley", "Finn"
        )
        val places = listOf(
            "a sparkling river", "a mysterious cave",
            "a field of giant flowers", "a tall rocky hill",
            "an ancient stone tower", "a winding forest trail"
        )
        val surprises = listOf(
            "a family of tiny creatures who needed help",
            "a secret door hidden behind a waterfall",
            "a strange set of footprints in the soft ground",
            "a beautiful glowing object tucked beneath a rock",
            "a friendly stranger with an important message",
            "a trail of sparkling stones leading into the distance"
        )
        val name = names.random()
        val place = places.random()
        val surprise = surprises.random()

        return listOf(
            "It was a bright and beautiful morning in ${w.place}. ${w.hero} stretched, yawned, and looked out at the wonderful world. Today felt different. Something exciting was about to happen!",
            "${w.hero} was getting ready for a peaceful day when a loud sound echoed across the land. BOOOOM! The ground shook gently. Birds flew into the sky, and everyone stopped to listen.",
            "Just then, ${w.friend} hurried over. \"Did you hear that?\" asked ${w.friend}. \"I think something is happening near ${place}!\" The two friends decided they had to investigate.",
            "They packed some snacks, water, and a few useful supplies. ${w.hero} checked everything twice. \"A good adventurer is always prepared,\" ${w.hero} said with a grin.",
            "On the way, they discovered ${surprise}. It was not something they saw every day! They looked at each other with wide eyes. What could it mean?",
            "A little creature appeared from behind a bush. It looked worried. \"Please help us!\" it called. \"Something terrible has happened, and we don't know what to do!\"",
            "${w.hero} knelt down to listen carefully. The creature explained that ${w.problem}. The friends knew they had found the reason for the strange noise.",
            "\"We can help,\" said ${w.friend}. \"But we will need a clever plan.\" They studied the area and noticed three possible paths. Each path had its own challenge.",
            "They chose the path that looked safest. Along the way, they crossed a wobbly bridge, climbed over rocks, and squeezed through a narrow passage. They helped each other every step of the way.",
            "Suddenly, they heard a rustling sound. Something moved behind a large tree! ${w.hero} took a deep breath. A moment later, a harmless little animal popped out and gave them a funny look.",
            "The animal led them to a hidden clearing. In the middle was ${w.special}. It glimmered in the sunlight. \"This must be important,\" whispered ${w.friend}.",
            "Before they could pick it up, a new challenge appeared. The ground was covered with slippery mud, and the special object was on the other side. They needed to think carefully.",
            "${w.hero} had an idea. They gathered sturdy branches and smooth stones. Working together, they made a safe path across the muddy ground. It took patience, but their plan worked!",
            "At last, they reached the special object. But it was not enough to simply take it. They had to figure out how it could help everyone. They examined it from every side.",
            "A tiny message was hidden nearby. It said, \"The greatest strength is helping one another.\" ${w.hero} smiled. The answer was clear: the object had to be used to solve the problem together.",
            "The friends returned to the place where the trouble began. They carefully used what they had discovered. At first, nothing happened. Then a soft glow appeared, followed by a wonderful rumbling sound.",
            "The problem began to disappear! Everyone cheered as the land became safe and beautiful again. The little creature danced with happiness. \"You did it! You saved our home!\"",
            "${w.hero} and ${w.friend} were tired, but their hearts felt bigger than ever. They shared their snacks with their new friends and listened to stories about the place.",
            "As the sun began to set, everyone gathered for a celebration. There was music, laughter, and plenty of delicious treats. ${w.hero} received ${w.reward}, but the best reward was seeing everyone smile.",
            "That night, ${w.hero} looked up at the stars. What an adventure it had been! There would always be new places to explore and new friends to help. And tomorrow, another amazing adventure could begin!"
        ).map { it.replace("Rex", name) }
    }

    private fun showPage() {
        val story = currentStory ?: return
        stopReading()
        val root = newScreen()

        addText(root, story.category.uppercase(),
            15f, Color.rgb(100, 110, 130), true)
        addText(root, story.title,
            25f, Color.rgb(50, 75, 140), true)
        addText(root,
            "Page ${currentPage + 1} of ${story.pages.size}",
            16f, Color.GRAY)

        val illustration = StoryIllustrationView(
            this, story.category, currentPage
        )
        root.addView(
            illustration,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 360
            )
        )

        val pageText = TextView(this).apply {
            text = story.pages[currentPage]
            textSize = 21f
            setTextColor(Color.rgb(45, 45, 45))
            gravity = Gravity.CENTER
            setPadding(22, 25, 22, 25)
            background = background(Color.WHITE)
            setLineSpacing(8f, 1.1f)
        }
        root.addView(
            pageText,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        addButton(root, "🔊 READ THIS PAGE",
            Color.rgb(65, 155, 100)) {
            speak(story.pages[currentPage])
        }
        addButton(root, "▶ READ THE WHOLE STORY",
            Color.rgb(45, 125, 90)) {
            speakWholeStory(story)
        }
        addButton(root, "⏹ STOP READING",
            Color.rgb(190, 85, 65)) {
            stopReading()
        }
        addButton(root, "⬅ PREVIOUS PAGE",
            Color.rgb(65, 135, 185)) {
            if (currentPage > 0) {
                currentPage--
                showPage()
            }
        }
        addButton(root, "NEXT PAGE ➡",
            Color.rgb(65, 135, 185)) {
            if (currentPage < story.pages.lastIndex) {
                currentPage++
                showPage()
            } else {
                showFinished()
            }
        }
        addButton(root, "🏠 STORY LIBRARY",
            Color.rgb(130, 85, 180)) {
            showHome()
        }
    }

    private fun speak(text: String) {
        if (voiceReady) {
            tts?.speak(
                text,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "story_page"
            )
        } else {
            Toast.makeText(this,
                "The reading voice is not ready yet.",
                Toast.LENGTH_SHORT).show()
        }
    }

    private fun speakWholeStory(story: Story) {
        if (!voiceReady) return
        stopReading()
        story.pages.forEachIndexed { index, page ->
            tts?.speak(
                page,
                if (index == 0) TextToSpeech.QUEUE_FLUSH
                else TextToSpeech.QUEUE_ADD,
                null,
                "story_$index"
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
            32f, Color.rgb(220, 100, 35), true)
        addText(root,
            "You finished a whole 20-page adventure!",
            22f, Color.rgb(50, 75, 140), true)
        addText(root,
            "Every great explorer knows that the next adventure is never far away.",
            19f)
        addButton(root, "🎲 ANOTHER ADVENTURE",
            Color.rgb(65, 155, 100)) {
            showHome()
        }
    }

    override fun onDestroy() {
        stopReading()
        tts?.shutdown()
        super.onDestroy()
    }

    private class StoryIllustrationView(
        context: android.content.Context,
        private val category: String,
        private val page: Int
    ) : View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        private fun color(c: Int) {
            paint.color = c
            paint.style = Paint.Style.FILL
        }

        private fun circle(
            canvas: Canvas, x: Float, y: Float,
            radius: Float, c: Int
        ) {
            color(c)
            canvas.drawCircle(x, y, radius, paint)
        }

        private fun oval(
            canvas: Canvas, left: Float, top: Float,
            right: Float, bottom: Float, c: Int
        ) {
            color(c)
            canvas.drawOval(
                RectF(left, top, right, bottom), paint
            )
        }

        private fun rect(
            canvas: Canvas, left: Float, top: Float,
            right: Float, bottom: Float, c: Int,
            radius: Float = 0f
        ) {
            color(c)
            canvas.drawRoundRect(
                RectF(left, top, right, bottom),
                radius, radius, paint
            )
        }

        private fun line(
            canvas: Canvas, x1: Float, y1: Float,
            x2: Float, y2: Float, c: Int, width: Float
        ) {
            color(c)
            paint.strokeWidth = width
            paint.strokeCap = Paint.Cap.ROUND
            canvas.drawLine(x1, y1, x2, y2, paint)
        }

        private fun text(
            canvas: Canvas, value: String,
            x: Float, y: Float, size: Float, c: Int
        ) {
            color(c)
            paint.textSize = size
            paint.typeface = Typeface.create(
                "sans-serif-rounded", Typeface.BOLD
            )
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(value, x, y, paint)
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            if (w <= 0 || h <= 0) return

            color(Color.rgb(135, 205, 245))
            canvas.drawRect(0f, 0f, w, h, paint)

            circle(canvas, w * .82f, h * .17f, 34f,
                Color.rgb(255, 220, 90))
            circle(canvas, w * .18f, h * .18f, 20f, Color.WHITE)
            circle(canvas, w * .23f, h * .16f, 25f, Color.WHITE)
            circle(canvas, w * .28f, h * .19f, 18f, Color.WHITE)

            val hill = Path().apply {
                moveTo(0f, h * .72f)
                quadTo(w * .35f, h * .42f, w * .60f, h * .72f)
                quadTo(w * .82f, h * .52f, w, h * .70f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            color(Color.rgb(95, 185, 105))
            canvas.drawPath(hill, paint)

            rect(canvas, 0f, h * .83f, w, h,
                Color.rgb(85, 155, 75))

            drawPageDetail(canvas, w, h)

            when {
                category.contains("Dinosaur") -> drawDinosaur(canvas, w, h)
                category.contains("Truck") -> drawTruck(canvas, w, h)
                category.contains("Superhero") -> drawHero(canvas, w, h)
                category.contains("Rescue") -> drawRescue(canvas, w, h)
                category.contains("Pirate") -> drawShip(canvas, w, h)
                category.contains("Space") -> drawRocket(canvas, w, h)
                category.contains("Wild") -> drawLion(canvas, w, h)
                category.contains("Dragon") -> drawDragon(canvas, w, h)
            }

            text(canvas, "ADVENTURE ${page + 1}",
                w / 2f, h - 15f, 15f, Color.WHITE)
        }

        private fun drawPageDetail(c: Canvas, w: Float, h: Float) {
            val x = w * .18f
            val y = h * .72f

            when (page % 5) {
                0 -> {
                    for (i in 0..3) {
                        circle(c, x + i * 17f, y - i * 17f,
                            7f, Color.rgb(110, 85, 55))
                    }
                }
                1 -> {
                    oval(c, w * .72f, h * .48f,
                        w * .96f, h * .82f,
                        Color.rgb(75, 65, 65))
                    oval(c, w * .77f, h * .55f,
                        w * .91f, h * .80f,
                        Color.rgb(35, 40, 55))
                }
                2 -> {
                    for (i in 0..4) {
                        rect(c, x + i * 16f, y + 5,
                            x + 14f + i * 16f, y + 18,
                            Color.rgb(130, 75, 35), 3f)
                    }
                    line(c, x, y, x + 80, y,
                        Color.rgb(90, 55, 30), 5f)
                }
                3 -> {
                    val crystal = Path().apply {
                        moveTo(w * .78f, h * .55f)
                        lineTo(w * .88f, h * .69f)
                        lineTo(w * .82f, h * .84f)
                        lineTo(w * .72f, h * .69f)
                        close()
                    }
                    color(Color.rgb(100, 235, 245))
                    c.drawPath(crystal, paint)
                    circle(c, w * .82f, h * .69f,
                        34f, Color.argb(65, 255, 255, 255))
                }
                4 -> {
                    for (i in 0..5) {
                        val sx = w * (.15f + i * .14f)
                        val sy = h * (.35f + (i % 2) * .12f)
                        text(c, "★", sx, sy, 25f, Color.YELLOW)
                    }
                }
            }
        }

        private fun drawDinosaur(c: Canvas, w: Float, h: Float) {
            val x = w * .5f
            val y = h * .62f
            oval(c, x - 85, y - 38, x + 65, y + 45,
                Color.rgb(65, 165, 85))
            oval(c, x + 35, y - 105, x + 105, y - 30,
                Color.rgb(65, 165, 85))
            line(c, x + 15, y - 45, x + 60, y - 95,
                Color.rgb(65, 165, 85), 30f)
            line(c, x - 65, y + 25, x - 70, y + 85,
                Color.rgb(40, 120, 65), 22f)
            line(c, x + 25, y + 25, x + 30, y + 85,
                Color.rgb(40, 120, 65), 22f)
            line(c, x - 80, y - 5, x - 145, y - 45,
                Color.rgb(65, 165, 85), 20f)
            for (i in 0..4) {
                val sx = x - 45 + i * 25f
                val spike = Path().apply {
                    moveTo(sx, y - 30)
                    lineTo(sx + 12, y - 58)
                    lineTo(sx + 23, y - 28)
                    close()
                }
                color(Color.rgb(245, 155, 65))
                c.drawPath(spike, paint)
            }
            circle(c, x + 85, y - 78, 6f, Color.BLACK)
            oval(c, x + 76, y - 48, x + 105, y - 38,
                Color.rgb(245, 120, 110))
        }

        private fun drawTruck(c: Canvas, w: Float, h: Float) {
            val x = w * .5f
            val y = h * .62f
            rect(c, x - 120, y - 55, x + 105, y + 28,
                Color.rgb(40, 105, 220), 22f)
            rect(c, x + 35, y - 105, x + 115, y - 25,
                Color.rgb(35, 135, 235), 15f)
            rect(c, x + 48, y - 93, x + 100, y - 55,
                Color.rgb(170, 225, 250), 8f)
            circle(c, x - 65, y + 35, 34f, Color.BLACK)
            circle(c, x + 70, y + 35, 34f, Color.BLACK)
            circle(c, x - 65, y + 35, 15f, Color.LTGRAY)
            circle(c, x + 70, y + 35, 15f, Color.LTGRAY)
            text(c, "GO!", x - 10, y - 4, 28f, Color.YELLOW)
        }

        private fun drawHero(c: Canvas, w: Float, h: Float) {
            val x = w * .5f
            val y = h * .57f
            oval(c, x - 40, y - 110, x + 40, y - 30,
                Color.rgb(245, 190, 135))
            oval(c, x - 48, y - 125, x + 48, y - 85,
                Color.rgb(40, 55, 95))
            rect(c, x - 55, y - 35, x + 55, y + 95,
                Color.rgb(220, 55, 65), 25f)
            val cape = Path().apply {
                moveTo(x - 45, y - 20)
                lineTo(x - 105, y + 115)
                lineTo(x + 105, y + 115)
                lineTo(x + 45, y - 20)
                close()
            }
            color(Color.rgb(45, 85, 190))
            c.drawPath(cape, paint)
            circle(c, x, y + 12, 23f, Color.YELLOW)
            text(c, "S", x, y + 22, 28f, Color.RED)
            line(c, x - 25, y + 85, x - 40, y + 140,
                Color.rgb(35, 55, 100), 20f)
            line(c, x + 25, y + 85, x + 40, y + 140,
                Color.rgb(35, 55, 100), 20f)
        }

        private fun drawRescue(c: Canvas, w: Float, h: Float) {
            drawTruck(c, w, h)
            val x = w * .5f
            val y = h * .62f
            rect(c, x - 5, y - 85, x + 25, y - 55,
                Color.WHITE, 5f)
            circle(c, x + 10, y - 70, 13f, Color.RED)
            rect(c, x - 115, y - 48, x + 100, y - 38,
                Color.YELLOW, 4f)
        }

        private fun drawShip(c: Canvas, w: Float, h: Float) {
            val x = w * .5f
            val y = h * .65f
            val hull = Path().apply {
                moveTo(x - 130, y)
                lineTo(x + 130, y)
                lineTo(x + 90, y + 65)
                lineTo(x - 90, y + 65)
                close()
            }
            color(Color.rgb(120, 65, 35))
            c.drawPath(hull, paint)
            line(c, x, y, x, y - 145,
                Color.rgb(95, 65, 40), 9f)
            val sail = Path().apply {
                moveTo(x + 5, y - 135)
                lineTo(x + 100, y - 25)
                lineTo(x + 5, y - 25)
                close()
            }
            color(Color.WHITE)
            c.drawPath(sail, paint)
            val sail2 = Path().apply {
                moveTo(x - 5, y - 120)
                lineTo(x - 85, y - 30)
                lineTo(x - 5, y - 30)
                close()
            }
            color(Color.rgb(235, 65, 65))
            c.drawPath(sail2, paint)
            text(c, "☠", x, y + 42, 28f, Color.WHITE)
        }

        private fun drawRocket(c: Canvas, w: Float, h: Float) {
            val x = w * .5f
            val y = h * .52f
            val body = Path().apply {
                moveTo(x, y - 145)
                quadTo(x + 75, y - 70, x + 55, y + 85)
                lineTo(x - 55, y + 85)
                quadTo(x - 75, y - 70, x, y - 145)
                close()
            }
            color(Color.WHITE)
            c.drawPath(body, paint)
            circle(c, x, y - 25, 27f, Color.rgb(60, 145, 220))
            rect(c, x - 48, y + 55, x - 85, y + 110,
                Color.rgb(220, 65, 65), 12f)
            rect(c, x + 48, y + 55, x + 85, y + 110,
                Color.rgb(220, 65, 65), 12f)
            val flame = Path().apply {
                moveTo(x - 28, y + 85)
                lineTo(x, y + 165)
                lineTo(x + 28, y + 85)
                close()
            }
            color(Color.rgb(255, 165, 35))
            c.drawPath(flame, paint)
            circle(c, x - 115, y - 95, 5f, Color.WHITE)
            circle(c, x + 120, y - 125, 7f, Color.WHITE)
        }

        private fun drawLion(c: Canvas, w: Float, h: Float) {
            val x = w * .5f
            val y = h * .59f
            circle(c, x, y - 45, 88f, Color.rgb(190, 105, 35))
            circle(c, x, y - 45, 62f, Color.rgb(245, 190, 95))
            circle(c, x - 22, y - 65, 7f, Color.BLACK)
            circle(c, x + 22, y - 65, 7f, Color.BLACK)
            oval(c, x - 25, y - 45, x + 25, y - 20,
                Color.rgb(100, 55, 35))
            oval(c, x - 60, y + 20, x + 60, y + 110,
                Color.rgb(210, 145, 65))
            line(c, x - 35, y + 90, x - 45, y + 135,
                Color.rgb(150, 90, 40), 18f)
            line(c, x + 35, y + 90, x + 45, y + 135,
                Color.rgb(150, 90, 40), 18f)
        }

        private fun drawDragon(c: Canvas, w: Float, h: Float) {
            val x = w * .5f
            val y = h * .60f
            oval(c, x - 80, y - 35, x + 70, y + 55,
                Color.rgb(70, 175, 105))
            circle(c, x + 75, y - 65, 48f,
                Color.rgb(70, 175, 105))
            val wing = Path().apply {
                moveTo(x - 35, y - 10)
                lineTo(x - 130, y - 105)
                lineTo(x - 105, y + 5)
                close()
            }
            color(Color.rgb(115, 210, 145))
            c.drawPath(wing, paint)
            line(c, x - 35, y + 35, x - 45, y + 100,
                Color.rgb(45, 125, 75), 20f)
            line(c, x + 35, y + 35, x + 45, y + 100,
                Color.rgb(45, 125, 75), 20f)
            circle(c, x + 90, y - 75, 6f, Color.BLACK)
            val horn = Path().apply {
                moveTo(x + 45, y - 100)
                lineTo(x + 35, y - 135)
                lineTo(x + 65, y - 105)
                close()
            }
            color(Color.rgb(255, 220, 100))
            c.drawPath(horn, paint)
        }
    }
}
