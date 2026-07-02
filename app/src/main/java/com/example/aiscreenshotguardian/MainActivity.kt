package com.example.aiscreenshotguardian

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GuardianApp()
        }
    }
}

private enum class Page {
    Home,
    Result,
    History,
    Privacy
}

private data class AnalysisResult(
    val riskLevel: String,
    val summary: String,
    val whatItIs: String,
    val whatItWantsYouToDo: String,
    val thingsToBeCarefulAbout: List<String>,
    val recommendedAction: List<String>,
    val notRecommendedAction: List<String>,
    val uncertainties: List<String>,
    val analysisTime: String,
    val source: String
)

@Composable
private fun GuardianApp() {
    val history = remember { mutableStateListOf<AnalysisResult>() }
    var page by remember { mutableStateOf(Page.Home) }
    var currentResult by remember { mutableStateOf(createHighRiskSmsMock("拍照看看")) }

    GuardianTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when (page) {
                Page.Home -> HomeScreen(
                    onCameraClick = {
                        currentResult = createHighRiskSmsMock("拍照看看")
                        history.add(0, currentResult)
                        page = Page.Result
                    },
                    onGalleryClick = {
                        currentResult = createHighRiskSmsMock("上传截图/照片")
                        history.add(0, currentResult)
                        page = Page.Result
                    },
                    onHistoryClick = { page = Page.History },
                    onPrivacyClick = { page = Page.Privacy }
                )

                Page.Result -> ResultScreen(
                    result = currentResult,
                    onBack = { page = Page.Home }
                )

                Page.History -> HistoryScreen(
                    history = history,
                    onBack = { page = Page.Home },
                    onOpenResult = {
                        currentResult = it
                        page = Page.Result
                    },
                    onClearHistory = { history.clear() }
                )

                Page.Privacy -> PrivacyScreen(
                    onBack = { page = Page.Home }
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onPrivacyClick: () -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "这能点吗",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "看不懂的截图，先让我帮你看一眼。",
                fontSize = 20.sp,
                lineHeight = 28.sp,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(36.dp))
            MainActionButton(
                text = "拍照看看",
                helper = "拍下当前页面，查看风险提醒",
                onClick = onCameraClick
            )
            Spacer(modifier = Modifier.height(16.dp))
            MainActionButton(
                text = "上传截图/照片",
                helper = "选择你想分析的一张图片",
                onClick = onGalleryClick
            )
            Spacer(modifier = Modifier.height(16.dp))
            MainActionButton(
                text = "查看历史",
                helper = "查看本次打开后的分析记录",
                onClick = onHistoryClick
            )
            Spacer(modifier = Modifier.height(24.dp))
            TextButton(onClick = onPrivacyClick) {
                Text(text = "隐私说明", fontSize = 18.sp)
            }
        }
    }
}

@Composable
private fun MainActionButton(
    text: String,
    helper: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = helper, fontSize = 15.sp)
        }
    }
}

@Composable
private fun ResultScreen(
    result: AnalysisResult,
    onBack: () -> Unit
) {
    SimpleScaffold(title = "分析结果", onBack = onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                RiskCard(result = result)
            }
            item {
                SectionCard(title = "建议怎么做", items = result.recommendedAction)
            }
            item {
                SectionCard(title = "需要小心的地方", items = result.thingsToBeCarefulAbout)
            }
            item {
                SectionCard(title = "不建议做什么", items = result.notRecommendedAction)
            }
            item {
                SectionCard(title = "这是什么", body = result.whatItIs)
            }
            item {
                SectionCard(title = "它想让你做什么", body = result.whatItWantsYouToDo)
            }
            item {
                SectionCard(title = "不确定的地方", items = result.uncertainties)
            }
            item {
                Text(
                    text = "分析时间：${result.analysisTime}",
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun RiskCard(result: AnalysisResult) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE5E0)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "风险等级：${result.riskLevel}",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF9F1239)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = result.summary,
                fontSize = 19.sp,
                lineHeight = 28.sp,
                color = Color(0xFF3F1D1D)
            )
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    body: String? = null,
    items: List<String> = emptyList()
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (body != null) {
                Text(
                    text = body,
                    fontSize = 18.sp,
                    lineHeight = 27.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            items.forEach { item ->
                Text(
                    text = "• $item",
                    fontSize = 18.sp,
                    lineHeight = 27.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun HistoryScreen(
    history: List<AnalysisResult>,
    onBack: () -> Unit,
    onOpenResult: (AnalysisResult) -> Unit,
    onClearHistory: () -> Unit
) {
    var showClearDialog by remember { mutableStateOf(false) }

    SimpleScaffold(title = "历史记录", onBack = onBack) {
        if (history.isEmpty()) {
            EmptyHistory()
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(history) { item ->
                        HistoryItem(
                            result = item,
                            onClick = { onOpenResult(item) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { showClearDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(text = "清除历史", fontSize = 18.sp)
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(text = "确认清除历史") },
            text = { Text(text = "清除后，本机当前保存的分析记录会被删除。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearDialog = false
                    }
                ) {
                    Text(text = "确认清除")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(text = "取消")
                }
            }
        )
    }
}

@Composable
private fun HistoryItem(
    result: AnalysisResult,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = result.riskLevel,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9F1239)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = result.source,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = result.summary,
                fontSize = 17.sp,
                lineHeight = 25.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = result.analysisTime,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyHistory() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "还没有分析记录。",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "你可以拍照或上传图片，让我帮你看看。",
            fontSize = 18.sp,
            lineHeight = 27.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun PrivacyScreen(onBack: () -> Unit) {
    SimpleScaffold(title = "隐私说明", onBack = onBack) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                SectionCard(
                    title = "我们怎么处理图片",
                    items = listOf(
                        "只有你主动拍照或选择图片后，才会进行分析。",
                        "当前版本只是本地模拟分析，不会上传图片。",
                        "当前版本不默认保存原图。"
                    )
                )
            }
            item {
                SectionCard(
                    title = "我们不会做什么",
                    items = listOf(
                        "不会自动读取相册。",
                        "不会后台读取短信或通知。",
                        "不会读取通讯录。",
                        "不会替你点击按钮或转账。"
                    )
                )
            }
            item {
                SectionCard(
                    title = "历史记录",
                    items = listOf(
                        "历史记录只保存文字分析和风险等级。",
                        "你可以在历史记录页清除本机记录。",
                        "请不要上传含完整密码或完整验证码的图片，除非你确认需要分析。"
                    )
                )
            }
        }
    }
}

@Composable
private fun SimpleScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text(text = "返回", fontSize = 18.sp)
                }
                Text(
                    text = title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.width(68.dp))
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun GuardianTheme(content: @Composable () -> Unit) {
    val colorScheme = androidx.compose.material3.lightColorScheme(
        primary = Color(0xFF0F766E),
        onPrimary = Color.White,
        background = Color(0xFFF8F5EF),
        onBackground = Color(0xFF202124),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF202124),
        onSurfaceVariant = Color(0xFF5F6368)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

private fun createHighRiskSmsMock(source: String): AnalysisResult {
    return AnalysisResult(
        riskLevel = "高风险",
        summary = "这像是一条带陌生链接的短信截图，风险很高，先不要点。",
        whatItIs = "这是一张短信页面截图，内容像是在冒充官方通知，要求你点击链接处理账号或领取补贴。",
        whatItWantsYouToDo = "它想让你点开短信里的链接，进入网页后继续填写信息。",
        thingsToBeCarefulAbout = listOf(
            "短信里的链接来源不清楚。",
            "如果页面要求验证码、密码或银行卡，要立刻停下。",
            "限时处理、账号异常等说法常用来催人操作。"
        ),
        recommendedAction = listOf(
            "先不要点击短信链接。",
            "从官方应用或官方电话核实。",
            "可以让可信家人一起看。"
        ),
        notRecommendedAction = listOf(
            "不要输入验证码。",
            "不要填写银行卡或密码。",
            "不要按短信要求转账。"
        ),
        uncertainties = listOf(
            "截图没有显示完整发送方。",
            "我看不到链接打开后的页面。"
        ),
        analysisTime = currentChineseTime(),
        source = source
    )
}

private fun currentChineseTime(): String {
    val formatter = DateTimeFormatter.ofPattern("yyyy年M月d日 HH:mm", Locale.CHINA)
    return LocalDateTime.now().format(formatter)
}

@Preview(showBackground = true, name = "首页预览")
@Composable
private fun HomeScreenPreview() {
    GuardianApp()
}
