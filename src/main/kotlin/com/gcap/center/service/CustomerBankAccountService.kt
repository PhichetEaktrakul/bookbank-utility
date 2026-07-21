package com.gcap.center.service

import com.gcap.center.model.UpdateCustomerBankAccountRequest
import com.gcap.center.model.UpdateCustomerBankAccountResponse
import java.sql.Statement
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.support.GeneratedKeyHolder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CustomerBankAccountService(private val jdbcTemplate: JdbcTemplate) {

    @Transactional
    fun upsertAndReorder(request: UpdateCustomerBankAccountRequest): UpdateCustomerBankAccountResponse {
        val existing: ExistingRow? = jdbcTemplate.query(
            FIND_ACTIVE_SQL,
            { rs, _ -> ExistingRow(rs.getInt("bankId"), rs.getInt("orderBank")) },
            request.customerId,
            request.bankListId,
            request.accountNumber,
        ).firstOrNull()
        
        val bankId: Int
        val previousOrder: Int
        if (existing != null) {
            jdbcTemplate.update(
                UPDATE_DETAILS_SQL,
                request.accountName,
                request.accountType,
                request.bankBranch,
                existing.bankId,
            )
            bankId = existing.bankId
            previousOrder = existing.orderBank
        } else {
            bankId = insertReturningId(request)
            previousOrder = Int.MAX_VALUE
        }

        jdbcTemplate.update(PARK_TARGET_SQL, bankId)
        jdbcTemplate.update(SHIFT_ROWS_AHEAD_SQL, request.customerId, bankId, previousOrder)
        jdbcTemplate.update(MOVE_TARGET_TO_FRONT_SQL, bankId)

        return UpdateCustomerBankAccountResponse(
            operation = if (existing == null) "INSERT" else "UPDATE",
            bankId = bankId,
            orderBank = 1,
        )
    }
    
    private fun insertReturningId(request: UpdateCustomerBankAccountRequest): Int {
        val keyHolder = GeneratedKeyHolder()
        jdbcTemplate.update({ connection ->
            connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS).apply {
                setInt(1, request.bankListId)
                setString(2, request.accountNumber)
                setString(3, request.accountName)
                setString(4, request.accountType)
                setString(5, request.bankBranch)
                setInt(6, request.customerId)
            }
        }, keyHolder)

        return keyHolder.key?.toInt()
            ?: error("INSERT into dbo.bankAccount returned no generated key")
    }
    
    private data class ExistingRow(val bankId: Int, val orderBank: Int)

    private companion object {
        val FIND_ACTIVE_SQL = """
            SELECT bankId, orderBank
            FROM dbo.bankAccount WITH (UPDLOCK, HOLDLOCK)
            WHERE customerId = ? AND bankListId = ? AND accountNumber = ? AND isDelete = 0
        """.trimIndent()

        val UPDATE_DETAILS_SQL = """
            UPDATE dbo.bankAccount
            SET accountName = ?, accountType = ?, bankBranch = ?
            WHERE bankId = ?
        """.trimIndent()

        val INSERT_SQL = """
            INSERT INTO dbo.bankAccount
                (bankListId, accountNumber, accountName, accountType, bankBranch, customerId, isDelete, orderBank)
            VALUES (?, ?, ?, ?, ?, ?, 0, 0)
        """.trimIndent()

        const val PARK_TARGET_SQL = "UPDATE dbo.bankAccount SET orderBank = 0 WHERE bankId = ?"

        val SHIFT_ROWS_AHEAD_SQL = """
            UPDATE dbo.bankAccount
            SET orderBank = orderBank + 1
            WHERE customerId = ? AND isDelete = 0 AND bankId <> ? AND orderBank < ?
        """.trimIndent()

        const val MOVE_TARGET_TO_FRONT_SQL = "UPDATE dbo.bankAccount SET orderBank = 1 WHERE bankId = ?"
    }
}
