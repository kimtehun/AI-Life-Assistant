package com.example.ailifeassistant.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

/*
날짜별 할 일 관리 기능
현재는 모든 할 일이 하나의 목록에 표시되지만, 이 다음은 날짜를 기준으로 구분할 수 있게 변경

할 일 데이터 구조 확장
먼저 데이터베이스에 날짜 정보를 추가해야 한다

dueDate는 할 일이 예정된 날짜를 저장하는 항목
날짜를 이젠 다음과 같은 문자열 형식으로 저장
    2026-12-19
날짜를 문자열로 저장하면 날짜별 검색과 정렬을 간단하게 처리할 수 있기 때문에 문자열로 저장
*/
@Entity(tableName = "todo_tasks")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    val isCompleted: Boolean = false,

    //#2-6 defaultValue는 SQL 기본값을 지정하는 것이므로 빈 문자열을 나타내는 ''를 넣어야 하므로 수정
    @ColumnInfo(defaultValue = "''")
    val dueDate: String = ""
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