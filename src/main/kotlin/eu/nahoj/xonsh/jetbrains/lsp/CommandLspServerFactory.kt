package eu.nahoj.xonsh.jetbrains.lsp

import com.intellij.openapi.project.Project
import com.redhat.devtools.lsp4ij.LanguageServerFactory
import com.redhat.devtools.lsp4ij.client.LanguageClientImpl
import com.redhat.devtools.lsp4ij.server.ProcessStreamConnectionProvider
import com.redhat.devtools.lsp4ij.server.StreamConnectionProvider
import com.redhat.devtools.lsp4ij.settings.contributors.LanguageServerSettingsContributor
import com.redhat.devtools.lsp4ij.settings.contributors.LanguageServerSettingsContributorBase
import com.redhat.devtools.lsp4ij.settings.contributors.ServerInitializationOptionsContributor

/// A stdio language server run by command: the "serverCommand" initialization option if set,
/// else [defaultCommand]. Subclass with a no-arg constructor to register it in plugin.xml.
abstract class CommandLspServerFactory(
    serverId: String,
    serverName: String,
    defaultCommandName: String,
    private val defaultOptions: ServerInitializationOptionsContributor,
    private val defaultCommand: () -> List<String>,
) : LanguageServerFactory {
    private val commandSettings = ServerCommandSettings(serverId, serverName, defaultCommandName, defaultOptions)

    override fun createConnectionProvider(project: Project): StreamConnectionProvider =
        object : ProcessStreamConnectionProvider(
            commandSettings.readServerCommand(project) ?: defaultCommand(),
            project.basePath,
        ) {}

    override fun createLanguageClient(project: Project): LanguageClientImpl =
        LanguageClientImpl(project)

    override fun createLanguageServerSettingsContributor(): LanguageServerSettingsContributor =
        LanguageServerSettingsContributorBase().apply {
            serverInitializationOptionsContributor = defaultOptions
        }
}

/// Default initialization options given as a fixed JSON text.
class StaticInitializationOptions(private val content: String) : ServerInitializationOptionsContributor {
    override fun getDefaultInitializationOptionsContent(): String = content
}
