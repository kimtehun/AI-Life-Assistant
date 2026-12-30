package com.example.ailifeassistant.viewmodel


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ailifeassistant.data.TodoDatabase
import com.example.ailifeassistant.data.TodoEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

//ViewModel은 화면에 직접 SQL을 작성하지 않고, DAO에 작업을 요청하는 중간 관리자

/*
실제로 날짜를 지정하는 기능
기존에는 다음과 같이 제목만 전달했지만
이제는 날짜까지 함께 전달한다

#3-3 수정한 내용을 실제 데이터베이스에 저장하는 기능

#4-1
StateFlow는 단순히 DB 데이터를 화면에 전달하는 용도로만 사용하는 게 아니야.

저장 상태, 오류 메시지, 로딩 상태 등 화면에 필요한 여러 상태를 전달하는 데에도 사용할 수 있어.

예를 들어 다음과 같은 상태를 전달할 수 있지.
- 할 일 저장 성공
- 할 일 저장 실패
- 제목을 입력하지 않음
*/
class TodoViewModel(application: Application) :
    AndroidViewModel(application) {

    private val todoDao =
        TodoDatabase.getDatabase(application).todoDao()

    // 데이터베이스의 할 일 목록 관찰
    val tasks: StateFlow<List<TodoEntity>> =
        todoDao.getAllTasks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // 저장 결과를 관리하는 StateFlow
    private val _statusMessage = MutableStateFlow<String?>(null)

    /*
    상태를 변경할 수 있는 변수 StateFlow
    String?이므로 문자열 또는 null을 저장할 수 있어.
    - "할 일이 저장되었습니다." → 성공 메시지
    - "할 일 저장에 실패했습니다." → 실패 메시지
    - null → 표시할 메시지 없음
     */
    val statusMessage: StateFlow<String?> =
        _statusMessage.asStateFlow()

    /*
    ViewModel 외부에서는 상태를 읽을 수 있지만 직접 변경하지 못하도록 공개하는 방식

    */
    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    //할 일 저장 중 로딩 상태 표시를 구현 선언
    private val _isLoading = MutableStateFlow(false)

    /*
    isLoading의 역할
    isLoading은 저장 작업의 진행 여부만 담당하는 상태 변수야.
        상황	isLoading
        저장 전	false
        저장 시작	true
        저장 성공	false
        저장 실패	false
*/
    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()


    /*
        #5-4
        공통 예외 처리 함수 만들기
        그래서 TodoViewModel.kt 클래스 내부에 다음과 같은 함수를 추가한다
            - suspend () -> Unit: suspend 함수를 전달받는 람다 타입
            - action(): 전달받은 작업 실행
            - errorMessage: 작업마다 다른 오류 메시지 전달

        action: suspend () -> Unit
        왜 일반적인 () -> Unit이 아니라 suspend () -> Unit으로 선언했을까?
        답은 전달받는 작업 안에서 suspend 함수인 Room DAO를 호출할 수 있도록 하기 위해서
        (suspend는 람다 내부에서 다른 suspend 함수를 호출할 수 있도록 선언하는 역할)
        만약에 suspend를 붙이지않으면 suspend 함수인 todoDao.deleteTask()를 직접 호출할 수 없다
        하지만 suspend라는 키워드를 붙임으로서 일반 함수 / suspend 함수 를 호출 가능한다는 것이고
        이는 반드시 suspend 실행환경에서 호출해야 한다
        주의할 점은 suspend가 코루틴을 자동으로 생성시켜주지 않는다는 것이다
        실제 호출은 이전에 이 코드를 호출한 viewModelScope.launch에서 이루어지고 있다는 것이다
        한마디로 이미 코루틴이 생성된 상태에서 불려지고 있다는 것

        suspend는 해당 함수가 실행 도중 일시 중단될 수 있도록 허용하는 키워드일뿐이다
            개념	        역할
            suspend	    함수의 일시 중단 가능 여부
            launch  	새로운 Coroutine 시작
            return true	함수의 반환값 지정
    */
    private suspend fun executeWithErrorHandling(
        errorMessage: String,
        action: suspend () -> Unit
    ): Boolean {
        return try {
            action()
            true

        //Coroutine이 취소되었을 때 발생하는 예외를 일반적인 저장 실패로 처리하지 않고 다시 던지는 것
        //Coroutine의 취소 기능이 정상적으로 작동하도록 유지하는 목적
        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            _statusMessage.value = errorMessage
            //Coroutine 취소 시에도 finally가 실행되며
            // CancellationException을 다시 던지는 기존 흐름은 유지해야 한다
            false
        }
    }

    // 할 일 추가
    fun addTask(title: String, dueDate: String) {

        if (title.isBlank()) {
            _statusMessage.value = "할 일 제목을 입력해 주세요."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true

            try {
                val success = executeWithErrorHandling(
                    "할 일 저장에 실패했습니다."
                ) {
                    todoDao.insertTask(
                        TodoEntity(
                            title = title.trim(),
                            dueDate = dueDate
                        )
                    )
                }

                if (success) {
                    _statusMessage.value = "할 일이 저장되었습니다."
                }

            } finally {
                _isLoading.value = false
            }
        }
    }

    // 완료 상태 변경
    //#5-3 기존 코드에서 예외처리 완료된 코드
    fun updateTask(task: TodoEntity, isCompleted: Boolean) {
        viewModelScope.launch {
            executeWithErrorHandling(
                "할 일 상태 변경에 실패했습니다."
            ) {
                todoDao.updateTask(
                    task.copy(isCompleted = isCompleted)
                )
            }
        }
    }

    /*
    #3-3 추가됨
    할 일 제목과 날짜 수정

    기존 할 일 데이터를 기반으로 제목과 날짜만 변경해.

    task.copy(...)부분에 대한 설명
    따라서 기존의 다음 정보들은 그대로 유지돼.
    - 할 일 ID
    - 완료 여부
    - 기타 기존 데이터
    그리고 todoDao.updateTask()가 Room 데이터베이스에 변경된 내용을 저장
    */
    //#5-3 기존 코드에서 예외처리 완료된 코드
    fun editTask(task: TodoEntity, newTitle: String, newDueDate: String) {
        if (newTitle.isBlank()) return

        viewModelScope.launch {
            val success = executeWithErrorHandling(
                "할 일 수정에 실패했습니다."
            ) {
                /*
                todoDao.updateTask()
                => suspend 함수이므로 Coroutine 또는 다른 suspend 함수 내부에서 호출이 되어야 한다
                */
                todoDao.updateTask(
                    task.copy(
                        title = newTitle.trim(),
                        dueDate = newDueDate
                    )
                )
            }

            if (success) {
                _statusMessage.value = "할 일이 수정되었습니다."
            }
        }
    }

    // 할 일 삭제
    fun deleteTask(task: TodoEntity) {
        viewModelScope.launch {
            val success = executeWithErrorHandling(
                "할 일 삭제에 실패했습니다."
            ) {
                todoDao.deleteTask(task)
            }

            if (success) {
                _statusMessage.value = "할 일이 삭제되었습니다."
            }
        }
    }

    //#11-1 일괄 삭제 기능 함수 추가
    fun deleteCompletedTasks() {
        viewModelScope.launch {
            todoDao.deleteCompletedTasks()
            _statusMessage.value = "완료된 할 일을 모두 삭제했습니다."
        }
    }

}

/*
개념	역할
AndroidViewModel	Android Application 정보를 사용할 수 있는 ViewModel
todoDao	데이터베이스 명령을 전달하는 객체
StateFlow	현재 할 일 목록의 상태 보관
viewModelScope	ViewModel 생명주기에 맞춰 비동기 작업 실행
addTask()	할 일 추가
updateTask()	완료 여부 변경
deleteTask()	할 일 삭제

StateFlow
>데이터베이스에서 할 일 목록이 변경되면 Flow를 통해 새로운 목록이 전달되고, 화면은 그 상태를 관찰할 수 있다
*/