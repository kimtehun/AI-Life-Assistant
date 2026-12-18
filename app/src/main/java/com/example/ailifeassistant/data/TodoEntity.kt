package com.example.ailifeassistant.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todo_tasks")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    val isCompleted: Boolean = false
)

/*
코드 이해하기
코드	역할
@Entity	Room 데이터베이스 테이블 지정
tableName	테이블 이름
@PrimaryKey	각 할 일을 구분하는 고유 번호
autoGenerate	번호 자동 생성
title	할 일 제목
isCompleted	완료 여부

예를 들어 다음과 같은 데이터가 저장되는 거야.
id	title	isCompleted
1	Android 공부하기	false
2	GitHub 업로드하기	true
3	일정 확인하기	false
여기서 중요한 개념: TodoEntity는 데이터베이스에 저장할 데이터의 형태를 정의하는 설계도
*/