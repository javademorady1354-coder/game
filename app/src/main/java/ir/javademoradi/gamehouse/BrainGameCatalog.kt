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
    private val catalog = linkedMapOf(
        "حافظه" to listOf("حافظه تصویری","زنجیره اعداد","ردیف شکل‌ها","یادآوری واژه‌ها","جایگاه‌یابی کارت‌ها","حافظه وارونه","توالی تصاویر","نقشه ذهنی","داستان‌سپاری","جفت‌یابی نشانه‌ها"),
        "دقت و تمرکز" to listOf("شکارچی تفاوت‌ها","هدف‌گیری نماد","ردیابی نشانه","تمرکز رنگ‌ها","جزئیات پنهان","شمارش هدفمند","یافتن مسیر","نمادهای پنهان","رنگ و واژه","ردیابی الگو"),
        "کلامی و زبانی" to listOf("واژه‌یاب","واژه وارونه","هم‌معنی‌یاب","جمله‌ساز","حروف گمشده","واژه‌سازی","کلمه نامرتب","کامل‌کن جمله","هم‌خانواده‌یاب","جمله ناهماهنگ"),
        "سرعت عمل" to listOf("واکنش سریع","محاسبه برق‌آسا","انتخاب فوری","شمارش سریع","تصمیم در لحظه","واکنش رنگی","توقف دقیق","عدد هدف","انتخاب دوگانه","چالش ضرب‌الاجل"),
        "خلاقیت و تخیل" to listOf("پایان تازه","کاربردهای نو","تصویر خیالی","ارتباط دور","ایده‌پرداز","داستان سه‌واژه‌ای","شکل تازه","کاربرد غیرمنتظره","پیوند ایده‌ها","راه دیگر"),
        "گروهی و اجتماعی" to listOf("همکاری گروهی","نوبت طلایی","گفت‌وگوی سازنده","تصمیم جمعی","هم‌فکری","تقسیم نقش","گوش‌دادن فعال","پل ارتباطی","حل مسئله گروهی","اعتماد متقابل"),
        "رشد فردی و اخلاقی" to listOf("انتخاب ارزشمند","قطب‌نمای اخلاق","گام بهتر","همدلی‌سنج","تصمیم مسئولانه","هدف‌گذاری کوچک","عادت‌ساز","آینه رفتار","چراغ تصمیم","قدردانی روزانه"),
        "آموزشی" to listOf("دانش‌پژوه","آزمایش دانایی","دانش قرآنی","جهان پیرامون","یادگیری مرحله‌ای","واژه علمی","کشف قاعده","دانش عمومی","آزمون دانسته‌ها","یادگیری با تصویر"),
        "هوش منطقی و استدلالی" to listOf("الگویاب","معمای استنتاج","رابطه منطقی","دنباله‌ساز","نتیجه‌گیری","گزاره درست","طبقه‌بندی منطقی","کشف تناقض","استدلال مرحله‌ای","معمای شرطی"),
        "هوش ریاضی و محاسباتی" to listOf("عددچین","جمع سریع","ضرب هوشمند","تخمین‌گر","معمای عددی","تفریق زنجیره‌ای","کسرهای هوشمند","الگوی عددی","مقایسه مقدار","محاسبه چندمرحله‌ای"),
        "هوش دیداری و فضایی" to listOf("چرخش شکل","قطعه‌چین","مسیر‌یاب","آینه‌بین","سایه‌شناس","مکعب‌ساز","نقشه‌خوان","تکمیل تصویر","جایگاه فضایی","شکل پنهان"),
        "تفکر راهبردی و حل مسئله" to listOf("حرکت بعدی","مسیر بهینه","برنامه‌ریز","قفل‌گشا","راه‌حل‌ساز","چند گام جلوتر","مدیریت منابع","ترتیب عملیات","انتخاب کم‌هزینه","بن‌بست‌گریز"),
        "هوش شنیداری" to listOf("ترتیب آواها","ریتم‌نگار","صدای متفاوت","حافظه شنیداری","الگوی صوتی","تکرار آهنگ","شمارش ضرباهنگ","آوای آغازین","توالی صدا","تشخیص مکث"),
        "هوش هیجانی و ارتباطی" to listOf("شناخت احساس","پاسخ همدلانه","گفت‌وگوی آرام","نشانه‌خوانی","حل اختلاف","درک دیدگاه","پاسخ سنجیده","مرزبندی محترمانه","پیام روشن","همدلی در عمل"),
        "مطالعه و تندخوانی" to listOf("درک سریع","کلیدواژه‌یاب","عنوان مناسب","خلاصه‌ساز","خواندن هدفمند","ایده اصلی","پرسش‌سازی","حذف حاشیه","نقشه متن","مرور هوشمند")
    )
    private val descriptions = listOf(
        "تمرین مرحله‌ای با افزایش تدریجی دشواری",
        "مهارتت را تقویت کن و امتیاز بگیر",
        "با دقت پاسخ بده و رکوردت را بهتر کن",
        "در هر مرحله یک چالش تازه پیش رو داری",
        "پیشرفتت را در مراحل دنبال کن",
        "تمرینی تازه برای تقویت مهارت ذهنی",
        "سرعت و دقتت را در این چالش بسنج",
        "با راهنمایی بازی، روش حل را پیدا کن",
        "هر پاسخ درست تو را یک گام جلوتر می‌برد",
        "مرحله‌ها را پشت سر بگذار و رکوردت را ثبت کن"
    )
    fun gamesFor(category: String): List<BrainGame> =
        catalog[category].orEmpty().mapIndexed { index, title ->
            BrainGame("${catalog.keys.indexOf(category)}_${index}", title,
                descriptions[index], index)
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
        4 -> {
            val start = level + 2
            val sequence = listOf(start, start + 2, start + 4, start + 6)
            val answer = sequence.last() + 2
            val options = listOf(answer, answer + 1, answer - 1, answer + 3)
            Challenge("عدد بعدی این الگو چیست؟\\n\\n${sequence.joinToString(\" ، \") } ، ؟", options.map { it.toString() }, 0, "هر بار دو واحد اضافه شده است.")
        }
        5 -> {
            val target = listOf("کتاب", "درخت", "دریا", "مداد")[level % 4]
            val answer = mapOf("کتاب" to "مطالعه", "درخت" to "برگ", "دریا" to "موج", "مداد" to "نوشتن").getValue(target)
            Challenge("کدام واژه با «$target» ارتباط بیشتری دارد؟", listOf(answer, "پنجره", "ابر", "سنگ"), 0, "به ارتباط معنایی واژه‌ها توجه کن.")
        }
        6 -> {
            val number = level + 3
            val answer = number * 2 + 1
            Challenge("حاصل عبارت $number × 2 + 1 چند است؟", listOf(answer, answer + 2, answer - 1, answer + 3).map { it.toString() }, 0, "ابتدا ضرب را انجام بده و سپس یک واحد اضافه کن.")
        }
        7 -> {
            Challenge("کدام گزینه با بقیه هم‌گروه نیست؟", listOf("سیب", "موز", "هویج", "انگور"), 2, "سه گزینه میوه هستند و یکی سبزی است.")
        }
        8 -> {
            val number = level + 5
            val answer = number * number
            Challenge("مربع عدد $number کدام است؟", listOf(answer, answer + 1, answer - 2, answer + 4).map { it.toString() }, 0, "عدد را در خودش ضرب کن.")
        }
        9 -> {
            val items = listOf(
                Triple("همه پرندگان بال دارند. گنجشک پرنده است. نتیجه چیست؟", listOf("گنجشک بال دارد", "گنجشک ماهی است", "هیچ نتیجه‌ای نمی‌توان گرفت", "همه جانوران پرنده‌اند"), 0),
                Triple("اگر امروز دوشنبه باشد، دو روز بعد چه روزی است؟", listOf("سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"), 1),
                Triple("عدد زوج بعد از ۱۸ کدام است؟", listOf("۱۹", "۲۰", "۲۱", "۲۳"), 1)
            )
            val item = items[level % items.size]
            Challenge(item.first, item.second, item.third, "اطلاعات داده‌شده را قدم‌به‌قدم بررسی کن.")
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
    val kind = parts.getOrNull(1)?.toIntOrNull()?.rem(10) ?: 0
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
