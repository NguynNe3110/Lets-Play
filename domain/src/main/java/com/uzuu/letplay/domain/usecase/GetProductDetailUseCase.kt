package com.uzuu.letplay.domain.usecase

import com.uzuu.letplay.domain.model.Product
import com.uzuu.letplay.domain.repository.ProductRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

data class GetProductDetailInput(val id: String) : BaseInput

data class GetProductDetailOutput(val product: Product) : BaseOutput

class GetProductDetailUseCase @Inject constructor(private val repository: ProductRepository) {

    suspend operator fun invoke(params: GetProductDetailInput): Result<GetProductDetailOutput> = invoke(params.id)

    suspend operator fun invoke(id: String): Result<GetProductDetailOutput> = runCatchingApp {
        requireCondition(id.isNotBlank(), field = "id", code = "BLANK_ID", message = "Product ID cannot be blank")
        GetProductDetailOutput(repository.getProductById(id).getOrThrow())
    }
}
