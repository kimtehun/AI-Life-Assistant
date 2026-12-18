
package com.example.ailifeassistant.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {

    // 모든 할 일 불러오기
    //ORDER BY id DESC : ID가 '큰' 순서대로 정렬한다
    @Query("SELECT * FROM todo_tasks ORDER BY id DESC")
    fun getAllTasks(): Flow<List<TodoEntity>>

    // 새로운 할 일 추가하기
    @Insert
    suspend fun insertTask(task: TodoEntity)

    // 할 일 수정하기
    @Update
    suspend fun updateTask(task: TodoEntity)

    // 할 일 삭제하기
    @Delete
    suspend fun deleteTask(task: TodoEntity)
}


/*
DAO(Data Access Object)는 데이터베이스에 실제로 명령을 전달하는 역할이야.

예를 들어 할 일을 추가하거나, 목록을 불러오거나, 삭제할 때 DAO를 사용해

핵심 개념 이해하기
코드	의미
@Dao	데이터베이스 명령을 담당하는 클래스 지정
@Query	SQL 문장을 직접 작성
@Insert	데이터 추가
@Update	데이터 수정
@Delete	데이터 삭제
suspend	코루틴을 통해 비동기 실행
Flow	데이터 변경을 관찰하고 자동으로 새 목록 전달

*/