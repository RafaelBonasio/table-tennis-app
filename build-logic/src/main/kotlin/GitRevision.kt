import org.gradle.api.Project
import org.gradle.api.provider.Provider

val Project.gitRevision: Provider<String>
    get() = providers.exec {
        commandLine("git", "rev-parse", "--short", "HEAD")
    }.standardOutput.asText.map { it.trim() }