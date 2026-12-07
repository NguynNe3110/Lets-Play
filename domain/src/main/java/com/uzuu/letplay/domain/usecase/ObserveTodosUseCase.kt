package com.uzuu.letplay.domain.usecase

import com.uzuu.letplay.domain.model.Todo
import com.uzuu.letplay.domain.repository.TodoRepository
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.shared.extension.asAppResult
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class ObserveTodosOutput(val todos: List<Todo>) :
    BaseOutput,
    List<Todo> by todos

class ObserveTodosUseCase @Inject constructor(private val repository: TodoRepository) {

    operator fun invoke(): Flow<Result<ObserveTodosOutput>> = repository.getTodosFlow().map(::ObserveTodosOutput).asAppResult()
}
