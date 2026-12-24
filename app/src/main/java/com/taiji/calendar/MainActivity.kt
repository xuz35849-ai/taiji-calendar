package com.taiji.calendar

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.nlf.calendar.Solar
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Calendar

private val Ink = Color(0xFF050505)
private val Panel = Color(0xFF12110E)
private val Gold = Color(0xFFD8B66D)
private val DimGold = Color(0xFF88764D)
private val Ivory = Color(0xFFECE5D5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TaijiApp(this) }
    }
}

@Composable
private fun TaijiApp(context: Context) {
    var page by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Gold,
        onBackground = Ivory, onSurface = Ivory
    )) {
        Column(Modifier.fillMaxSize().background(Ink)) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (page) {
                    0 -> HomePage()
                    1 -> CalendarPage()
                    2 -> BaziPage()
                    3 -> AnniversaryPage(context)
                    else -> AboutPage()
                }
            }
            Row(Modifier.fillMaxWidth().background(Color(0xFF0B0A08))
                .border(0.5.dp, Color(0xFF3B321F)), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf("首页", "万年历", "八字", "纪念日", "设置").forEachIndexed { i, name ->
                    Column(Modifier.weight(1f).clickable { page = i }.padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(listOf("☯", "▦", "☰", "✧", "⚙")[i],
                            color = if (page == i) Gold else DimGold, fontSize = 20.sp)
                        Text(name, color = if (page == i) Gold else DimGold, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PageHeader(eyebrow: String, title: String) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 17.dp)) {
        Text(eyebrow, color = DimGold, fontSize = 10.sp, letterSpacing = 2.5.sp)
        Text(title, color = Gold, fontSize = 25.sp, fontWeight = FontWeight.Light)
    }
}

@Composable
private fun BaguaWheel() {
    Box(Modifier.size(222.dp).border(1.dp, Gold.copy(alpha = .7f), CircleShape)
        .padding(9.dp).border(1.dp, DimGold, CircleShape), contentAlignment = Alignment.Center) {
        Text("☯", color = Gold, fontSize = 148.sp, lineHeight = 150.sp)
        val names = listOf("乾", "坎", "艮", "震", "巽", "离", "坤", "兑")
        names.forEachIndexed { index, label ->
            val angle = Math.toRadians(index * 45.0 - 90.0)
            val x = (kotlin.math.cos(angle) * 92).toFloat()
            val y = (kotlin.math.sin(angle) * 92).toFloat()
            Box(Modifier.offset(x.dp, y.dp).size(25.dp).background(Ink, CircleShape),
                contentAlignment = Alignment.Center) {
                Text(label, color = Gold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun Tile(title: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.background(Panel, RoundedCornerShape(12.dp))
        .border(.7.dp, Color(0xFF493C22), RoundedCornerShape(12.dp)).padding(14.dp)) {
        Text(title, color = DimGold, fontSize = 11.sp)
        Spacer(Modifier.height(6.dp))
        Text(value, color = Gold, fontSize = 14.sp)
    }
}

private fun lunarText(date: LocalDate): String = try {
    val lunar = Solar.fromYmd(date.year, date.monthValue, date.dayOfMonth).lunar
    "农历${lunar.monthInChinese}月${lunar.dayInChinese} · ${lunar.yearInGanZhiExact}年"
} catch (_: Exception) { "农历信息暂不可用" }

@Composable
private fun HomePage() {
    val today = LocalDate.now()
    val lunar = remember(today) { lunarText(today) }
    val lunarYear = remember(today) {
        try { Solar.fromYmd(today.year, today.monthValue, today.dayOfMonth).lunar.yearInGanZhiExact }
        catch (_: Exception) { "历法数据加载中" }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally) {
        PageHeader("TAIJI · PERPETUAL CALENDAR", "太极万年历")
        Spacer(Modifier.height(3.dp))
        BaguaWheel()
        Spacer(Modifier.height(17.dp))
        Text(today.format(DateTimeFormatter.ofPattern("yyyy年 MM月 dd日")),
            color = Ivory, fontSize = 23.sp, fontWeight = FontWeight.Light)
        Text("星期${"一二三四五六日"[today.dayOfWeek.value - 1]}", color = DimGold, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        Tile("今日农历", lunar, Modifier.fillMaxWidth().padding(horizontal = 20.dp))
        Spacer(Modifier.height(9.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Tile("干支纪年", lunarYear, Modifier.weight(1f))
            Tile("节气与节日", "日期详情中查看", Modifier.weight(1f))
        }
        Spacer(Modifier.height(22.dp))
        Text("乾 · 坎 · 艮 · 震 · 巽 · 离 · 坤 · 兑", color = DimGold, fontSize = 12.sp)
    }
}

@Composable
private fun CalendarPage() {
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selected by remember { mutableStateOf(LocalDate.now()) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        PageHeader("LUNAR & SOLAR DATE", "万年历")
        Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Text("‹", color = Gold, fontSize = 30.sp, modifier = Modifier.clickable { month = month.minusMonths(1) })
            Text("${month.year}年 ${month.monthValue}月", color = Gold, fontSize = 20.sp)
            Text("›", color = Gold, fontSize = 30.sp, modifier = Modifier.clickable { month = month.plusMonths(1) })
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            "一二三四五六日".forEach { Text(it.toString(), color = DimGold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f)) }
        }
        val cells = List(month.atDay(1).dayOfWeek.value - 1) { 0 } + (1..month.lengthOfMonth()).toList()
        LazyVerticalGrid(columns = GridCells.Fixed(7), modifier = Modifier.fillMaxWidth().height(310.dp).padding(horizontal = 10.dp),
            userScrollEnabled = false) {
            items(cells.size) { index ->
                val day = cells[index]
                Box(Modifier.padding(3.dp).aspectRatio(.88f)
                    .background(if (day > 0 && selected == month.atDay(day)) Color(0xFF49391B) else Color.Transparent,
                        RoundedCornerShape(8.dp)).clickable(enabled = day > 0) { selected = month.atDay(day) },
                    contentAlignment = Alignment.Center) {
                    if (day > 0) Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$day", color = if (selected == month.atDay(day)) Gold else Ivory, fontSize = 15.sp)
                        Text(if (month.atDay(day) == LocalDate.now()) "今" else "",
                            color = Gold, fontSize = 8.sp)
                    }
                }
            }
        }
        Tile("所选公历", selected.format(DateTimeFormatter.ofPattern("yyyy年M月d日")),
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 7.dp))
        Tile("农历与干支", lunarText(selected),
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 5.dp))
        Text("点选日期可查看对应农历及干支年份。", color = DimGold, fontSize = 11.sp,
            modifier = Modifier.padding(18.dp))
    }
}

@Composable
private fun Field(label: String, value: String, onValue: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 7.dp)) {
        Text(label, color = DimGold, fontSize = 11.sp)
        BasicTextField(value, onValue, singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(color = Ivory, fontSize = 15.sp),
            modifier = Modifier.fillMaxWidth().padding(top = 7.dp)
                .background(Panel, RoundedCornerShape(9.dp)).padding(14.dp))
    }
}

@Composable
private fun BaziPage() {
    var date by remember { mutableStateOf("1991-09-21") }
    var hour by remember { mutableStateOf("00") }
    var minute by remember { mutableStateOf("00") }
    var gender by remember { mutableStateOf("男") }
    var result by remember { mutableStateOf<List<String>?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        PageHeader("FOUR PILLARS · FIVE ELEMENTS", "八字排盘")
        Text("输入出生公历日期与当地时间", color = DimGold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 22.dp))
        Field("出生日期（YYYY-MM-DD）", date) { date = it; result = null }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Field("小时（00–23）", hour) { hour = it; result = null }
            Field("分钟（00–59）", minute) { minute = it; result = null }
        }
        Row(Modifier.padding(horizontal = 22.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("男", "女").forEach { option ->
                FilterChip(selected = gender == option, onClick = { gender = option },
                    label = { Text(option) }, colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF49391B), selectedLabelColor = Gold))
            }
        }
        Button(onClick = {
            result = try {
                val p = date.split("-").map { it.toInt() }
                require(p.size == 3 && p[0] in 1900..2100 && p[1] in 1..12 && p[2] in 1..31)
                val h = hour.toInt(); val m = minute.toInt()
                require(h in 0..23 && m in 0..59)
                val lunar = Solar.fromYmdHms(p[0], p[1], p[2], h, m, 0).lunar
                val eight = lunar.eightChar
                listOf(eight.year, eight.month, eight.day, eight.time,
                    "农历：${lunar.monthInChinese}月${lunar.dayInChinese}",
                    "年柱五行：${eight.yearWuXing}",
                    "月柱五行：${eight.monthWuXing}",
                    "日柱五行：${eight.dayWuXing}",
                    "时柱五行：${eight.timeWuXing}",
                    "命造：${gender}命")
            } catch (e: Exception) { listOf("输入有误：请检查日期和时间格式。") }
        }, colors = ButtonDefaults.buttonColors(containerColor = Gold),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp).height(48.dp),
            shape = RoundedCornerShape(10.dp)) { Text("排出四柱八字", color = Ink) }
        result?.let { values ->
            Spacer(Modifier.height(14.dp))
            Tile("四柱（年、月、日、时）", values.take(4).joinToString("    "),
                Modifier.fillMaxWidth().padding(horizontal = 20.dp))
            values.drop(4).forEach { line ->
                Text(line, color = Ivory, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 24.dp, vertical = 5.dp))
            }
            Text("提示：排盘依照历法节气与所选出生地时区；真太阳时校正尚未启用。命理内容仅供传统文化研究。",
                color = DimGold, fontSize = 10.sp, modifier = Modifier.padding(20.dp))
        }
    }
}

@Composable
private fun AnniversaryPage(context: Context) {
    val prefs = remember { context.getSharedPreferences("anniversaries", Context.MODE_PRIVATE) }
    var title by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var items by remember { mutableStateOf(prefs.getStringSet("items", emptySet())?.toList() ?: emptyList()) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        PageHeader("IMPORTANT DAYS", "纪念日")
        Text("生日、相识日、结婚纪念日及重要日子", color = DimGold, fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 22.dp))
        Field("纪念日名称", title) { title = it }
        Field("日期（YYYY-MM-DD）", date) { date = it }
        Button(onClick = {
            if (title.isNotBlank() && date.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                val next = (items + "${title.trim()}|$date").distinct()
                items = next
                prefs.edit().putStringSet("items", next.toSet()).apply()
                title = ""; date = ""
            }
        }, colors = ButtonDefaults.buttonColors(containerColor = Gold),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp), shape = RoundedCornerShape(10.dp)) {
            Text("保存纪念日", color = Ink)
        }
        Spacer(Modifier.height(12.dp))
        if (items.isEmpty()) Text("还没有纪念日，添加一条重要的日子吧。", color = DimGold,
            modifier = Modifier.padding(22.dp))
        items.forEach { item ->
            val parts = item.split("|", limit = 2)
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp)
                .background(Panel, RoundedCornerShape(10.dp)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(parts.firstOrNull() ?: "", color = Gold, fontSize = 14.sp)
                    Text(parts.getOrNull(1) ?: "", color = DimGold, fontSize = 11.sp)
                }
                Text("删除", color = DimGold, modifier = Modifier.clickable {
                    items = items - item
                    prefs.edit().putStringSet("items", items.toSet()).apply()
                })
            }
        }
        Text("纪念日保存在本机。通知提醒将在后续版本接入。", color = DimGold, fontSize = 10.sp,
            modifier = Modifier.padding(20.dp))
    }
}

@Composable
private fun AboutPage() {
    Column(Modifier.fillMaxSize()) {
        PageHeader("PREFERENCES", "设置")
        Tile("主题", "黑金八卦 · 默认主题", Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp))
        Tile("历法", "采用 lunar-java 历法库", Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp))
        Tile("版本", "太极万年历 1.0.0", Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp))
        Tile("说明", "四柱按出生公历时间及节气计算；未校正真太阳时。", Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp))
    }
}
