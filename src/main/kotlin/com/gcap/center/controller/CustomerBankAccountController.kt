package com.gcap.center.controller

import com.gcap.center.model.ApiResponse
import com.gcap.center.model.UpdateCustomerBankAccountRequest
import com.gcap.center.model.UpdateCustomerBankAccountResponse
import com.gcap.center.service.CustomerBankAccountService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/gcenter/api/customer")
class CustomerBankAccountController(private val customerBankAccountService: CustomerBankAccountService) {

    // ================================ เพิ่ม/อัปเดต/เรียงลำดับบัญชีธนาคาร =====================================
    @PostMapping("/updateCustomerBankAccount")
    fun updateCustomerBankAccount(
        @Valid @RequestBody request: UpdateCustomerBankAccountRequest,
    ): ResponseEntity<ApiResponse<UpdateCustomerBankAccountResponse>> {
        val result = customerBankAccountService.upsertAndReorder(request)
        val message = if (result.operation == "INSERT") "Bank account created" else "Bank account updated"

        return ResponseEntity.ok(ApiResponse.ok(result, message))
    }
}
