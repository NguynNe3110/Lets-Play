package com.uzuu.letplay.domain.usecase

import com.uzuu.letplay.domain.model.Todo
import com.uzuu.letplay.domain.repository.TodoRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

data class AddTodoInput(val title: String) : BaseInput

data class AddTodoOutput(val todo: Todo) : BaseOutput

class AddTodoUseCase @Inject constructor(private val todoRepository: TodoRepository) {

    suspend operator fun invoke(params: AddTodoInput): Result<AddTodoOutput> = invoke(params.title)

    suspend operator fun invoke(title: String): Result<AddTodoOutput> = runCatchingApp {
        val cleanTitle = requireNonBlank(
            title,
            field = "title",
            code = "EMPTY_TITLE",
            message = "Tiêu đề không được để trống!"
        )
        AddTodoOutput(todoRepository.addTodo(cleanTitle).getOrThrow())
    }
}
