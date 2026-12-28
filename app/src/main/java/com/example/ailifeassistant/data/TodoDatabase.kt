
package com.example.ailifeassistant.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

//이번 파일은 앞에서 만든 TodoEntity와 TodoDao를 실제 데이터베이스로 연결하는 역할이다

/*
Room 데이터베이스의 설정이야.
- entities: 데이터베이스에 저장할 테이블
- version: 데이터베이스 구조 버전
- exportSchema: 스키마 파일 내보내기 설정

#2-6
이번 단계는 기존 할 일 데이터를 보존하면서 데이터베이스에 날짜 항목을 추가하는 작업이야.

여기서 중요한 개념이 하나 있어. 데이터베이스 구조가 바뀌면 Room에 변경 사실을 알려줘야 해. 이 과정을 **데이터베이스 마이그레이션(Migration)**이라고 해.

기존 데이터를 삭제하고 새로 만드는 방식이 아니라, 기존 테이블에 날짜 열 하나를 추가하는 방식으로 진행한다는 말

기존 할 일들의 dueDate에는 빈 문자열이 들어가므로 기존 데이터도 보존할 수 있어.

#7-1
3. 기존 데이터베이스에 메모 테이블 추가
Entity 등록 -> MemoDao 연결 -> Migration 추가 -> Migration 등록

#9-1
메모 고정(pin)기능 추가를 위한 마이그레이션 필요
따라서 버전을 4로올리고 MIGRATION_3_4 코드 추가
*/
@Database(
    entities = [TodoEntity::class, MemoEntity::class],
    version = 4,
    exportSchema = false
)
abstract class TodoDatabase : RoomDatabase() {

    //앞에서 만든 DAO를 데이터베이스에서 사용할 수 있도록 연결해 주는 부분이다
    abstract fun todoDao(): TodoDao
    //-MemoDao 연결
    abstract fun memoDao(): MemoDao

    companion object {

        //앱에서 데이터베이스 객체를 여러 번 만들지 않고 하나의 인스턴스를 공유하기 위한 구조
        @Volatile
        private var INSTANCE: TodoDatabase? = null

        // 데이터베이스 버전 1에서 2로 변경
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE todo_tasks ADD COLUMN dueDate TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        //Migration 추가
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS memos (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                content TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
                )
            }
        }

        //#9-1 메모 고정기능 추가를 위해 마이그레이션 변수 필요
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE memos ADD COLUMN isPinned INTEGER NOT NULL DEFAULT 0"
                )
            }
        }


        //실제 데이터베이스를 생성하거나 기존 데이터베이스를 불러오는 부분
        fun getDatabase(context: Context): TodoDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TodoDatabase::class.java,
                    "ai_life_assistant_database"
                )
                    //Migration 등록 (코드 수정)
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4
                    )
                    .build()

                INSTANCE = instance

                instance
            }
        }
    }
}
