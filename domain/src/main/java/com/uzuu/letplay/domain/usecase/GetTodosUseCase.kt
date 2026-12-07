package com.uzuu.letplay.domain.usecase

import com.uzuu.letplay.domain.model.Todo
import com.uzuu.letplay.domain.repository.TodoRepository
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.shared.extension.map
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

data class GetTodosOutput(val todos: List<Todo>) :
    BaseOutput,
    List<Todo> by todos

class GetTodosUseCase @Inject constructor(private val todoRepository: TodoRepository) {

    suspend operator fun invoke(): Result<GetTodosOutput> = todoRepository.getTodos().map(::GetTodosOutput)
}
