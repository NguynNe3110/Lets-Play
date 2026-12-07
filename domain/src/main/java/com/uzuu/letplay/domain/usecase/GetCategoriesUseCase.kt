package com.uzuu.letplay.domain.usecase

import com.uzuu.letplay.domain.model.Category
import com.uzuu.letplay.domain.repository.ProductRepository
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.shared.extension.map
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

data class GetCategoriesOutput(val categories: List<Category>) :
    BaseOutput,
    List<Category> by categories

class GetCategoriesUseCase @Inject constructor(private val repository: ProductRepository) {

    suspend operator fun invoke(): Result<GetCategoriesOutput> = repository.getCategories().map(::GetCategoriesOutput)
}
