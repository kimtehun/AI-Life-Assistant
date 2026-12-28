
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

    /*
    #7-3
    핵심은 copy()
    MemoEntity는 데이터 클래스이므로 기존 메모의 ID와 작성 시간은 유지하면서 내용만 변경할 수 있어.
    예를들면
    memo.copy(content = "수정된 메모")는
    기존 객체를 직접 변경하는 대신 새로운 데이터 객체를 만들어 DAO에 전달하는 방식이야.
    */
    // 메모 수정
    fun updateMemo(memo: MemoEntity, newContent: String) {
        if (newContent.isBlank()) {
            return
        }

        viewModelScope.launch {
            memoDao.updateMemo(
                memo.copy(content = newContent.trim())
            )
        }
    }

    //#9-1 메모 고정 / 해제 역할하는 함수
    fun togglePin(memo: MemoEntity) {
        viewModelScope.launch {
            memoDao.updateMemo(
                memo.copy(
                    /*
                    #9-1
                    copy()는 기존 메모 객체의 내용을 복사하면서 지정한 값만 변경하므로
                    기존 inPinned가 false일때는 true로
                    기존 inPinned가 true일때는 false로
                    그리고 나머지 id, content, createdAt은 변함 없음
                    마지막으로 루프를 나와서 db에 isPinned의 변경값을 updateMemo를 통해 저장하는 구조
                     */
                    isPinned = !memo.isPinned
                )
            )
        }
    }
}
