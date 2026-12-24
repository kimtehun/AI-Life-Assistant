package com.example.ailifeassistant.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/*
#7-1
2. Room DAO 만들기
이 DAO는 데이터베이스에 저장된 메모를 조회하거나 추가·삭제하는 역할을 담당

    핵심 개념
    - @Query : SQL을 사용해 메모 조회
    - ORDER BY createdAt DESC : 최신 메모부터 정렬
    - Flow<List<MemoEntity>> : 메모 데이터 변경을 지속적으로 관찰
    - @Insert : 메모 저장
    - @Delete : 메모 삭제
*/
@Dao
interface MemoDao {

    @Query("SELECT * FROM memos ORDER BY createdAt DESC")
    fun getAllMemos(): Flow<List<MemoEntity>>

    @Insert
    suspend fun insertMemo(memo: MemoEntity)

    @Delete
    suspend fun deleteMemo(memo: MemoEntity)
}
