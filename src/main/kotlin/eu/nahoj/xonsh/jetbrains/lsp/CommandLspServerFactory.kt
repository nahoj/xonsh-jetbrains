package eu.nahoj.xonsh.jetbrains.lsp

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.redhat.devtools.lsp4ij.LanguageServerFactory
import com.redhat.devtools.lsp4ij.client.LanguageClientImpl
import com.redhat.devtools.lsp4ij.client.features.LSPClientFeatures
import com.redhat.devtools.lsp4ij.server.ProcessStreamConnectionProvider
import com.redhat.devtools.lsp4ij.server.StreamConnectionProvider
import com.redhat.devtools.lsp4ij.settings.contributors.LanguageServerSettingsContributor
import com.redhat.devtools.lsp4ij.settings.contributors.LanguageServerSettingsContributorBase
import com.redhat.devtools.lsp4ij.settings.contributors.ServerInitializationOptionsContributor

/// A stdio language server run by command: the "serverCommand" initialization option if set,
/// else [defaultCommand]. Subclass with a no-arg constructor to register it in plugin.xml.
///
/// If [requiredExecutable] is set, the server is only started when that executable is in PATH
/// or "serverCommand" is set. Otherwise the user gets a notification that fades out by itself
/// (once per project, until the executable is found), instead of LSP4IJ's sticky start error.
abstract class CommandLspServerFactory(
    serverId: String,
    private val serverName: String,
    defaultCommandName: String,
    private val defaultOptions: ServerInitializationOptionsContributor,
    private val defaultCommand: () -> List<String>,
    private val requiredExecutable: String? = null,
    /// Sentence telling the user how to get [requiredExecutable], e.g. "Install foo."
    private val installHint: String = "",
) : LanguageServerFactory {
    private val commandSettings = ServerCommandSettings(serverId, serverName, defaultCommandName, defaultOptions)

    override fun createConnectionProvider(project: Project): StreamConnectionProvider =
        object : ProcessStreamConnectionProvider(
            commandSettings.readServerCommand(project) ?: defaultCommand(),
            project.basePath,
        ) {}

    override fun createLanguageClient(project: Project): LanguageClientImpl =
        LanguageClientImpl(project)

    override fun createClientFeatures(): LSPClientFeatures =
        requiredExecutable?.let { RequiredExecutableClientFeatures(it) } ?: LSPClientFeatures()

    override fun createLanguageServerSettingsContributor(): LanguageServerSettingsContributor =
        LanguageServerSettingsContributorBase().apply {
            serverInitializationOptionsContributor = defaultOptions
        }

    /// One instance per project. isEnabled is called on every LSP request, hence the cache.
    private inner class RequiredExecutableClientFeatures(private val executable: String) : LSPClientFeatures() {
        @Volatile private var available = true
        @Volatile private var checkedAt = 0L
        @Volatile private var notified = false

        override fun isEnabled(file: VirtualFile): Boolean =
            super.isEnabled(file) && isServerAvailable()

        private fun isServerAvailable(): Boolean {
            val now = System.currentTimeMillis()
            if (now - checkedAt > CHECK_INTERVAL_MS) {
                checkedAt = now
                available = findExecutable(executable) != null ||
                    commandSettings.readServerCommand(project, notifyErrors = false) != null
                if (available) {
                    notified = false
                } else if (!notified) {
                    notified = true
                    notifyMissing()
                }
            }
            return available
        }

        private fun notifyMissing() {
            NotificationGroupManager.getInstance()
                .getNotificationGroup(serverName)
                .createNotification(
                    "$serverName: $executable not found",
                    "<code>$executable</code> is not in PATH. $installHint<br>" +
                        "Or set \"serverCommand\" in Settings → Languages &amp; Frameworks → " +
                        "Language Servers → $serverName → Configuration.",
                    NotificationType.WARNING,
                )
                .setImportant(false) // Let the balloon fade out by itself
                .notify(project)
        }
    }

    private companion object {
        const val CHECK_INTERVAL_MS = 10_000L
    }
}

/// Default initialization options given as a fixed JSON text.
class StaticInitializationOptions(private val content: String) : ServerInitializationOptionsContributor {
    override fun getDefaultInitializationOptionsContent(): String = content
}
