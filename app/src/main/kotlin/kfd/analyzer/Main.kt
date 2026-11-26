package kfd.analyzer


import java.io.File
import java.io.IOException
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    if (args.size != 1) {
        System.err.println(
            "Передайте один аргумент — путь к каталогу."
        )
        exitProcess(2)
    }

    val result = try {
        analyzeRepository(File(args[0]))
    } catch (exception: IllegalArgumentException) {
        System.err.println("Ошибка: ${exception.message}")
        exitProcess(1)
    } catch (exception: IOException) {
        System.err.println(
            "Ошибка чтения файлов: ${exception.message}"
        )
        exitProcess(1)
    }

    println("По расширениям:")

    for (stat in result.byExtension) {
        println(
            "${stat.extension}: files=${stat.files}, lines=${stat.lines}"
        )
    }

    println()
    println("Три самых длинных файла:")

    for (file in result.longestFiles) {
        println("${file.path}: lines=${file.lines}")
    }
}