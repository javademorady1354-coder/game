package ir.javademoradi.gamehouse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MindHouseApp() }
    }
}

@Composable
private fun MindHouseApp() {
    var selected by remember { mutableStateOf<GameCategory?>(null) }
    val palette = lightColorScheme(
        primary = Color(0xFF3157B7), secondary = Color(0xFF008C83),
        background = Color(0xFFF4F6FC), surface = Color.White
    )
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = palette) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                if (selected == null) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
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
                            Text("دسته‌های بازی", Modifier.padding(top = 22.dp, bottom = 4.dp),
                                fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        items(categories) { item -> CategoryCard(item) { selected = item } }
                        item {
                            Text("سازنده: جواد مرادی طیولا",
                                Modifier.fillMaxWidth().padding(vertical = 18.dp),
                                color = Color.Gray, fontSize = 13.sp)
                        }
                    }
                } else {
                    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("بازگشت ←", Modifier.clickable { selected = null }.padding(8.dp),
                            color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(selected!!.emoji + "  " + selected!!.title, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Text(selected!!.description, fontSize = 16.sp)
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Text("این بخش در حال آماده‌سازی است. بازی‌ها پس از پیاده‌سازی و آزمون در این قسمت قرار می‌گیرند.",
                                Modifier.padding(18.dp), fontSize = 15.sp, lineHeight = 25.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(category: GameCategory, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 17.dp)) {
            Text(category.emoji + "  " + category.title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(category.description, Modifier.padding(top = 5.dp), color = Color.DarkGray, fontSize = 13.sp)
        }
    }
}
