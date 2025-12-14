package com.encoding

import java.io.File
import java.nio.charset.Charset

/**
 * Сервис для конвертации кодировки файлов
 */
class EncodingConverter {
    
    private val detector = EncodingDetector()
    
    /**
     * Читает файл, определяет кодировку, выводит в консоль и сохраняет в Windows-1251
     */
    fun convertToWindows1251(inputFile: File, outputFile: File? = null): Boolean {
        try {
            // Определяем кодировку
            val detectedCharset = detector.detectEncoding(inputFile)
            println("Определена кодировка: ${detectedCharset.name()}")
            
            // Читаем файл с определенной кодировкой
            val content = if (detectedCharset == Charsets.UTF_8 || 
                             detectedCharset.name().startsWith("UTF-8")) {
                // Для UTF-8 нужно учесть BOM
                val bytes = inputFile.readBytes()
                val startIndex = if (bytes.size >= 3 && 
                    bytes[0].toInt() == 0xEF && 
                    bytes[1].toInt() == 0xBB && 
                    bytes[2].toInt() == 0xBF) {
                    3 // Пропускаем BOM
                } else {
                    0
                }
                String(bytes, startIndex, bytes.size - startIndex, Charsets.UTF_8)
            } else if (detectedCharset.name().startsWith("UTF-16")) {
                val bytes = inputFile.readBytes()
                val startIndex = if (bytes.size >= 2 && 
                    ((bytes[0].toInt() == 0xFF && bytes[1].toInt() == 0xFE) ||
                     (bytes[0].toInt() == 0xFE && bytes[1].toInt() == 0xFF))) {
                    2 // Пропускаем BOM
                } else {
                    0
                }
                String(bytes, startIndex, bytes.size - startIndex, detectedCharset)
            } else {
                inputFile.readText(detectedCharset)
            }
            
            // Выводим содержимое в консоль
            println("\n=== Содержимое файла ===")
            println(content)
            println("=== Конец содержимого ===\n")
            
            // Сохраняем в Windows-1251
            val output = outputFile ?: File(inputFile.parent, 
                "${inputFile.nameWithoutExtension}_win1251${inputFile.extension.let { if (it.isNotEmpty()) ".$it" else "" }}")
            
            // Конвертируем в Windows-1251
            val windows1251Charset = Charset.forName("Windows-1251")
            val convertedBytes = content.toByteArray(windows1251Charset)
            output.writeBytes(convertedBytes)
            
            println("Файл успешно сохранен в Windows-1251: ${output.absolutePath}")
            println("Размер исходного файла: ${inputFile.length()} байт")
            println("Размер результирующего файла: ${output.length()} байт")
            
            return true
        } catch (e: Exception) {
            println("Ошибка при конвертации: ${e.message}")
            e.printStackTrace()
            return false
        }
    }
}
