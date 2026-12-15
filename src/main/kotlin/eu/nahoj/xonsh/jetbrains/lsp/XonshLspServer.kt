package eu.nahoj.xonsh.jetbrains.lsp

import com.intellij.openapi.project.Project
import com.redhat.devtools.lsp4ij.server.ProcessStreamConnectionProvider

class XonshLspServer(project: Project, customCommand: List<String>? = null) : ProcessStreamConnectionProvider(
    resolveCommand(customCommand),
    project.basePath,
) {
    companion object {
        fun resolveCommand(customCommand: List<String>?): List<String> {
            return customCommand
                ?: findExecutable("xonsh-lsp")
                    ?.let { listOf(it) }
                ?: findExecutable("uvx")
                    ?.let { listOf(it, "--from", "xonsh-lsp[jedi]", "xonsh-lsp") }
                ?: findExecutable("pipx")
                    ?.let { listOf(it, "run", "--spec", "xonsh-lsp[jedi]", "xonsh-lsp") }
                ?: listOf("xonsh-lsp")
        }
    }
}
