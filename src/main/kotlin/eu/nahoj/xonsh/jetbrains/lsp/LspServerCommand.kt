package eu.nahoj.xonsh.jetbrains.lsp

import com.google.gson.JsonParser
import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.execution.util.ProgramParametersUtil
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.project.Project
import com.redhat.devtools.lsp4ij.settings.GlobalLanguageServerSettings
import com.redhat.devtools.lsp4ij.settings.contributors.ServerInitializationOptionsContributor

/// Looks up [baseName] in the real user PATH, as opposed to the environment from
/// which the IDE was run. Handles the Windows executable extensions (.exe, .bat...).
fun findExecutable(baseName: String): String? =
    // Deprecated method but the replacement is since 2026.3 and @Experimental
    PathEnvironmentVariableUtil.findExecutableInPathOnAnyOS(baseName)?.absolutePath

/// Reads the optional "serverCommand" array from a language server's initialization options
/// (Language Server settings → [serverName] → Configuration). The option is interpreted by the
/// plugin; servers ignore unknown keys.
///
/// [serverName] must also be the id of a notification group declared in plugin.xml.
class ServerCommandSettings(
    private val serverId: String,
    private val serverName: String,
    private val defaultCommandName: String,
    private val defaultOptions: ServerInitializationOptionsContributor,
) {
    private val emptyJsonObjectRegex = Regex("[{}\\s]*")

    /// [notifyErrors]: whether to notify the user of a parsing error. Pass false when polling.
    fun readServerCommand(project: Project, notifyErrors: Boolean = true): List<String>? {
        val settings = GlobalLanguageServerSettings.getInstance()
            .getLanguageServerSettings(serverId)
            ?: return null

        // Initialize initialization options if empty
        if (settings.initializationOptionsContent?.matches(emptyJsonObjectRegex) ?: false) {
            settings.initializationOptionsContent = defaultOptions.getDefaultInitializationOptionsContent()
        }

        // Reimplement settings.getLanguageServerInitializationOptions() to
        // notify the user of a parsing error instead of silently ignoring it.
        val raw = settings.initializationOptionsContent!!
        val expanded = ProgramParametersUtil.expandPathAndMacros(raw, null, project)
        return try {
            JsonParser.parseString(expanded).asJsonObject
                .get("serverCommand")?.takeIf { !it.isJsonNull }
                ?.asJsonArray
                ?.map { it.asString }
                ?.takeIf { it.isNotEmpty() }
        } catch (e: Exception) {
            if (notifyErrors) notifyParseError(project, e.message ?: e.javaClass.simpleName)
            null
        }
    }

    private fun notifyParseError(project: Project, detail: String) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup(serverName)
            .createNotification(
                "$serverName: invalid initialization options",
                "Check Language Server settings → $serverName → Configuration. " +
                    "Falling back to default $defaultCommandName command. Exception:<br><blockquote>$detail</blockquote>",
                NotificationType.ERROR,
            )
            .notify(project)
    }
}
