package kfd.analyzer

import java.io.File
import java.nio.file.Files

data class FileStat(
    val path: String,
    val lines: Int
)

data class ExtensionStat(
    val extension: String,
    val files: Int,
    val lines: Int
)

data class AnalysisResult(
    val byExtension: List<ExtensionStat>,
    val longestFiles: List<FileStat>
)

fun analyzeRepository(root: File): AnalysisResult {
    require(root.isDirectory) {
        "Путь должен указывать на существующий каталог: ${root.path}"
    }

    val allowedExtensions = setOf("kt", "kts", "md")
    val excludedDirectories = setOf(".git", ".gradle", "build")

    val files = root.walkTopDown()
        .onEnter { directory ->
            directory.name !in excludedDirectories &&
                    !Files.isSymbolicLink(directory.toPath())
        }
        .onFail { _, exception ->
            throw exception
        }
        .filter { file ->
            !Files.isSymbolicLink(file.toPath()) &&
                    file.isFile &&
                    file.extension in allowedExtensions
        }
        .map { file ->
            FileStat(
                path = file.relativeTo(root).invariantSeparatorsPath,
                lines = file.useLines { lines -> lines.count() }
            )
        }
        .toList()

    val byExtension = files
        .groupBy { file ->
            file.path.substringAfterLast('.')
        }
        .map { (extension, matchingFiles) ->
            ExtensionStat(
                extension = extension,
                files = matchingFiles.size,
                lines = matchingFiles.sumOf { it.lines }
            )
        }
        .sortedBy { it.extension }

    val longestFiles = files
        .sortedWith(
            compareByDescending<FileStat> { it.lines }
                .thenBy { it.path }
        )
        .take(3)

    return AnalysisResult(
        byExtension = byExtension,
        longestFiles = longestFiles
    )
}