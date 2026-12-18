
package com.example.ailifeassistant.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


//이번 파일은 앞에서 만든 TodoEntity와 TodoDao를 실제 데이터베이스로 연결하는 역할이다

/*
Room 데이터베이스의 설정이야.
- entities: 데이터베이스에 저장할 테이블
- version: 데이터베이스 구조 버전
- exportSchema: 스키마 파일 내보내기 설정
*/
@Database(
    entities = [TodoEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TodoDatabase : RoomDatabase() {

    //앞에서 만든 DAO를 데이터베이스에서 사용할 수 있도록 연결해 주는 부분이다
    abstract fun todoDao(): TodoDao

    companion object {

        //앱에서 데이터베이스 객체를 여러 번 만들지 않고 하나의 인스턴스를 공유하기 위한 구조
        @Volatile
        private var INSTANCE: TodoDatabase? = null

        //실제 데이터베이스를 생성하거나 기존 데이터베이스를 불러오는 부분
        fun getDatabase(context: Context): TodoDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TodoDatabase::class.java,
                    "ai_life_assistant_database"
                ).build()

                INSTANCE = instance

                instance
            }
        }
    }
}
