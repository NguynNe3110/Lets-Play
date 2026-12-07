package com.uzuu.letplay.domain.usecase

import com.uzuu.letplay.domain.model.Todo
import com.uzuu.letplay.domain.repository.TodoRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.shared.extension.map
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

data class ToggleTodoInput(val id: String) : BaseInput

data class ToggleTodoOutput(val todo: Todo) : BaseOutput

class ToggleTodoUseCase @Inject constructor(private val todoRepository: TodoRepository) {

    suspend operator fun invoke(params: ToggleTodoInput): Result<ToggleTodoOutput> = invoke(params.id)

    suspend operator fun invoke(id: String): Result<ToggleTodoOutput> = todoRepository.toggleTodo(id).map(::ToggleTodoOutput)
}
