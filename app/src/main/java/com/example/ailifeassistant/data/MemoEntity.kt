package com.example.ailifeassistant.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/*
#7-1
1. 메모 데이터 구조 만들기
코드 이해하기
    속성	        역할
    id	        메모 고유 번호
    content	    메모 내용
    createdA    메모 작성 시간

    System.currentTimeMillis()는 현재 시간을 밀리초 단위로 반환한다
    이 값을 저장하면 나중에 최신 메모부터 정렬할 수 있다

#9-1
메모 고정 기능(Pin)
자주 확인해야 하는 메모를 목록 상단에 고정하는 기능
고정기능을 사용하기위한 변수 isPinned 추가

*/
@Entity(tableName = "memos")
data class MemoEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val content: String,

    val createdAt: Long = System.currentTimeMillis(),

    val isPinned: Boolean = false
)