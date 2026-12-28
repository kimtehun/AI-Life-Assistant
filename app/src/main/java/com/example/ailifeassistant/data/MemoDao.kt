package com.example.ailifeassistant.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import androidx.room.Update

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

#7-3

*/
@Dao
interface MemoDao {

    /*
    #9-1
    먼저 고정된 메모가 목록 최상단에 표시되도록 데이터 조회 순서 변경(pin된것이 맨위에 가게끔)을 위해 코드 변경
    */
    @Query("""
    SELECT * FROM memos
    ORDER BY isPinned DESC, createdAt DESC
""")
    fun getAllMemos(): Flow<List<MemoEntity>>

    @Update
    suspend fun updateMemo(memo: MemoEntity)

    @Insert
    suspend fun insertMemo(memo: MemoEntity)

    @Delete
    suspend fun deleteMemo(memo: MemoEntity)
}
