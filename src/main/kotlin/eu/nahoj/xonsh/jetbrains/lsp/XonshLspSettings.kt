package eu.nahoj.xonsh.jetbrains.lsp

import com.intellij.openapi.project.Project
import com.redhat.devtools.lsp4ij.settings.contributors.ServerInitializationOptionsContributor

object XonshLspSettings {
    const val SERVER_ID = "xonsh"

    private val commandSettings = ServerCommandSettings(
        SERVER_ID, "Xonsh Language Server", "xonsh-lsp", XonshInitializationOptionsContributor,
    )

    fun readServerCommand(project: Project): List<String>? = commandSettings.readServerCommand(project)
}

object XonshInitializationOptionsContributor : ServerInitializationOptionsContributor {
    override fun getDefaultInitializationOptionsContent(): String = $$"""
{
  // Note: this JSON is not updated on Xonsh plugin upgrade. To reset it to the
  // latest default, set it to {} and restart the server.
  //
  // This JSON can use IDE macros such as $PROJECT_DIR$.

  // Custom command for xonsh-lsp.
  // This option is interpreted by the plugin and ignored by xonsh-lsp itself.
  //"serverCommand": ["/path/to/xonsh-lsp"],

  // Python analysis backend. See https://github.com/nahoj/xonsh-jetbrains#Install for current recommendations.
  //"pythonBackend": "jedi", // default, built-in
  //"pythonBackend": "pyright",
  //"pythonBackend": "pylsp",

  // Custom command for the "lsp-proxy" backend (not needed for named backends)
  //"pythonBackendCommand": ["my-lsp-server", "--stdio"],

  // Settings sent to the backend during initialization.
  //"backendSettings": { },
  
  "_catchTrailingComma": ""
}
    """.trimIndent()
}
