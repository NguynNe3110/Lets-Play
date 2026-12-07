package com.uzuu.letplay.domain.usecase

import com.uzuu.letplay.domain.model.PagedResult
import com.uzuu.letplay.domain.model.Product
import com.uzuu.letplay.domain.model.ProductFilter
import com.uzuu.letplay.domain.repository.ProductRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.PagingInput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

data class GetProductsInput(override val page: Int = 1, override val pageSize: Int = 10, val filter: ProductFilter? = null) :
    BaseInput,
    PagingInput

data class GetProductsOutput(val pagedProducts: PagedResult<Product>) : BaseOutput

class GetProductsUseCase @Inject constructor(private val repository: ProductRepository) {

    suspend operator fun invoke(params: GetProductsInput): Result<GetProductsOutput> =
        invoke(page = params.page, pageSize = params.pageSize, filter = params.filter)

    suspend operator fun invoke(page: Int = 1, pageSize: Int = 10, filter: ProductFilter? = null): Result<GetProductsOutput> =
        runCatchingApp {
            requireCondition(page > 0, field = "page", code = "INVALID_PAGING", message = "Page and pageSize must be positive")
            requireCondition(pageSize > 0, field = "pageSize", code = "INVALID_PAGING", message = "Page and pageSize must be positive")
            GetProductsOutput(
                repository.getProducts(
                    page = page,
                    pageSize = pageSize,
                    filter = filter
                ).getOrThrow()
            )
        }
}
