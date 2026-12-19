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

//ViewModel은 화면에 직접 SQL을 작성하지 않고, DAO에 작업을 요청하는 중간 관리자

/*
실제로 날짜를 지정하는 기능
기존에는 다음과 같이 제목만 전달했지만
이제는 날짜까지 함께 전달한다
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

    // 할 일 추가
    fun addTask(title: String, dueDate: String) {
        if (title.isBlank()) return

        viewModelScope.launch {
            todoDao.insertTask(
                TodoEntity(
                    title = title.trim(),
                    dueDate = dueDate
                )
            )
        }
    }

    // 완료 상태 변경
    fun updateTask(task: TodoEntity, isCompleted: Boolean) {
        viewModelScope.launch {
            todoDao.updateTask(
                task.copy(isCompleted = isCompleted)
            )
        }
    }

    // 할 일 삭제
    fun deleteTask(task: TodoEntity) {
        viewModelScope.launch {
            todoDao.deleteTask(task)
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