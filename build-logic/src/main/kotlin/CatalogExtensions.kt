import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.the

internal val Project.libs: VersionCatalog
    get() = the<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.library(alias: String): Provider<MinimalExternalModuleDependency> =
    findLibrary(alias).orElseThrow {
        IllegalArgumentException("Library '$alias' not found in catalog '$name'")
    }

internal fun VersionCatalog.version(alias: String): String {
    val constraint =
        findVersion(alias).orElseThrow {
            IllegalArgumentException("Version '$alias' not found in catalog '$name'")
        }
    return constraint.requiredVersion.takeIf {
        it.isNotEmpty()
    }
        ?: throw IllegalArgumentException("Version '$alias' in catalog '$name' has no required version: $constraint")
}
