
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
import androidx.lifecycle.ViewModelProvider
import com.example.ailifeassistant.viewmodel.TodoViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import com.example.ailifeassistant.data.TodoEntity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import com.example.ailifeassistant.viewmodel.MemoViewModel
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import com.example.ailifeassistant.data.MemoEntity
import androidx.compose.material.icons.filled.Edit
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.filled.Clear

private val PageBackground = Color(0xFFF5F6FA)
private val MainBlue = Color(0xFF5268D9)
private val DarkText = Color(0xFF20243A)
private val SubText = Color(0xFF777D91)


/*
#2-3 주석
좋아. 이제 핵심 단계야. 기존 대시보드 화면을 Room 데이터베이스와 연결할 차례야.

이번 작업이 끝나면 다음 기능들이 실제 데이터베이스를 통해 작동하게 돼.
- 할 일 추가
- 할 일 삭제
- 완료 상태 변경
- 앱을 종료하고 다시 실행해도 할 일 유지
기존 화면 디자인과 일정·AI 도우미·최근 메모 영역은 그대로 보존할 거야

이번 단계에서 이해할 핵심
기존에는 다음과 같이 작동했어.
기존 방식
버튼 클릭 → Compose 메모리의 목록 변경

앱을 완전히 종료하면 데이터가 사라짐
새로운 방식
버튼 클릭 → ViewModel → DAO → Room 데이터베이스

데이터베이스에 저장되므로 앱을 종료해도 유지됨
*/

//#2-4 할 일 관리 기능에 Room 데이터베이스를 연결하고 영구 저장 기능을 구현 테스트 완료

/*
#2-9
화면에서 날짜별로 할 일을 구분
ex)
- 12월 19일
  - 할 일 A
  - 할 일 B
- 12월 20일
  - 할 일 C
- 날짜 미지정
  - 기존 할 일

#2-10
날짜 필터 기능 추가
1.전체
2.오늘
3.날짜
해당 필터를 누르면 필터에 해당되는 목록만 표시

#4-2
Snackbar 연결하기
- 할 일 저장 성공 → "할 일이 저장되었습니다."
- 제목을 입력하지 않고 추가 → "할 일 제목을 입력해 주세요."
- DB 저장 실패 → "할 일 저장에 실패했습니다."

#7-1 최근 메모 기능 개발
1. 메모 데이터 구조 만들기
2. Room DAO 만들기
3. 기존 데이터베이스에 메모 테이블 추가
4. MemoViewModel 만들기
5. 메모 작성·삭제 기능 구현
6. 대시보드에 최근 메모 표시

#9-2 메모 전체 보기
- 대시보드에는 최근 메모 5개 표시
- 전체 보기 버튼 추가
- 전체 메모 목록 화면
- 전체 목록에서도 검색·수정·삭제·고정 지원
  순서로 개발 예정

#9-3
다음 task
- filter와 count를 이용한 데이터 집계
- 전체 개수와 완료 개수 계산
- 진행률 계산
- Compose의 LinearProgressIndicator 활용

#10-1
완료된 할 일과 미완료 할 일 구분 기능

#10-2 현재는 진행률을 나타내는 %가 전체할일에 대해 표시되고 있으므로
오직 오늘에 할일들을 대상으로 개편하는것이 더 자연스럽기 때문에 코드 교체

#10-3 할 일 정렬 기능 추가
이전엔 현재 날짜와 ID를 기준으로 정렬하는 중인데
이 기능자체를 사용자가 원하는 방식으로 선택해서 정렬하는 기능 추가
1. 날짜순: 마감일이 빠른 순서
2. 최신순: 최근 등록한 할 일부터
3. 미완료 우선: 완료하지 않은 할 일을 위쪽에 표시

#11-1 완료된 할 일과 미완료된 할 일을 일괄 처리하는 기능
-완료된 할 일 일괄 삭제
1. 완료된 할 일이 있는지 확인
2. 완료된 할 일 전체 삭제 버튼 표시
3. 삭제 전 확인 대화상자 표시
4. 확인하면 완료된 할 일만 삭제
5. 미완료 할 일과 날짜 정보는 그대로 유지

#11-3 검색어와 필터 초기화 기능
날짜 필터와 완료 상태 필터까지 기본값으로 되돌리는 기능 추가

*/
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //ViewModel 생성
        val todoViewModel =
            ViewModelProvider(this)[TodoViewModel::class.java]

        val memoViewModel =
            ViewModelProvider(this)[MemoViewModel::class.java]

        setContent {
            AILifeAssistantTheme {

                val snackbarHostState = remember {
                    SnackbarHostState()
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = PageBackground,
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState
                        )
                    }
                ) { innerPadding ->
                    DashboardScreen(
                        todoViewModel = todoViewModel,
                        memoViewModel = memoViewModel,
                        snackbarHostState = snackbarHostState,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    todoViewModel: TodoViewModel,
    memoViewModel: MemoViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    //데이터베이스에 저장된 할일를 TodoViewModel에서 가져와 Compose 화면에서 관찰하는 변수
    val tasks by todoViewModel.tasks.collectAsState()

    //#9-3 count {...}의 뜻 => 할일목록에서 완료된 상태의 할일 갯수
    //count는 조건을 만족하는 개수를 반환하고, filter는 조건을 만족하는 항목 목록을 반환


    //#10-2 코드가 아래쪽에 있기때문에 작동안함 따라서 위로 단순히 올림
    val today = LocalDate.now().toString()
    val tomorrow = LocalDate.now().plusDays(1).toString()

    //#9-4 오늘의 할 일과 전체 할 일 구분
    val todayTasks = tasks.filter { it.dueDate == today }

    //#10-2 오늘 할일에 대해서만 % 표시를 위해 코드 교체
    val completedTasks = todayTasks.count { it.isCompleted }
    val totalTasks = todayTasks.size

    val progress = if (totalTasks > 0) {
        completedTasks.toFloat() / totalTasks
    } else {
        0f
    }

    //#9-3 남은 할일 갯수를 보기위한 변수
    val remainingTasks = totalTasks - completedTasks

    /*
    #10-2
    오늘의 할 일 진행률과 전체 할 일 진행률을 구분해서 표시

    */
    //전체 진행률 변수 추가
    val allCompletedTasks = tasks.count { it.isCompleted }
    val allTotalTasks = tasks.size

    val allProgress = if (allTotalTasks > 0) {
        allCompletedTasks.toFloat() / allTotalTasks
    } else {
        0f
    }

    //#10-2 전체 진행률에 완료율(%)을 표시위한 변수
    val allProgressPercent = (allProgress * 100).toInt()

    //#10-2 상태 메시지 표시를 추가
    val progressMessage = when {
        allTotalTasks == 0 -> "아직 등록된 할 일이 없습니다."
        allProgressPercent == 100 -> "🎉 모든 할 일을 완료했어요!"
        allProgressPercent >= 70 -> "거의 다 끝났어요! 조금만 더 힘내세요."
        allProgressPercent >= 30 -> "좋은 진행이에요! 계속 이어가 봐요."
        else -> "하나씩 차근차근 시작해 봐요!"
    }

    //데이터베이스에 저장된 메모를 MemoViewModel에서 가져와 Compose 화면에서 관찰하는 변수
    val memos by memoViewModel.memos.collectAsState()

    //#5-1
    //할 일 저장중에 로딩을 표시하는 버튼에 활성화 / 비활성화를 제어하기 위함
    val isLoading by todoViewModel.isLoading.collectAsState()

    val statusMessage by todoViewModel.statusMessage.collectAsState()

    //#8-1  메모 검색 기능 추가

    //검색 상태를 나타내는 변수 추가
    var searchQuery by remember {
        mutableStateOf("")
    }

    val filteredMemos = memos.filter { memo ->
        memo.content.contains(
            searchQuery,
            ignoreCase = true
        )
    }


    val upcomingTasks = tasks
        .filter { task ->
            task.dueDate.isNotBlank() &&
                    task.dueDate >= today
        }
        .sortedBy { it.dueDate }

    /*
    LaunchedEffect
    - statusMessage가 변경되면 실행돼.
    - 메시지가 null이 아니면 Snackbar를 표시해.
    - 메시지 표시가 끝나면 ViewModel의 메시지를 초기화해.

    즉, ViewModel은 결과를 전달하고 Compose는 그 결과를 화면에 보여주는 역할을 담당하는 것
    */
    LaunchedEffect(statusMessage) {
        statusMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            todoViewModel.clearStatusMessage()
        }
    }

    var newTask by remember {
        mutableStateOf("")
    }
    //날짜 선택 여부
    var selectedDate by remember {
        mutableStateOf(LocalDate.now())
    }

    //선택한 날짜를 기억하는 상태
    var showDatePicker by remember {
        mutableStateOf(false)
    }

    //필터 상태 변수 추가
    var selectedFilter by remember {
        mutableStateOf("전체")
    }

    //#10-1 완료 상태 필터
    //할 일의 완료 상태를 관리
    //- "전체": 완료 여부와 관계없이 모두 표시
    //- "미완료": 아직 완료하지 않은 할 일만 표시
    //- "완료": 완료한 할 일만 표시
    var selectedStatusFilter by remember {
        mutableStateOf("전체")
    }

    //#10-3 정렬 상태 변수
    var selectedSort by remember {
        mutableStateOf("날짜순")
    }


    //#11-2 할일 검색 상태 변수
    var todoSearchQuery by remember {
        mutableStateOf("")
    }


    //화면에 표시할 목록을 만들기 위한 변수
    //#10-1 날짜 필터와 완료 상태 필터 결합 하기
    //기존 코드 변경
    //#11-1 검색 필터 로직 추가로 코드 변경
    //완료상태 필터 아래부분 추가 및 마지막 matchesDate && matchesStatus 변경
    val filteredTasks = tasks.filter { task ->

        // 날짜 필터
        val matchesDate = when (selectedFilter) {
            "오늘" -> task.dueDate == LocalDate.now().toString()
            "날짜 선택" -> task.dueDate == selectedDate.toString()
            else -> true
        }

        // 완료 상태 필터
        val matchesStatus = when (selectedStatusFilter) {
            "미완료" -> !task.isCompleted
            "완료" -> task.isCompleted
            else -> true
        }

        // 제목 검색 필터
        val matchesSearch = task.title.contains(
            todoSearchQuery,
            ignoreCase = true
        )
        //날짜 조건과 완료 상태 그리고 검색어 포함상태 조건을 모두 만족하는 할 일만 남기는 것

        matchesDate && matchesStatus && matchesSearch
    }

    /*#10-3 할일 정렬 필터 로직
        코드	                    의미
        sortedByDescending	    큰 값부터 내림차순 정렬
        sortedWith	            여러 조건을 조합해 정렬
        compareBy	            첫 번째 정렬 기준 설정
        thenBy	                앞의 기준이 같을 때 추가 기준 적용

        원리
        isCompleted가 Boolean값이기 때문에 true인 완료 할일 항목들은 false인 미완료된 할일항목들은 나중
     */
    val sortedTasks = when (selectedSort) {

        "날짜순" -> filteredTasks.sortedWith(
            compareBy(
                { it.dueDate.isBlank() },
                { it.dueDate }
            )
        )

        "최신순" -> filteredTasks.sortedByDescending {
            it.id
        }

        "미완료 우선" -> filteredTasks.sortedWith(
            compareBy<TodoEntity> {
                it.isCompleted
            }.thenBy {
                it.dueDate
            }
        )

        else -> filteredTasks
    }

    //#11-3 할 일 목록 개수 요약
    //필터에 따른 할일/완료,미완료 갯수 표시 위한 변수들
    val displayedTotal = sortedTasks.size

    val displayedCompleted = sortedTasks.count {
        it.isCompleted
    }

    val displayedIncomplete = displayedTotal - displayedCompleted

    //#3-2 수정할 항목을 기억하도록 하는 변수
    /*
        코드 이해
        - TodoEntity? : 할 일 데이터가 들어갈 수도 있고, 아무것도 없을 수도 있다는 뜻이야.
        - editingTask = task : 현재 선택한 할 일 전체를 저장해.
        - 나중에 수정 창을 열 때 제목과 날짜를 기존 데이터에서 불러올 수 있어.

        수정용 임시 데이터 만들기
            기존 할 일이 있다면
            수정 버튼을 눌렀을 때 editTaskTitle과 editTaskDate에 기존 정보가 자동으로 들어가고

    */
    var editingTask by remember {
        mutableStateOf<TodoEntity?>(null)
    }

    // 수정할 제목
    var editTaskTitle by remember {
        mutableStateOf("")
    }

    // 수정할 날짜
    var editTaskDate by remember {
        mutableStateOf("")
    }

    LaunchedEffect(editingTask?.id) {
        editingTask?.let { task ->
            editTaskTitle = task.title
            editTaskDate = task.dueDate
        }
    }

    /*
    #7-2
    사용자가 입력하는 메모 내용을 기억하는 상태 변수
    */
    var memoInput by remember {
        mutableStateOf("")
    }

    /*
    #3-3 수정 창에 날짜 선택 기능 추가
    */
    var showEditDatePicker by remember {
        mutableStateOf(false)
    }

    /*
    #7-3
    메모 수정 UI 만들기
    좋아. 이제 메모 수정 기능의 마지막 단계인 화면(UI) 연결을 진행하자.
    앞 단계에서 MemoDao와 MemoViewModel에 수정 함수를 추가했으니,
    이번에는 메모 카드에 수정 버튼을 만들고 수정 창을 띄울 거야.

    메모 카드에 수정 버튼 추가

    */
    //현재 수정할 메모 객체
    var editingMemo by remember {
        mutableStateOf<MemoEntity?>(null)
    }

    //수정 창에 입력할 내용
    var editContent by remember {
        mutableStateOf("")
    }

    /*
    #8-2
    메모 삭제 확인 기능 추가
    */
    //메모 삭제 확인 기능 변수
    var deletingMemo by remember {
        mutableStateOf<MemoEntity?>(null)
    }

    //#9-2 전체 메모 화면을 열었는지 여부를 관리하는 변수
    var showAllMemos by remember { mutableStateOf(false) }

    //#11-1 완료된 할일에대해 확인하는 대화상자 상태 변수
    var showDeleteCompletedDialog by remember {
        mutableStateOf(false)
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
            description = "오늘 완료해야 할 작업 (${tasks.count { it.isCompleted }}/${tasks.size})"
        )

        //#9-4 오늘의 할 일 개수 표시
        Text(
            text = "오늘 예정된 할 일: ${todayTasks.size}개",
            color = SubText,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        //#9-3 할 일이 없을 때 안내 메시지 표시를 위해 if(totalTask == 0) {부터 맨아래 까지 감싸준 코드 추가
        if (totalTasks == 0) {
            Text(
                text = "아직 등록된 할 일이 없습니다.",
                color = SubText,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else {
            //#9-3 오늘 할일에 대한 진행률 UI 표시
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "진행률",
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "${(progress * 100).toInt()}% 완료",
                        fontWeight = FontWeight.Bold,
                        color = MainBlue
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                //#9-3 색상 변경을 위한 코드 교체
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth(),
                    color = when {
                        progress == 1f -> Color(0xFF16A36A)
                        progress >= 0.5f -> MainBlue
                        else -> Color(0xFFFFA726)
                    }
                )

                Text(
                    text = "남은 할 일: ${remainingTasks}개",
                    color = SubText,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )

                //#9-3 모든 할 일 완료 시 완료 메시지 표시 추가
                if (totalTasks > 0 && completedTasks == totalTasks) {
                    Text(
                        text = "🎉 모든 할 일을 완료했어요!",
                        color = MainBlue,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            //#10-2 전체 할 일 진행률 UI 추가
            // 전체 할 일 진행률
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    text = "전체 진행률",
                    fontSize = 14.sp,
                    color = DarkText
                )

                Text(
                    //전체 진행율의 퍼센트 효과 UI 추가 ($allProgressPercent%)
                    text = "$allCompletedTasks / $allTotalTasks 완료 ($allProgressPercent%)",
                    fontSize = 12.sp,
                    color = SubText
                )

                LinearProgressIndicator(
                    progress = { allProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    color = MainBlue
                )

                //#10-2
                Text(
                    text = progressMessage,
                    fontSize = 12.sp,
                    color = SubText,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

        }


        //#11-1 완료된 할 일 일괄 삭제 버튼 UI 추가
        if (allCompletedTasks > 0) {
            OutlinedButton(
                onClick = {
                    showDeleteCompletedDialog = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("완료된 할 일 모두 삭제")
            }
        }

        //#11-2 할 일 검색창 UI 추가
        OutlinedTextField(
            value = todoSearchQuery,
            onValueChange = {
                todoSearchQuery = it
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("할 일 검색")
            },
            placeholder = {
                Text("검색할 할 일 제목을 입력하세요")
            },
            singleLine = true,
            //#11-2 검색어 초기화 버튼 UI 추가
            trailingIcon = {
                if (todoSearchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            todoSearchQuery = ""
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "검색어 지우기"
                        )
                    }
                }
            }
        )

        //#11-2 검색 결과 개수 표시 기능 추가
        if (todoSearchQuery.isNotBlank()) {
            Text(
                text = "검색 결과: ${sortedTasks.size}개",
                color = SubText,
                fontSize = 12.sp,
                modifier = Modifier.padding(
                    top = 4.dp,
                    bottom = 8.dp
                )
            )
        }

        //#11-3 날짜필터 / 완료상태 필터 초기화 버튼 추가
        OutlinedButton(
            onClick = {
                todoSearchQuery = ""
                selectedFilter = "전체"
                selectedStatusFilter = "전체"
                selectedSort = "날짜순"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("검색 및 필터 초기화")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            listOf("전체", "오늘", "날짜 선택").forEach { filter ->

                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = {
                        selectedFilter = filter

                        if (filter == "날짜 선택") {
                            showDatePicker = true
                        }
                    },
                    label = {
                        Text(filter)
                    }
                )
            }
        }

        //#10-1 완료 상태 필터 버튼 추가
        // 완료 상태 필터
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("전체", "미완료", "완료").forEach { status ->
                FilterChip(
                    selected = selectedStatusFilter == status,
                    onClick = {
                        selectedStatusFilter = status
                    },
                    label = {
                        Text(status)
                    }
                )
            }
        }

        //#10-3 정렬 방식 선택 UI 추가
        //추가 된 후에는 날짜순 최신순 미완료 우선 이라는 실제 UI글자를 볼수있고 선택할수있다
        // 정렬 방식 선택
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("날짜순", "최신순", "미완료 우선").forEach { sort ->
                FilterChip(
                    selected = selectedSort == sort,
                    onClick = {
                        selectedSort = sort
                    },
                    label = {
                        Text(sort)
                    }
                )
            }
        }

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

                // 할 일 입력
                OutlinedTextField(
                    value = newTask,
                    onValueChange = { newTask = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("새로운 할 일을 입력하세요")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    )
                )

                //날짜 선택 버튼 추가
                TextButton(
                    onClick = {
                        showDatePicker = true
                    }
                ) {
                    Text(
                        text = "예정 날짜: $selectedDate"
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                //기존에는 제목이 비어 있으면 ViewModel의 addTask() 자체가 호출되지 않았어.
                //그러면 ViewModel에 작성한 다음 검증 코드도 실행되지 않겠지?
                /*
                    ToDoViewModel.kt 참고
                    if (title.isBlank()) {
                    _statusMessage.value = "할 일 제목을 입력해 주세요."
                    return
                */
                //이제는 빈 제목이어도 ViewModel까지 전달하므로 입력 오류 메시지를 표시할 수 있어
                Button(
                    onClick = {
                        todoViewModel.addTask(
                            newTask,
                            selectedDate.toString()
                        )

                        if (newTask.isNotBlank()) {
                            newTask = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                ) {
                    if(isLoading){
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("저장 중...")
                    } else {
                        Text("할 일 추가")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                //#11-3 할 일 목록 개수 요약 UI 추가
                Text(
                    text = "전체 ${displayedTotal}개  |  완료 ${displayedCompleted}개  |  미완료 ${displayedIncomplete}개",
                    color = SubText,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 할 일 목록
                    // 날짜를 기준으로 할 일 그룹화
                    //#10-3
                    //#11-2 검색 결과가 없을 때 안내 메시지 표시 기능 추가 위해
                    // if (sortedTasks.isEmpty())..else..로 감싸줌
                    //sortedTasks에 데이터가 없으면 검색결과가 없다고 읽을수있도록 표시
                    //sortedTasks에 데이터가 있다면 원래 원래 화면 보여줌
                    if (sortedTasks.isEmpty()) {

                        Text(
                            text = if (todoSearchQuery.isNotBlank()) {
                                "검색 결과가 없습니다."
                            } else {
                                "표시할 할 일이 없습니다."
                            },
                            color = SubText,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )

                    } else {
                        // 날짜를 기준으로 할 일 그룹화
                        sortedTasks.groupBy { it.dueDate }.forEach { (date, dateTasks) ->

                            Column {

                                // 날짜별 제목 표시
                                Text(
                                    text = when {
                                        date.isBlank() -> "날짜 미지정"
                                        date == LocalDate.now().toString() -> "오늘 ($date)"
                                        else -> date
                                    },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MainBlue
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // 해당 날짜의 할 일 목록
                                dateTasks.forEachIndexed { index, task ->

                                    TaskItem(
                                        title = task.title,
                                        isCompleted = task.isCompleted,
                                        onCheckedChange = { checked ->
                                            todoViewModel.updateTask(task, checked)
                                        },
                                        onEdit = {
                                            editingTask = task

                                        },
                                        onDelete = {
                                            todoViewModel.deleteTask(task)
                                        }
                                    )

                                    if (index < dateTasks.lastIndex) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))
                        }
                    }

            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        /*
        #6-1
        대시보드 기능 확장
            현재 할 일 관리 기능은 추가·수정·삭제·완료 체크·날짜별 관리까지 구현했어.
            다음은 대시보드의 정적인 영역을 실제 기능으로 바꾸자

        1. 다가오는 일정
        기존 할 일 데이터에서 오늘 이후의 일정을 가져와 표시하기
        */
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
                if (upcomingTasks.isEmpty()) {

                    Text(
                        text = "예정된 일정이 없습니다.",
                        color = SubText,
                        fontSize = 14.sp
                    )

                } else {

                    upcomingTasks.forEachIndexed { index, task ->

                        val dateLabel = when (task.dueDate) {
                            today -> "오늘"
                            tomorrow -> "내일"
                            else -> task.dueDate
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFE9EDFF)
                            ) {
                                Text(
                                    text = dateLabel,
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

                            Text(
                                text = task.title,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkText,
                                fontSize = 15.sp
                            )
                        }

                        if (index != upcomingTasks.lastIndex) {
                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(
                                color = Color(0xFFF0F1F5)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                        }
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

        //
        /*
        #7-2 최근 메모
        좋아. 현재 코드는 메모 하나를 직접 작성해 둔 정적인 Card야.
        이제 이 부분을 Room 데이터베이스에서 가져온 실제 메모 목록으로 바꿔보자.
        현재 MemoEntity에는 제목이 따로 없고 content 하나만 있으므로, 우선 메모 내용을 표시하는 형태로 구현할게.

        3. 이번 코드에서 알아둘 개념
        코드	역할
        memos.isEmpty()	    메모가 비어 있는지 확인
        memos.take(5)	    최신 메모 중 최대 5개 선택
        forEach             메모 하나씩 반복
        memo.content	    해당 메모의 실제 내용

        참고로 MemoDao에서 이미 ORDER BY createdAt DESC로 정렬했기 때문에 최신 메모가 먼저 표시돼.
        */
        SectionTitle(
            title = "최근 메모",
            description = "기록한 내용을 빠르게 확인하세요"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            //#8-1 메모 검색창 추가
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("메모 검색")
                },
                singleLine = true
            )

            OutlinedTextField(
                value = memoInput,
                onValueChange = { memoInput = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("기억할 내용을 입력하세요.")
                },
                minLines = 2,
                maxLines = 4
            )
            //#7-2메모 저장 기능 연결
            Button(
                onClick = {
                    memoViewModel.addMemo(memoInput)
                    memoInput = ""
                },
                enabled = memoInput.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("메모 추가")
            }


            //#9-2 전체 보기 버튼 추가 ( 변경 )
            TextButton(
                onClick = {
                    showAllMemos = !showAllMemos
                }
            ) {
                Text(
                    if (showAllMemos) "접기" else "전체 보기"
                )
            }

            //#8-1 메모 목록 변경
            if (filteredMemos.isEmpty()) {
                Text(
                    text = if (searchQuery.isBlank()) {
                        "아직 작성된 메모가 없습니다."
                    } else {
                        "검색 결과가 없습니다."
                    },
                    color = SubText,
                    fontSize = 13.sp
                )
            } else {
                //#9-2 전체 메모 표시 기능 추가 ( 코드 변경 )
                //기존코드(무조건 최근 메모 5개만 표시)에서 변경(showAllMemos에 따라 메모 표시갯수 달라짐)
                //false : 최근메모 5개 / true : 전체 메모 표시
                (if (showAllMemos) filteredMemos else filteredMemos.take(5))
                    .forEach { memo ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            //#8-1에서 수정된 코드 ( 메모 내용 아래 작성된 날짜와 시간이 표기 되는 코드 )
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                //#8-2 메모 내용이 길어졌을 때 화면을 깔끔하게 유지하는 기능
                                Text(
                                    text = memo.content,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkText,
                                    fontSize = 15.sp,
                                    //#8-2 최대높이 3줄, 오버플로우시 ... 처리 추가 선언
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = formatMemoDate(memo.createdAt),
                                    color = SubText,
                                    fontSize = 11.sp
                                )
                            }
                            //#7-3 메모 카드에 수정 버튼 추가
                            IconButton(
                                onClick = {
                                    editingMemo = memo
                                    editContent = memo.content
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "메모 수정",
                                    tint = Color.Gray
                                )
                            }
                            //#8-2 삭제 버튼 변경
                            IconButton(
                                onClick = {
                                    deletingMemo = memo
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "메모 삭제",
                                    tint = Color.Gray
                                )
                            }

                            //#9-1 메모 카드에 고정 버튼 추가 (파란색-> 고정 , 회색-> 고정안됨)
                            IconButton(
                                onClick = {
                                    memoViewModel.togglePin(memo)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = if (memo.isPinned) "고정 해제" else "메모 고정",
                                    tint = if (memo.isPinned) MainBlue else Color.LightGray
                                )
                            }
                        }
                    }
                }
            }
            //#7-3 수정 창 만들기
            if (editingMemo != null) {
                AlertDialog(
                    onDismissRequest = {
                        editingMemo = null
                    },
                    title = {
                        Text("메모 수정")
                    },
                    text = {
                        OutlinedTextField(
                            value = editContent,
                            onValueChange = {
                                editContent = it
                            },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text("메모 내용을 입력하세요.")
                            }
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                editingMemo?.let { memo ->
                                    memoViewModel.updateMemo(
                                        memo,
                                        editContent
                                    )
                                }
                                editingMemo = null
                            },
                            enabled = editContent.isNotBlank()
                        ) {
                            Text("저장")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                editingMemo = null
                            }
                        ) {
                            Text("취소")
                        }
                    }
                )
            }
        }
    }

    if (showDatePicker) {

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        )

        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            selectedDate = Instant.ofEpochMilli(it)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }

                        showDatePicker = false
                    }
                ) {
                    Text("확인")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text("취소")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (editingTask != null) {
        AlertDialog(
            onDismissRequest = {
                editingTask = null
            },
            title = {
                Text("할 일 수정")
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = editTaskTitle,
                        onValueChange = {
                            editTaskTitle = it
                        },
                        label = {
                            Text("할 일 제목")
                        },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    //#3-3에서 교체됨
                    TextButton(
                        onClick = {
                            showEditDatePicker = true
                        }
                    ) {
                        Text(
                            text = if (editTaskDate.isBlank()) {
                                "날짜 선택"
                            } else {
                                "날짜: $editTaskDate"
                            }
                        )
                    }
                }
            },
            //#3-3 수정 창의 저장 버튼을 실제 데이터베이스와 연결을 위해 변경된 코드
            confirmButton = {
                TextButton(
                    onClick = {
                        editingTask?.let { task ->
                            todoViewModel.editTask(
                                task = task,
                                newTitle = editTaskTitle,
                                newDueDate = editTaskDate
                            )
                        }

                        editingTask = null
                    },
                    enabled = editTaskTitle.isNotBlank()
                ) {
                    Text("저장")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        editingTask = null
                    }
                ) {
                    Text("취소")
                }
            }
        )
    }

    if (showEditDatePicker) {
        val editDatePickerState = rememberDatePickerState()

        DatePickerDialog(
            onDismissRequest = {
                showEditDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        editDatePickerState.selectedDateMillis?.let { millis ->
                            editTaskDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toString()
                        }

                        showEditDatePicker = false
                    }
                ) {
                    Text("확인")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showEditDatePicker = false
                    }
                ) {
                    Text("취소")
                }
            }
        ) {
            DatePicker(
                state = editDatePickerState
            )
        }
    }

    //#8-2 삭제 확인 다이얼로그
    if (deletingMemo != null) {
        AlertDialog(
            onDismissRequest = {
                deletingMemo = null
            },
            title = {
                Text("메모 삭제")
            },
            text = {
                Text("이 메모를 정말 삭제하시겠습니까?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deletingMemo?.let { memo ->
                            memoViewModel.deleteMemo(memo)
                        }
                        deletingMemo = null
                    }
                ) {
                    Text("삭제")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        deletingMemo = null
                    }
                ) {
                    Text("취소")
                }
            }
        )
    }

    //#11-1 완료된 할일 삭제 버튼 클릭시 삭제를 확인해주는 대화상자 추가
    //- showDeleteCompletedDialog = true: 대화상자 열기
    //- showDeleteCompletedDialog = false: 대화상자 닫기
    //- confirmButton: 실제 삭제 실행
    //- dismissButton: 삭제하지 않고 취소
    if (showDeleteCompletedDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteCompletedDialog = false
            },
            title = {
                Text("완료된 할 일 삭제")
            },
            //#11-1 삭제 버튼에서 삭제 문구 수정
            text = {
                Text(
                    text = "완료된 할 일 ${allCompletedTasks}개를 모두 삭제하시겠습니까?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        todoViewModel.deleteCompletedTasks()
                        showDeleteCompletedDialog = false
                    }
                ) {
                    Text("삭제")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteCompletedDialog = false
                    }
                ) {
                    Text("취소")
                }
            }
        )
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

/*
#3-1
이번 기능은 다음 순서로 구현할게.
1. 각 할 일 오른쪽에 수정 버튼 추가
2. 수정 버튼을 누르면 수정 화면 표시
3. 기존 제목과 날짜 불러오기
4. 변경 후 저장
5. Room 데이터베이스에 수정 내용 반영

수정 버튼을 연결할 콜백을 추가
onEdit: () -> Unit 부분
*/
@Composable
fun TaskItem(
    title: String,
    isCompleted: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Checkbox(
            checked = isCompleted,
            onCheckedChange = onCheckedChange
        )

        Text(
            text = title,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp,
            color = if (isCompleted) {
                SubText
            } else {
                DarkText
            },
            textDecoration = if (isCompleted) {
                TextDecoration.LineThrough
            } else {
                TextDecoration.None
            }
        )

        TextButton(
            onClick = onEdit
        ) {
            Text(
                text = "수정",
                color = MainBlue,
                fontSize = 12.sp
            )
        }

        TextButton(
            onClick = onDelete
        ) {
            Text(
                text = "삭제",
                color = Color.Red,
                fontSize = 12.sp
            )
        }
    }
}
/*
#8-1 메모 작성 날짜 / 시간 표시 구현

*/
fun formatMemoDate(timestamp: Long): String {
    val formatter = java.text.SimpleDateFormat(
        "yyyy.MM.dd HH:mm",
        java.util.Locale.KOREA
    )

    return formatter.format(java.util.Date(timestamp))
}