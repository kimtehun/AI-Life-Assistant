
package com.example.ailifeassistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ailifeassistant.ui.theme.AILifeAssistantTheme
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.input.ImeAction

private val PageBackground = Color(0xFFF5F6FA)
private val MainBlue = Color(0xFF5268D9)
private val DarkText = Color(0xFF20243A)
private val SubText = Color(0xFF777D91)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AILifeAssistantTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = PageBackground
                ) { innerPadding ->
                    DashboardScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

data class TodoTask(
    val title: String,
    val isCompleted: Boolean = false
)

@Composablegi
fun DashboardScreen(modifier: Modifier = Modifier) {

    val tasks = remember {
        mutableStateListOf(
            TodoTask("Android 프로젝트 진행하기"),
            TodoTask("GitHub에 코드 업로드하기"),
            TodoTask("오늘의 일정 확인하기")
        )
    }

    var newTask by remember {
        mutableStateOf("")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 32.dp)
    ) {
        // 상단 인사말
        Text(
            text = "AI 생활 도우미",
            fontSize = 15.sp,
            color = MainBlue,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "안녕하세요!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "오늘도 계획적인 하루를 시작해 볼까요?",
            fontSize = 14.sp,
            color = SubText
        )

        Spacer(modifier = Modifier.height(28.dp))

        // 오늘의 할 일
        SectionTitle(
            title = "오늘의 할 일",
            description = "오늘 완료해야 할 작업"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                TaskItem(
                    title = "Android 프로젝트 진행하기",
                    status = "진행 중"
                )

                Spacer(modifier = Modifier.height(16.dp))

                TaskItem(
                    title = "GitHub에 코드 업로드하기",
                    status = "예정"
                )

                Spacer(modifier = Modifier.height(16.dp))

                TaskItem(
                    title = "오늘의 일정 확인하기",
                    status = "예정"
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // 다가오는 일정
        SectionTitle(
            title = "다가오는 일정",
            description = "예정된 일정을 확인하세요"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFE9EDFF)
                    ) {
                        Text(
                            text = "오늘",
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 10.dp
                            ),
                            color = MainBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = "프로젝트 개발",
                            fontWeight = FontWeight.SemiBold,
                            color = DarkText,
                            fontSize = 15.sp
                        )

                        Text(
                            text = "AI 생활 도우미 앱 만들기",
                            color = SubText,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // AI 생활 도우미
        SectionTitle(
            title = "AI 생활 도우미",
            description = "AI가 일상 관리를 도와드립니다"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFEAEDFF)
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "✨ AI Assistant",
                    color = MainBlue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "무엇을 도와드릴까요?",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "할 일 정리, 일정 관리, 메모 요약 등을 AI에게 요청할 수 있어요.",
                    fontSize = 13.sp,
                    color = SubText,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = { },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MainBlue
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "AI 도우미 시작하기",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // 최근 메모
        SectionTitle(
            title = "최근 메모",
            description = "기록한 내용을 빠르게 확인하세요"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = "첫 번째 프로젝트",
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "AI 생활 도우미 앱 개발을 시작했다.",
                    color = SubText,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun SectionTitle(
    title: String,
    description: String
) {
    Column {
        Text(
            text = title,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = description,
            fontSize = 12.sp,
            color = SubText
        )
    }
}

@Composable
fun TaskItem(
    title: String,
    status: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(10.dp),
                shape = RoundedCornerShape(50),
                color = MainBlue
            ) {}

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = title,
                fontSize = 14.sp,
                color = DarkText
            )
        }

        Text(
            text = status,
            fontSize = 11.sp,
            color = MainBlue,
            fontWeight = FontWeight.Medium
        )
    }
}
