
package com.example.ailifeassistant.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ailifeassistant.data.MemoEntity
import com.example.ailifeassistant.data.TodoDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MemoViewModel(application: Application) :
    AndroidViewModel(application) {

    private val memoDao =
        TodoDatabase.getDatabase(application).memoDao()

    // 데이터베이스의 메모 목록 관찰
    val memos: StateFlow<List<MemoEntity>> =
        memoDao.getAllMemos().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // 메모 추가
    fun addMemo(content: String) {

        if (content.isBlank()) {
            return
        }

        viewModelScope.launch {
            memoDao.insertMemo(
                MemoEntity(
                    content = content.trim()
                )
            )
        }
    }

    // 메모 삭제
    fun deleteMemo(memo: MemoEntity) {

        viewModelScope.launch {
            memoDao.deleteMemo(memo)
        }
    }
}
