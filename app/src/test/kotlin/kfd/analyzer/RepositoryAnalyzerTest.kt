package kfd.analyzer


import java.io.File
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class RepositoryAnalyzerTest {

    @TempDir
    lateinit var root: File

    private fun writeFile(path: String, text: String): File {
        val file = File(root, path)
        file.parentFile.mkdirs()
        file.writeText(text)
        return file
    }

    private fun createExample() {
        writeFile("src/A.kt", "package sample\nclass A")
        writeFile("src/B.kt", "package sample\nclass B\n")
        writeFile("README.md", "")
        writeFile("notes.txt", "ignored")
    }

    @Test
    fun groupsFilesByExtension() {
        createExample()

        val result = analyzeRepository(root)

        assertEquals(
            listOf(
                ExtensionStat("kt", 2, 4),
                ExtensionStat("md", 1, 0)
            ),
            result.byExtension
        )
    }

    @Test
    fun sortsLongestFilesByLinesAndPath() {
        createExample()

        val result = analyzeRepository(root)

        assertEquals(
            listOf(
                FileStat("src/A.kt", 2),
                FileStat("src/B.kt", 2),
                FileStat("README.md", 0)
            ),
            result.longestFiles
        )
    }

    @Test
    fun supportsKtsAndSortsExtensions() {
        writeFile("README.md", "readme")
        writeFile("build.gradle.kts", "plugins {}")
        writeFile("Main.kt", "fun main() {}")

        val result = analyzeRepository(root)

        assertEquals(
            listOf("kt", "kts", "md"),
            result.byExtension.map { it.extension }
        )
    }

    @Test
    fun skipsExcludedDirectories() {
        writeFile(".git/hidden.kt", "hidden")
        writeFile("nested/.gradle/hidden.kt", "hidden")
        writeFile("nested/build/hidden.md", "hidden")
        writeFile("src/Visible.kt", "visible")

        val result = analyzeRepository(root)

        assertEquals(
            listOf(ExtensionStat("kt", 1, 1)),
            result.byExtension
        )

        assertEquals(
            listOf(FileStat("src/Visible.kt", 1)),
            result.longestFiles
        )
    }

    @Test
    fun selectsOnlyThreeLongestFiles() {
        writeFile("a.kt", "1")
        writeFile("b.kt", "1\n2\n3\n4")
        writeFile("c.kt", "1\n2\n3")
        writeFile("d.kt", "1\n2")

        val result = analyzeRepository(root)

        assertEquals(
            listOf(
                FileStat("b.kt", 4),
                FileStat("c.kt", 3),
                FileStat("d.kt", 2)
            ),
            result.longestFiles
        )
    }

    @Test
    fun returnsAllFilesWhenThereAreFewerThanThree() {
        writeFile("only.md", "text")

        val result = analyzeRepository(root)

        assertEquals(
            listOf(FileStat("only.md", 1)),
            result.longestFiles
        )
    }

    @Test
    fun returnsEmptyReportsForEmptyDirectory() {
        val result = analyzeRepository(root)

        assertTrue(result.byExtension.isEmpty())
        assertTrue(result.longestFiles.isEmpty())
    }

    @Test
    fun rejectsMissingPath() {
        val missing = File(root, "missing")

        assertThrows(IllegalArgumentException::class.java) {
            analyzeRepository(missing)
        }
    }

    @Test
    fun rejectsFileInsteadOfDirectory() {
        val file = writeFile("ordinary.txt", "text")

        assertThrows(IllegalArgumentException::class.java) {
            analyzeRepository(file)
        }
    }
}