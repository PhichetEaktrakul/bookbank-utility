package com.gcap.center.model

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive

data class UpdateCustomerBankAccountRequest(
    @field:Positive val customerId: Int,
    @field:Positive val bankListId: Int,
    @field:NotBlank val accountNumber: String,
    @field:NotBlank val accountName: String,
    @field:NotBlank val accountType: String,
    @field:NotBlank val bankBranch: String,
)

data class UpdateCustomerBankAccountResponse(
    val operation: String,
    val bankId: Int,
    val orderBank: Int,
)
