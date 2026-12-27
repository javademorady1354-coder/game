package ir.javademoradi.gamehouse

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private data class GameCategory(val title: String, val description: String, val emoji: String)
private val categories = listOf(
    GameCategory("حافظه", "بازی‌های تصویری، عددی و واژگانی", "🧠"),
    GameCategory("دقت و تمرکز", "تمرین توجه و پیدا کردن جزئیات", "🎯"),
    GameCategory("کلامی و زبانی", "واژه‌ها، جمله‌سازی و داستان", "💬"),
    GameCategory("سرعت عمل", "چالش‌های واکنش و محاسبه ذهنی", "⚡"),
    GameCategory("خلاقیت و تخیل", "ایده‌پردازی و نگاه تازه", "💡"),
    GameCategory("گروهی و اجتماعی", "بازی‌های جمعی و همکاری", "🤝"),
    GameCategory("رشد فردی و اخلاقی", "همدلی و تصمیم‌گیری", "🌱"),
    GameCategory("آموزشی", "ریاضی، علوم، قرآن و دانش", "📚"),
    GameCategory("هوش منطقی و استدلالی", "الگوها و معماهای منطقی", "🔎"),
    GameCategory("هوش ریاضی و محاسباتی", "رابطه‌ها و محاسبات", "➗"),
    GameCategory("هوش دیداری و فضایی", "شکل‌ها و تجسم فضایی", "🧩"),
    GameCategory("تفکر راهبردی و حل مسئله", "برنامه‌ریزی، شطرنج و دوز", "♟️"),
    GameCategory("هوش شنیداری", "آواها، صداها و ریتم", "🎵"),
    GameCategory("هوش هیجانی و ارتباطی", "شناخت احساسات و ارتباط", "❤️"),
    GameCategory("مطالعه و تندخوانی", "درک مطلب و خواندن هدفمند", "📖")
)
private val symbols = listOf("🍎", "🚀", "🌟", "🐳", "🎈", "🍀", "🦋", "⚽", "🎨", "🌈", "🐱", "🍉")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MindHouseApp() }
    }
}

@Composable
private fun MindHouseApp() {
    var selected by remember { mutableStateOf<GameCategory?>(null) }
    var activeGame by remember { mutableStateOf("") }
    val palette = lightColorScheme(
        primary = Color(0xFF3157B7), secondary = Color(0xFF008C83),
        background = Color(0xFFF4F6FC), surface = Color.White
    )
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = palette) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                when {
                    activeGame == "0_0" -> MemoryMatchGame(onBack = { activeGame = "" })
                    activeGame == "1_0" -> DifferenceGame(onBack = { activeGame = "" })
                    activeGame.startsWith("0_") || activeGame.startsWith("1_") -> DedicatedSkillGame(gameId = activeGame, onBack = { activeGame = "" })
                    activeGame.isNotEmpty() -> BrainGameScreen(gameId = activeGame, onBack = { activeGame = "" })
                    selected == null -> HomeScreen { selected = it }
                    else -> CategoryScreen(selected!!, onBack = { selected = null }) { activeGame = it }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(onSelect: (GameCategory) -> Unit) {
    val context = LocalContext.current
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("بازی‌خانه ذهن برتر", fontSize = 27.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary)
            Text("بازی کنیم، بیاموزیم، بیندیشیم و هر روز برتر شویم.",
                Modifier.padding(top = 6.dp), fontSize = 14.sp)
            Card(Modifier.fillMaxWidth().padding(top = 18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE7EEFF)),
                shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Text("وَقُل رَّبِّ زِدْنِي عِلْمًا", fontSize = 22.sp,
                        fontWeight = FontWeight.Bold, color = Color(0xFF263F83))
                    Text("پروردگارا، بر دانشم بیفزا. (طه، ۱۱۴)",
                        Modifier.padding(top = 6.dp), fontSize = 14.sp)
                }
            }
            OutlinedButton(
                onClick = {
                    val updatePage = Uri.parse("https://github.com/javademorady1354-coder/game/releases/latest")
                    context.startActivity(Intent(Intent.ACTION_VIEW, updatePage))
                },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) { Text("به‌روزرسانی برنامه") }
            Text("پس از انتشار نسخه جدید، از این بخش می‌توانید صفحه دریافت آن را باز کنید.")
            Text("دسته‌های بازی", Modifier.padding(top = 22.dp, bottom = 4.dp),
                fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        items(categories) { item -> CategoryCard(item) { onSelect(item) } }
        item { Text("سازنده: جواد مرادی طیولا", Modifier.fillMaxWidth().padding(vertical = 18.dp),
            color = Color.Gray, fontSize = 13.sp) }
    }
}

@Composable
private fun CategoryScreen(category: GameCategory, onBack: () -> Unit, onPlay: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(category.emoji + "  " + category.title, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(category.description, fontSize = 16.sp)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(BrainGameCatalog.gamesFor(category.title)) { game ->
                GameLaunchCard(game.title, game.description, game.id) { onPlay(it) }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            TextButton(onClick = onBack) { Text("← بازگشت") }
        }
    }
}

@Composable
private fun GameLaunchCard(title: String, description: String, id: String, onPlay: (String) -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { onPlay(id) },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(description, fontSize = 14.sp, lineHeight = 22.sp)
            Button(onClick = { onPlay(id) }, modifier = Modifier.fillMaxWidth()) { Text("شروع بازی") }
        }
    }
}

@Composable
private fun MemoryMatchGame(onBack: () -> Unit) {
    val context = LocalContext.current
    val progressPrefs = remember(context) { context.getSharedPreferences("game_progress", Context.MODE_PRIVATE) }
    var level by remember { mutableIntStateOf(progressPrefs.getInt("memory_level", 1)) }
    var score by remember { mutableIntStateOf(progressPrefs.getInt("memory_score", 0)) }
    LaunchedEffect(level, score) {
        progressPrefs.edit().putInt("memory_level", level).putInt("memory_score", score).apply()
    }
    var timeLimit by remember { mutableIntStateOf(60) }
    var remainingSeconds by remember { mutableIntStateOf(60) }
    var timerRunning by remember { mutableStateOf(true) }
    var timeExpired by remember { mutableStateOf(false) }
    LaunchedEffect(timerRunning, remainingSeconds) {
        if (timerRunning && remainingSeconds > 0) {
            delay(1000)
            remainingSeconds--
        } else if (timerRunning && remainingSeconds == 0) {
            timerRunning = false
            timeExpired = true
        }
    }
    var deck by remember { mutableStateOf(makeDeck(level)) }
    var opened by remember { mutableStateOf(listOf<Int>()) }
    var waitingForMismatch by remember { mutableStateOf(false) }
    var matched by remember { mutableStateOf(setOf<Int>()) }
    var moves by remember { mutableIntStateOf(0) }
    var notice by remember { mutableStateOf("دو کارت را انتخاب کن و جفت‌های یکسان را پیدا کن.") }
    fun restart(nextLevel: Int = level) {
        level = nextLevel
        remainingSeconds = timeLimit
        timeExpired = false
        timerRunning = timeLimit > 0
        deck = makeDeck(nextLevel)
        opened = emptyList()
        waitingForMismatch = false
        matched = emptySet()
        moves = 0
        notice = "مرحله $level شروع شد؛ همه جفت‌ها را پیدا کن."
    }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("🧠 نبرد حافظه تصویری", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("مرحله: $level     امتیاز: $score     حرکت: $moves", fontWeight = FontWeight.SemiBold)
        Text("زمان: " + if (timeLimit == 0) "آزاد" else "${remainingSeconds} ثانیه",
            fontWeight = FontWeight.SemiBold, color = if (timeExpired) Color.Red else MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(30, 60, 90, 120, 0).forEach { seconds ->
                FilterChip(selected = timeLimit == seconds, onClick = {
                    timeLimit = seconds
                    remainingSeconds = seconds
                    timeExpired = false
                    timerRunning = seconds > 0
                }, label = { Text(if (seconds == 0) "آزاد" else "$seconds ثانیه") })
            }
        }
        if (timeExpired) Text("زمان این مرحله تمام شد؛ زمان دیگری انتخاب کن و دوباره شروع کن.", color = Color.Red)
        Text(notice, fontSize = 14.sp)
        val columns = if (deck.size <= 8) 2 else 3
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            deck.indices.chunked(columns).forEach { line ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    line.forEach { index ->
                        val visible = index in opened || index in matched
                        Card(Modifier.weight(1f).height(78.dp).clickable(enabled = !timeExpired && !visible && opened.size < 2 && matched.size < deck.size) {
                            opened = opened + index
                            if (opened.size == 2) {
                                moves++
                                if (deck[opened[0]] == deck[opened[1]]) {
                                    matched = matched + opened
                                    score += 10
                                    opened = emptyList()
                                    waitingForMismatch = false
                                    notice = "آفرین! یک جفت پیدا شد."
                                    if (matched.size == deck.size) notice = "عالی بود! همه جفت‌ها پیدا شدند."
                                } else {
                                    score = (score - 1).coerceAtLeast(0)
                                    waitingForMismatch = true
                                    notice = "این دو کارت یکسان نیستند؛ جای آن‌ها را به خاطر بسپار و سپس ادامه بده."
                                }
                            }
                        }, colors = CardDefaults.cardColors(containerColor = if (visible) Color(0xFFE2F4EC) else Color(0xFFDCE5FA))) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(if (visible) deck[index] else "؟", fontSize = 27.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    repeat(columns - line.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        if (waitingForMismatch) {
            Button(onClick = { opened = emptyList(); waitingForMismatch = false; notice = "دو کارت بسته شدند؛ جفت بعدی را پیدا کن." }, Modifier.fillMaxWidth()) {
                Text("ادامه؛ بستن کارت‌ها")
            }
        }
        if (matched.size == deck.size) {
            Button(onClick = { restart(level + 1) }, Modifier.fillMaxWidth()) { Text("مرحله بعد") }
        }
        OutlinedButton(onClick = { restart() }, Modifier.fillMaxWidth()) { Text("شروع دوباره مرحله") }
        Text("راهنما: جای کارت‌ها را به خاطر بسپار. هر جفت درست ۱۰ امتیاز دارد.",
            fontSize = 12.sp, color = Color.DarkGray)
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            TextButton(onClick = onBack) { Text("← بازگشت") }
        }
    }
}

private fun makeDeck(level: Int): List<String> {
    val pairs = (4 + (level - 1).coerceAtMost(2))
    return (symbols.take(pairs).flatMap { listOf(it, it) }).shuffled()
}

@Composable
private fun DifferenceGame(onBack: () -> Unit) {
    val context = LocalContext.current
    val progressPrefs = remember(context) { context.getSharedPreferences("game_progress", Context.MODE_PRIVATE) }
    var level by remember { mutableIntStateOf(progressPrefs.getInt("difference_level", 1)) }
    var score by remember { mutableIntStateOf(progressPrefs.getInt("difference_score", 0)) }
    LaunchedEffect(level, score) {
        progressPrefs.edit().putInt("difference_level", level).putInt("difference_score", score).apply()
    }
    var timeLimit by remember { mutableIntStateOf(60) }
    var remainingSeconds by remember { mutableIntStateOf(60) }
    var timerRunning by remember { mutableStateOf(true) }
    var timeExpired by remember { mutableStateOf(false) }
    LaunchedEffect(timerRunning, remainingSeconds) {
        if (timerRunning && remainingSeconds > 0) {
            delay(1000)
            remainingSeconds--
        } else if (timerRunning && remainingSeconds == 0) {
            timerRunning = false
            timeExpired = true
        }
    }
    var solved by remember { mutableStateOf(false) }
    var target by remember { mutableIntStateOf(4) }
    var options by remember { mutableStateOf(emptyList<String>()) }
    var message by remember { mutableStateOf("نماد متفاوت را پیدا کن.") }
    fun newRound() {
        remainingSeconds = timeLimit
        timeExpired = false
        timerRunning = timeLimit > 0
        target = (0 until 9).random()
        val base = symbols[(level - 1) % symbols.size]
        var odd = symbols[(level + 3) % symbols.size]
        if (odd == base) odd = symbols[(level + 4) % symbols.size]
        options = List(9) { if (it == target) odd else base }
        solved = false
        message = "کدام خانه با بقیه فرق دارد؟"
    }
    LaunchedEffect(Unit) { newRound() }
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("🎯 شکارچی تفاوت‌ها", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("مرحله: $level     امتیاز: $score", fontWeight = FontWeight.SemiBold)
        Text("زمان: " + if (timeLimit == 0) "آزاد" else "${remainingSeconds} ثانیه",
            fontWeight = FontWeight.SemiBold, color = if (timeExpired) Color.Red else MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(15, 30, 60, 90, 0).forEach { seconds ->
                FilterChip(selected = timeLimit == seconds, onClick = {
                    timeLimit = seconds
                    remainingSeconds = seconds
                    timeExpired = false
                    timerRunning = seconds > 0
                }, label = { Text(if (seconds == 0) "آزاد" else "$seconds ثانیه") })
            }
        }
        if (timeExpired) Text("زمان تمام شد؛ زمان دیگری انتخاب کن و مرحله را دوباره آغاز کن.", color = Color.Red)
        Text(message, fontSize = 15.sp)
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            options.chunked(3).forEachIndexed { rowIndex, row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    row.forEachIndexed { colIndex, symbol ->
                        val index = rowIndex * 3 + colIndex
                        Card(Modifier.weight(1f).height(82.dp).clickable(enabled = !solved && !timeExpired) {
                            if (index == target) {
                                score += 10 + level
                                solved = true
                                message = "درست پیدا کردی! امتیاز گرفتی."
                            } else {
                                score = (score - 2).coerceAtLeast(0)
                                message = "این خانه متفاوت نیست؛ دوباره دقت کن."
                            }
                        }, colors = CardDefaults.cardColors(
                            containerColor = if (solved && index == target) Color(0xFFD8F3E5) else Color.White
                        )) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(symbol, fontSize = 30.sp)
                            }
                        }
                    }
                }
            }
        }
        if (solved) Button(onClick = { level++; newRound() }, Modifier.fillMaxWidth()) { Text("مرحله بعد") }
        OutlinedButton(onClick = { newRound() }, Modifier.fillMaxWidth()) { Text("تکرار مرحله") }
        Text("هر پاسخ درست امتیاز دارد. با پیشرفت مرحله‌ها، نمادها متنوع‌تر می‌شوند.",
            fontSize = 12.sp, color = Color.DarkGray)
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            TextButton(onClick = onBack) { Text("← بازگشت") }
        }
    }
}

@Composable
private fun CategoryCard(category: GameCategory, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 17.dp)) {
            Text(category.emoji + "  " + category.title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(category.description, Modifier.padding(top = 5.dp), color = Color.DarkGray, fontSize = 13.sp)
        }
    }
}


private data class SkillRound(
    val title: String, val study: String, val prompt: String,
    val choices: List<String>, val answer: String, val hint: String
)

private fun makeSkillRound(category: Int, mode: Int, level: Int): SkillRound {
    val n = (level + 3).coerceAtMost(6)
    if (category == 0) return when (mode) {
        1 -> {
            val seq = (0 until n).map { ((level * 3 + it * 2) % 9 + 1).toString() }
            val answer = seq.joinToString(" ")
            SkillRound("زنجیره اعداد", answer, "کدام گزینه همان ترتیب را حفظ کرده است؟",
                listOf(answer, seq.reversed().joinToString(" "), (seq.drop(1) + seq.first()).joinToString(" "), (seq.dropLast(1) + ((seq.last().toInt() % 9) + 1).toString()).joinToString(" ")).distinct(),
                answer, "جایگاه هر عدد را به خاطر بسپار.")
        }
        2 -> {
            val words = listOf("باران", "پنجره", "کتاب", "پرنده", "بهار", "چراغ").take(4 + (level % 3))
            val answer = words[level % words.size]
            SkillRound("یادآوری واژه‌ها", words.joinToString(" • "), "کدام واژه در فهرست دیده می‌شد؟",
                (listOf(answer) + listOf("دریا", "کوهستان", "مداد").filter { it !in words }.take(3)),
                answer, "واژه‌ها را با تصویر ذهنی به خاطر بسپار.")
        }
        3 -> {
            val row = (level % 3) + 1
            val col = ((level * 2) % 3) + 1
            val answer = "ردیف " + row + "، ستون " + col
            SkillRound("جایگاه‌یابی", "خانه روشن‌شده: " + row + " - " + col, "کدام خانه روشن شده بود؟",
                listOf(answer, "ردیف " + col + "، ستون " + row, "ردیف 1، ستون 1", "ردیف 3، ستون 3").distinct(),
                answer, "شماره ردیف و ستون را جداگانه به خاطر بسپار.")
        }
        4 -> {
            val shapes = listOf("●", "▲", "◆", "■").let { list -> List(5) { list[(it + level) % list.size] } }
            val answer = shapes.joinToString(" ")
            SkillRound("ردیف شکل‌ها", answer, "کدام گزینه همان ردیف را نشان می‌دهد؟",
                listOf(answer, shapes.reversed().joinToString(" "), (shapes.drop(1) + shapes.first()).joinToString(" "), "● ▲ ■ ◆ ●"),
                answer, "ترتیب شکل‌ها را از چپ به راست به خاطر بسپار.")
        }
        5 -> {
            val words = listOf("ابر", "باران", "رود", "دریا", "موج")
            val answer = words[2]
            SkillRound("توالی واژه‌ها", words.joinToString(" ← "), "واژه سوم کدام بود؟",
                listOf(answer, words[1], words[3], "کوه"), answer, "ترتیب واژه‌ها را به خاطر بیاور.")
        }
        6 -> {
            val positions = listOf("بالا-چپ", "بالا-راست", "پایین-چپ", "پایین-راست")
            val answer = positions[(level - 1) % positions.size]
            SkillRound("نقشه ذهنی", "نقطه روشن: $answer", "نقطه در کدام بخش قرار داشت؟",
                listOf(answer, "بالا-وسط", "مرکز", positions[level % positions.size]), answer,
                "موقعیت افقی و عمودی را با هم به خاطر بسپار.")
        }
        7 -> {
            val pairs = listOf("ماه-شب", "خورشید-روز", "کتاب-مطالعه", "باران-ابر")
            val pair = pairs[level % pairs.size]
            val answer = pair.substringAfter("-")
            SkillRound("جفت‌یابی واژه‌ها", pair, "واژه دوم کدام بود؟",
                listOf(answer, "پنجره", "مداد", "بهار"), answer, "دو واژه را به صورت یک جفت در ذهن نگه دار.")
        }
        8 -> {
            val sequence = (1..5).map { it * (level + 1) }
            val answer = sequence[2].toString()
            SkillRound("عدد گمشده", sequence.joinToString(" • "), "عدد سوم کدام بود؟",
                listOf(answer, sequence[1].toString(), sequence[3].toString(), (sequence[2] + 1).toString()),
                answer, "جایگاه سوم زنجیره را به خاطر بیاور.")
        }
        9 -> {
            val words = listOf("چراغ", "کتاب", "پرنده", "پنجره")
            SkillRound("داستان‌سپاری", words.joinToString("، "), "کدام واژه در فهرست وجود داشت؟",
                listOf("پرنده", "دریا", "کوه", "دفتر"), "پرنده", "برای هر واژه یک تصویر ذهنی بساز.")
        }
        4 -> {
            val shapes = listOf("●", "▲", "◆", "■").let { list -> List(5) { index -> list[(index + level) % list.size] } }
            val answer = shapes.joinToString(" ")
            SkillRound("ردیف شکل‌ها", answer, "کدام گزینه همان ردیف را نشان می‌دهد؟",
                listOf(answer, shapes.reversed().joinToString(" "), (shapes.drop(1) + shapes.first()).joinToString(" "), "● ▲ ■ ◆ ●"),
                answer, "ترتیب شکل‌ها را از چپ به راست به خاطر بسپار.")
        }
        5 -> {
            val words = listOf("ابر", "باران", "رود", "دریا", "موج")
            SkillRound("توالی واژه‌ها", words.joinToString(" ← "), "واژه سوم کدام بود؟",
                listOf(words[2], words[1], words[3], "کوه"), words[2], "ترتیب واژه‌ها را به خاطر بیاور.")
        }
        6 -> {
            val positions = listOf("بالا-چپ", "بالا-راست", "پایین-چپ", "پایین-راست")
            val answer = positions[(level - 1) % positions.size]
            SkillRound("نقشه ذهنی", "نقطه روشن: $answer", "نقطه در کدام بخش قرار داشت؟",
                listOf(answer, "بالا-وسط", "مرکز", positions[level % positions.size]), answer,
                "موقعیت افقی و عمودی را با هم به خاطر بسپار.")
        }
        7 -> {
            val pair = listOf("ماه-شب", "خورشید-روز", "کتاب-مطالعه", "باران-ابر")[level % 4]
            val answer = pair.substringAfter("-")
            SkillRound("جفت‌یابی واژه‌ها", pair, "واژه دوم کدام بود؟",
                listOf(answer, "پنجره", "مداد", "بهار"), answer, "دو واژه را به صورت یک جفت در ذهن نگه دار.")
        }
        8 -> {
            val sequence = (1..5).map { it * (level + 1) }
            val answer = sequence[2].toString()
            SkillRound("عدد گمشده", sequence.joinToString(" • "), "عدد سوم کدام بود؟",
                listOf(answer, sequence[1].toString(), sequence[3].toString(), (sequence[2] + 1).toString()),
                answer, "جایگاه سوم زنجیره را به خاطر بیاور.")
        }
        9 -> {
            val words = listOf("چراغ", "کتاب", "پرنده", "پنجره")
            SkillRound("داستان‌سپاری", words.joinToString("، "), "کدام واژه در فهرست وجود داشت؟",
                listOf("پرنده", "دریا", "کوه", "دفتر"), "پرنده", "برای هر واژه یک تصویر ذهنی بساز.")
        }
        else -> {
            val seq = (0 until n).map { ((level + it * 3) % 9 + 1).toString() }
            val answer = seq.reversed().joinToString(" ")
            SkillRound("حافظه وارونه", seq.joinToString(" • "), "اعداد را از آخر به اول انتخاب کن.",
                listOf(answer, seq.joinToString(" "), seq.drop(1).joinToString(" "), seq.reversed().drop(1).joinToString(" ")).distinct(),
                answer, "آخرین عدد باید نخستین عدد پاسخ باشد.")
        }
    }
    return when (mode) {
        1 -> {
            val target = listOf("◆", "▲", "●", "■")[(level - 1) % 4]
            val targetIndex = (level * 3) % 4
            val distinctSymbols = listOf("●", "▲", "■", "◆").filter { it != target }.take(3).toMutableList()
            distinctSymbols.add(targetIndex, target)
            val options = distinctSymbols.mapIndexed { i, symbol ->
                "گزینه " + (i + 1) + ": " + symbol
            }
            SkillRound("ردیابی نشانه", "نماد هدف: " + target, "کدام گزینه نماد هدف را دارد؟",
                options, "گزینه " + (targetIndex + 1) + ": " + target, "شکل هدف را با چهار گزینه مقایسه کن.")
        }
        2 -> {
            val colors = listOf("قرمز", "آبی", "سبز", "زرد")
            val answer = colors[(level - 1) % 4]
            SkillRound("تمرکز رنگ‌ها", "رنگ مورد نظر: " + answer, "کدام گزینه دقیقاً نام رنگ هدف است؟",
                colors.shuffled(), answer, "به خود نام رنگ توجه کن.")
        }
        3 -> {
            val count = (level % 4) + 2
            val pattern = List(7) { if (it < count) "●" else "○" }.joinToString("  ")
            SkillRound("شمارش سریع", pattern, "چند دایره توپر وجود دارد؟",
                listOf(count.toString(), "0", "1", "8").distinct(), count.toString(), "فقط دایره‌های توپر را بشمار.")
        }
        4 -> {
            val pattern = listOf("▲", "●", "▲", "■", "▲")
            SkillRound("شمارش هدفمند", pattern.joinToString("  "), "نماد ▲ چند بار تکرار شده است؟",
                listOf("3", "2", "4", "5"), "3", "فقط نماد هدف را بشمار.")
        }
        5 -> {
            val target = listOf("قرمز", "آبی", "سبز", "زرد")[(level - 1) % 4]
            SkillRound("رنگ و واژه", "به نام رنگ توجه کن: $target", "کدام گزینه با رنگ هدف یکسان است؟",
                listOf(target, "بنفش", "نارنجی", "قهوه‌ای"), target, "نام رنگ را با گزینه‌ها مقایسه کن.")
        }
        6 -> {
            val target = listOf("◆", "●", "▲", "■")[(level - 1) % 4]
            val sequence = listOf("●", target, "■", "▲", target)
            SkillRound("ردیابی الگو", sequence.joinToString("  "), "نماد هدف چند بار آمده است؟",
                listOf("2", "1", "3", "4"), "2", "تعداد تکرار نماد هدف را بررسی کن.")
        }
        7 -> {
            SkillRound("تمرکز عددی", "اعداد: 2، 4، 6، 8، 10", "چند عدد زوج در فهرست دیده می‌شود؟",
                listOf("5", "4", "3", "6"), "5", "همه اعداد نمایش‌داده‌شده زوج هستند.")
        }
        8 -> {
            val target = listOf("★", "●", "◆", "▲")[(level - 1) % 4]
            SkillRound("نماد پنهان", "ردیف: ○  $target  □  △  $target", "کدام نماد دو بار تکرار شده است؟",
                listOf(target, "○", "□", "△"), target, "نمادهای ردیف را با هم مقایسه کن.")
        }
        9 -> {
            val answer = listOf("بالا", "پایین", "چپ", "راست")[(level - 1) % 4]
            SkillRound("جهت‌یابی سریع", "نقطه در سمت $answer قرار دارد.", "کدام جهت با نشانه هدف یکسان است؟",
                listOf(answer, "مرکز", "مورب", "پشت"), answer, "جهت نوشته‌شده را با گزینه‌ها تطبیق بده.")
        }
        4 -> {
            SkillRound("شمارش هدفمند", "▲  ●  ▲  ■  ▲", "نماد ▲ چند بار تکرار شده است؟",
                listOf("3", "2", "4", "5"), "3", "فقط نماد هدف را بشمار.")
        }
        5 -> {
            val target = listOf("قرمز", "آبی", "سبز", "زرد")[(level - 1) % 4]
            SkillRound("رنگ و واژه", "به نام رنگ توجه کن: $target", "کدام گزینه با رنگ هدف یکسان است؟",
                listOf(target, "بنفش", "نارنجی", "قهوه‌ای"), target, "نام رنگ را با گزینه‌ها مقایسه کن.")
        }
        6 -> {
            val target = listOf("◆", "●", "▲", "■")[(level - 1) % 4]
            val sequence = listOf("●", target, "■", "▲", target)
            SkillRound("ردیابی الگو", sequence.joinToString("  "), "نماد هدف چند بار آمده است؟",
                listOf("2", "1", "3", "4"), "2", "تعداد تکرار نماد هدف را بررسی کن.")
        }
        7 -> {
            SkillRound("تمرکز عددی", "اعداد: 2، 4، 6، 8، 10", "چند عدد زوج در فهرست دیده می‌شود؟",
                listOf("5", "4", "3", "6"), "5", "همه اعداد نمایش‌داده‌شده زوج هستند.")
        }
        8 -> {
            val target = listOf("★", "●", "◆", "▲")[(level - 1) % 4]
            SkillRound("نماد پنهان", "ردیف: ○  $target  □  △  $target", "کدام نماد دو بار تکرار شده است؟",
                listOf(target, "○", "□", "△"), target, "نمادهای ردیف را با هم مقایسه کن.")
        }
        9 -> {
            val answer = listOf("بالا", "پایین", "چپ", "راست")[(level - 1) % 4]
            SkillRound("جهت‌یابی سریع", "نقطه در سمت $answer قرار دارد.", "کدام جهت با نشانه هدف یکسان است؟",
                listOf(answer, "مرکز", "مورب", "پشت"), answer, "جهت نوشته‌شده را با گزینه‌ها تطبیق بده.")
        }
        else -> {
            val target = listOf("▲", "◆", "●", "■")[(level - 1) % 4]
            val answer = "$target  ○  $target"
            SkillRound("جزئیات پنهان", "الگوی هدف: " + answer, "کدام گزینه دقیقاً با الگو برابر است؟",
                listOf(answer, "$target  $target  ○", "○  $target  $target", "$target  ○  ○"),
                answer, "هم شکل‌ها و هم جایگاه آن‌ها مهم است.")
        }
    }
}

@Composable
private fun DedicatedSkillGame(gameId: String, onBack: () -> Unit) {
    val parts = gameId.split("_")
    val category = parts.getOrNull(0)?.toIntOrNull() ?: 0
    val mode = parts.getOrNull(1)?.toIntOrNull() ?: 1
    var level by remember(gameId) { mutableIntStateOf(1) }
    var score by remember(gameId) { mutableIntStateOf(0) }
    var selected by remember(gameId) { mutableStateOf("") }
    var answered by remember(gameId) { mutableStateOf(false) }
    var reveal by remember(gameId) { mutableStateOf(true) }
    var hint by remember(gameId) { mutableStateOf(false) }
    var seconds by remember(gameId) { mutableIntStateOf(30) }
    var timed by remember(gameId) { mutableStateOf(false) }
    val round = remember(gameId, level) { makeSkillRound(category, mode, level) }
    val isMemory = category == 0
    LaunchedEffect(gameId, level) {
        reveal = isMemory
        if (isMemory) { delay(2600); reveal = false }
    }
    LaunchedEffect(timed, seconds, answered) {
        if (timed && seconds > 0 && !answered) { delay(1000); seconds-- }
    }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(round.title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("مرحله: " + level + "     امتیاز: " + score, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (timed) "زمان: " + seconds + " ثانیه" else "زمان: آزاد")
            TextButton(onClick = onBack) { Text("بازگشت") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !timed, onClick = { timed = false }, label = { Text("آزاد") })
            FilterChip(selected = timed, onClick = { timed = true; seconds = 30 }, label = { Text("۳۰ ثانیه") })
        }
        if (isMemory && reveal) {
            Text("با دقت نگاه کن و به خاطر بسپار:", fontWeight = FontWeight.Bold)
            Text(round.study, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("پس از چند لحظه گزینه‌ها نمایش داده می‌شوند.")
        } else {
            if (isMemory) Text("حالا آنچه را به خاطر سپردی انتخاب کن.", fontWeight = FontWeight.Bold)
            else Text(round.study, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(round.prompt, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            round.choices.forEach { choice ->
                OutlinedButton(onClick = {
                    if (!answered && (!timed || seconds > 0)) {
                        selected = choice; answered = true
                        if (choice == round.answer) score += 10 + level
                    }
                }, modifier = Modifier.fillMaxWidth(), enabled = !answered && (!timed || seconds > 0)) {
                    Text(choice, fontSize = 16.sp)
                }
            }
        }
        if (answered) {
            Text(if (selected == round.answer) "آفرین! پاسخ درست است." else "پاسخ درست: " + round.answer,
                color = if (selected == round.answer) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            Button(onClick = { level++; selected = ""; answered = false; seconds = 30; hint = false }, Modifier.fillMaxWidth()) {
                Text("مرحله بعد")
            }
        } else if (timed && seconds == 0) {
            Text("زمان این مرحله به پایان رسید.")
            OutlinedButton(onClick = { seconds = 30; timed = false }, Modifier.fillMaxWidth()) { Text("ادامه بدون زمان") }
        }
        TextButton(onClick = { hint = true }) { Text("راهنمایی") }
        if (hint) Text(round.hint, color = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.weight(1f))
        Text("بازی‌خانه ذهن برتر", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
