package ir.javademoradi.gamehouse

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class BrainGame(val id: String, val title: String, val description: String, val kind: Int)

object BrainGameCatalog {
    private val catalog = mapOf(
        "حافظه" to listOf("حافظه تصویری","زنجیره اعداد","ردیف شکل‌ها","یادآوری واژه‌ها","جایگاه‌یابی کارت‌ها"),
        "دقت و تمرکز" to listOf("شکارچی تفاوت‌ها","هدف‌گیری نماد","ردیابی نشانه","تمرکز رنگ‌ها","جزئیات پنهان"),
        "کلامی و زبانی" to listOf("واژه‌یاب","واژه وارونه","هم‌معنی‌یاب","جمله‌ساز","حروف گمشده"),
        "سرعت عمل" to listOf("واکنش سریع","محاسبه برق‌آسا","انتخاب فوری","شمارش سریع","تصمیم در لحظه"),
        "خلاقیت و تخیل" to listOf("پایان تازه","کاربردهای نو","تصویر خیالی","ارتباط دور","ایده‌پرداز"),
        "گروهی و اجتماعی" to listOf("همکاری گروهی","نوبت طلایی","گفت‌وگوی سازنده","تصمیم جمعی","هم‌فکری"),
        "رشد فردی و اخلاقی" to listOf("انتخاب ارزشمند","قطب‌نمای اخلاق","گام بهتر","همدلی‌سنج","تصمیم مسئولانه"),
        "آموزشی" to listOf("دانش‌پژوه","آزمایش دانایی","دانش قرآنی","جهان پیرامون","یادگیری مرحله‌ای"),
        "هوش منطقی و استدلالی" to listOf("الگویاب","معمای استنتاج","رابطه منطقی","دنباله‌ساز","نتیجه‌گیری"),
        "هوش ریاضی و محاسباتی" to listOf("عددچین","جمع سریع","ضرب هوشمند","تخمین‌گر","معمای عددی"),
        "هوش دیداری و فضایی" to listOf("چرخش شکل","قطعه‌چین","مسیر‌یاب","آینه‌بین","سایه‌شناس"),
        "تفکر راهبردی و حل مسئله" to listOf("حرکت بعدی","مسیر بهینه","برنامه‌ریز","قفل‌گشا","راه‌حل‌ساز"),
        "هوش شنیداری" to listOf("ترتیب آواها","ریتم‌نگار","صدای متفاوت","حافظه شنیداری","الگوی صوتی"),
        "هوش هیجانی و ارتباطی" to listOf("شناخت احساس","پاسخ همدلانه","گفت‌وگوی آرام","نشانه‌خوانی","حل اختلاف"),
        "مطالعه و تندخوانی" to listOf("درک سریع","کلیدواژه‌یاب","عنوان مناسب","خلاصه‌ساز","خواندن هدفمند")
    )
    fun gamesFor(category: String): List<BrainGame> =
        catalog[category].orEmpty().mapIndexed { index, title ->
            BrainGame("${catalog.keys.indexOf(category)}_${index}", title,
                listOf("چالش مرحله‌ای با افزایش تدریجی دشواری","تمرین مهارت و ثبت امتیاز","با دقت پاسخ بده و رکوردت را بهتر کن","در هر مرحله یک چالش تازه","پیشرفتت را در مراحل دنبال کن")[index], index)
        }
}

private data class Challenge(val prompt: String, val choices: List<String>, val answer: Int, val hint: String)

private fun makeChallenge(kind: Int, level: Int): Challenge {
    val n = (level + 2).coerceAtMost(9)
    return when (kind) {
        0 -> {
            val a = (0..3).map { ((level + it * 2) % 9 + 1).toString() }
            val correct = a.joinToString("")
            val options = listOf(correct, a.drop(1).joinToString("") + a.first(), a.reversed().joinToString(""), listOf(a[1], a[0], a[2], a[3]).joinToString(""))
            Challenge("به ترتیب اعداد نگاه کن و گزینه‌ای را انتخاب کن که همان ترتیب را حفظ کرده است:\n\n${a.joinToString("  •  ")}", options, 0, "ترتیب نمایش اعداد را به خاطر بسپار.")
        }
        1 -> {
            val symbols = listOf("●","◆","▲","■")
            val base = symbols[(level + 1) % symbols.size]
            val odd = symbols[(level + 2) % symbols.size]
            val options = listOf("$odd  $base  $base", "$base  $odd  $base", "$base  $base  $odd", "$base  $base  $base")
            Challenge("کدام ردیف از سه نماد یکسان تشکیل شده است؟", options, 3, "ردیفی را پیدا کن که هر سه نمادش مثل هم باشند.")
        }
        2 -> {
            val x = level + 4
            val y = level + 3
            val correct = x + y
            val choices = listOf(correct, correct + 1, correct - 2, correct + 3).shuffled()
            Challenge("$x + $y = ؟", choices.map { it.toString() }, choices.indexOf(correct), "دو عدد را با هم جمع کن.")
        }
        3 -> {
            val words = listOf("کتاب","باران","اندیشه","آموزش","مهربانی")
            val word = words[level % words.size]
            val rotated = word.drop(1) + word.first()
            val swapped = word.toCharArray().also { if (it.size > 1) { val t = it[0]; it[0] = it[1]; it[1] = t } }.concatToString()
            val choices = listOf(word.reversed(), word, rotated, swapped).distinct()
            val padded = (choices + listOf("دانایی", "بهار", "کتابخانه")).distinct().take(4)
            Challenge("کدام گزینه واژه «$word» را وارونه نشان می‌دهد؟", padded, padded.indexOf(word.reversed()), "حروف واژه را از آخر به اول بخوان.")
        }
        else -> {
            val facts = listOf(
                Triple("برای به‌خاطر سپردن بهتر، کدام کار مفیدتر است؟", listOf("مرور فاصله‌دار","عجله بدون مرور","حذف استراحت","حواس‌پرتی"),0),
                Triple("هنگام حل مسئله، نخستین گام مناسب چیست؟", listOf("شناخت مسئله","حدس بی‌بررسی","نادیده گرفتن داده‌ها","شتاب‌زدگی"),0),
                Triple("کدام رفتار به گفت‌وگوی سازنده کمک می‌کند؟", listOf("گوش‌دادن فعال","قطع صحبت","قضاوت فوری","بی‌توجهی"),0),
                Triple("برای فهم متن، کدام کار مناسب‌تر است؟", listOf("یافتن ایده اصلی","فقط شمردن صفحات","نادیده گرفتن عنوان","خواندن بدون توجه"),0)
            )
            val f = facts[level % facts.size]
            Challenge(f.first, f.second, f.third, "به روشی فکر کن که به فهم و یادگیری کمک می‌کند.")
        }
    }
}

@Composable
fun BrainGameScreen(gameId: String, onBack: () -> Unit) {
    val parts = gameId.split("_")
    val kind = parts.getOrNull(1)?.toIntOrNull()?.rem(5) ?: 0
    var level by remember(gameId) { mutableIntStateOf(1) }
    var score by remember(gameId) { mutableIntStateOf(0) }
    var selected by remember(gameId) { mutableIntStateOf(-1) }
    var answered by remember(gameId) { mutableStateOf(false) }
    var seconds by remember(gameId) { mutableIntStateOf(30) }
    var timed by remember(gameId) { mutableStateOf(false) }
    var hint by remember(gameId) { mutableStateOf(false) }
    val challenge = remember(gameId, level) { makeChallenge(kind, level) }
    LaunchedEffect(timed, seconds, answered) {
        if (timed && seconds > 0 && !answered) {
            delay(1000)
            seconds--
        }
    }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("مرحله $level", fontWeight = FontWeight.Bold)
            Text("امتیاز: $score", fontWeight = FontWeight.Bold)
            TextButton(onClick = onBack) { Text("بازگشت") }
        }
        Text("زمان: ${if (timed) seconds.toString() + " ثانیه" else "آزاد"}")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !timed, onClick = { timed = false }, label = { Text("آزاد") })
            FilterChip(selected = timed, onClick = { timed = true; seconds = 30 }, label = { Text("۳۰ ثانیه") })
        }
        Text(challenge.prompt, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, lineHeight = 29.sp)
        challenge.choices.forEachIndexed { index, choice ->
            OutlinedButton(
                onClick = { if (!answered && (!timed || seconds > 0)) { selected = index; answered = true; if (index == challenge.answer) score += 10 + level } },
                modifier = Modifier.fillMaxWidth(),
                enabled = !answered && (!timed || seconds > 0)
            ) { Text(choice, fontSize = 17.sp) }
        }
        if (answered) {
            Text(if (selected == challenge.answer) "آفرین! پاسخ درست است." else "این پاسخ درست نبود. پاسخ صحیح: ${challenge.choices[challenge.answer]}",
                color = if (selected == challenge.answer) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            Button(onClick = { level++; selected = -1; answered = false; seconds = 30; hint = false }, modifier = Modifier.fillMaxWidth()) { Text("مرحله بعد") }
        } else if (timed && seconds == 0) {
            Text("زمان این مرحله به پایان رسید.")
            Button(onClick = { seconds = 30; timed = false }, modifier = Modifier.fillMaxWidth()) { Text("ادامه بدون زمان") }
        }
        TextButton(onClick = { hint = true }) { Text("راهنمایی") }
        if (hint) Text(challenge.hint, color = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.weight(1f))
        Text("بازی‌خانه ذهن برتر", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
    }
}
