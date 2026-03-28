package com.offlinepe.ussd

object BankFlowMap {
    data class BankFlow(
        val bankName: String,
        val sendMoneyPath: List<String>,
        val identifiers: List<String>
    )

    val flows = listOf(
        BankFlow("SBI", listOf("1", "3", "1"), listOf("State Bank", "SBI")),
        BankFlow("HDFC", listOf("1", "1", "3"), listOf("HDFC")),
        BankFlow("ICICI", listOf("1", "1", "2"), listOf("ICICI")),
        BankFlow("Axis", listOf("1", "3", "2"), listOf("Axis")),
        BankFlow("PNB", listOf("1", "1", "1"), listOf("Punjab National", "PNB")),
        BankFlow("BOB", listOf("1", "2", "1"), listOf("Bank of Baroda", "BOB")),
        BankFlow("Canara", listOf("1", "1", "2"), listOf("Canara")),
        BankFlow("Generic", listOf("1"), listOf())
    )

    fun detectBank(ussdWelcomeText: String): BankFlow {
        return flows.firstOrNull { bank ->
            bank.identifiers.any { id -> ussdWelcomeText.contains(id, ignoreCase = true) }
        } ?: flows.last()
    }
}
