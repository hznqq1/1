package com.encoding

import java.io.File

/**
 * Главный класс приложения для конвертации кодировки файлов
 */
fun main(args: Array<String>) {
    if (args.isEmpty()) {
        println("Использование: java -jar encoding-converter.jar <путь_к_файлу> [путь_к_выходному_файлу]")
        println("\nПримеры:")
        println("  java -jar encoding-converter.jar input.txt")
        println("  java -jar encoding-converter.jar input.txt output.txt")
        return
    }
    
    val inputPath = args[0]
    val inputFile = File(inputPath)
    
    if (!inputFile.exists()) {
        println("Ошибка: Файл '$inputPath' не найден!")
        return
    }
    
    if (!inputFile.isFile) {
        println("Ошибка: '$inputPath' не является файлом!")
        return
    }
    
    val outputFile = if (args.size > 1) {
        File(args[1])
    } else {
        null // Будет создан автоматически
    }
    
    println("Обработка файла: ${inputFile.absolutePath}")
    println("Размер файла: ${inputFile.length()} байт\n")
    
    val converter = EncodingConverter()
    converter.convertToWindows1251(inputFile, outputFile)
}


