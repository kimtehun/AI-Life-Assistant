
package com.example.ailifeassistant.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow


/*
#2-8
기존 대시보드를 유지하면서 날짜가 같은 할 일끼리 묶어서 표시

무엇이 달라졌을까?
기존에는 할 일을 ID 순서로만 정렬했어.

이제는 다음 기준으로 정렬해.
1. 날짜가 지정된 할 일을 먼저 표시
2. 날짜가 빠른 순서대로 표시
3. 같은 날짜라면 최근 추가한 할 일을 먼저 표시
4. 날짜가 지정되지 않은 기존 할 일은 마지막에 표시
예를 들어 데이터가 다음과 같다면,
할 일	예정 날짜
프로젝트 개발	12월 20일
Kotlin 공부	12월 19일
GitHub 업로드	12월 20일
기존 할 일	미지정
화면에서는 날짜별로 묶기 좋은 순서로 전달되게 돼ㄴ
*/
@Dao
interface TodoDao {

    // 모든 할 일 불러오기
    //ORDER BY id DESC : ID가 '큰' 순서대로 정렬한다
    @Query("""
    SELECT * FROM todo_tasks
    ORDER BY
        CASE WHEN dueDate = '' THEN 1 ELSE 0 END ASC,
        dueDate ASC,
        id DESC
""")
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

    //#11-1 완료된 할일 일괄 삭제
    @Query("DELETE FROM todo_tasks WHERE isCompleted = 1")
    suspend fun deleteCompletedTasks()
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