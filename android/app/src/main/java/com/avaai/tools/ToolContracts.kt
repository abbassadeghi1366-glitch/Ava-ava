package com.avaai.tools

/** A tool proposal is never executed until the user explicitly approves it. */
data class ToolProposal(
    val id: String,
    val name: String,
    val summary: String,
    val requiresConfirmation: Boolean = true
)

sealed interface ToolResult {
    data class Success(val message: String) : ToolResult
    data class Failure(val message: String) : ToolResult
    data object Cancelled : ToolResult
}

interface AvaTool {
    val name: String
    suspend fun execute(arguments: Map<String, String>): ToolResult
}

class ToolManager(tools: List<AvaTool>) {
    private val byName = tools.associateBy { it.name }

    suspend fun execute(
        proposal: ToolProposal,
        arguments: Map<String, String>,
        userApproved: Boolean
    ): ToolResult {
        if (proposal.requiresConfirmation && !userApproved) return ToolResult.Cancelled
        val tool = byName[proposal.name]
            ?: return ToolResult.Failure("ابزار موردنظر در دسترس نیست.")
        return tool.execute(arguments)
    }
}
