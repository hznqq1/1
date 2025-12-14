package com.encoding

import java.io.File
import java.nio.charset.Charset

/**
 * Детектор кодировки файла
 */
class EncodingDetector {
    
    /**
     * Определяет кодировку файла на основе BOM (Byte Order Mark) и содержимого
     */
    fun detectEncoding(file: File): Charset {
        val bytes = file.readBytes()
        
        if (bytes.isEmpty()) {
            return Charsets.UTF_8 // По умолчанию UTF-8
        }
        
        // Проверка BOM (Byte Order Mark)
        val bom = detectBOM(bytes)
        if (bom != null) {
            return bom
        }
        
        // Попытка определить кодировку по содержимому
        return detectByContent(bytes) ?: Charsets.UTF_8
    }
    
    /**
     * Определяет кодировку по BOM
     */
    private fun detectBOM(bytes: ByteArray): Charset? {
        if (bytes.size < 2) return null
        
        // UTF-8 BOM: EF BB BF
        if (bytes.size >= 3 && 
            bytes[0].toInt() == 0xEF && 
            bytes[1].toInt() == 0xBB && 
            bytes[2].toInt() == 0xBF) {
            return Charsets.UTF_8
        }
        
        // UTF-16 BE BOM: FE FF
        if (bytes[0].toInt() == 0xFE && bytes[1].toInt() == 0xFF) {
            return Charset.forName("UTF-16BE")
        }
        
        // UTF-16 LE BOM: FF FE
        if (bytes[0].toInt() == 0xFF && bytes[1].toInt() == 0xFE) {
            return Charset.forName("UTF-16LE")
        }
        
        // UTF-32 BE BOM: 00 00 FE FF
        if (bytes.size >= 4 &&
            bytes[0].toInt() == 0x00 &&
            bytes[1].toInt() == 0x00 &&
            bytes[2].toInt() == 0xFE &&
            bytes[3].toInt() == 0xFF) {
            return Charset.forName("UTF-32BE")
        }
        
        // UTF-32 LE BOM: FF FE 00 00
        if (bytes.size >= 4 &&
            bytes[0].toInt() == 0xFF &&
            bytes[1].toInt() == 0xFE &&
            bytes[2].toInt() == 0x00 &&
            bytes[3].toInt() == 0x00) {
            return Charset.forName("UTF-32LE")
        }
        
        return null
    }
    
    /**
     * Определяет кодировку по содержимому файла
     * Использует эвристику для определения UTF-8, UTF-16, Windows-1251
     */
    private fun detectByContent(bytes: ByteArray): Charset? {
        // Проверка на UTF-8 (валидная последовательность байтов)
        if (isValidUTF8(bytes)) {
            return Charsets.UTF_8
        }
        
        // Проверка на UTF-16 LE (четное количество байтов, много нулевых байтов на четных позициях)
        if (bytes.size % 2 == 0 && hasUTF16LEPattern(bytes)) {
            return Charset.forName("UTF-16LE")
        }
        
        // Проверка на UTF-16 BE
        if (bytes.size % 2 == 0 && hasUTF16BEPattern(bytes)) {
            return Charset.forName("UTF-16BE")
        }
        
        // Если содержит байты в диапазоне Windows-1251 для кириллицы
        if (hasWindows1251Pattern(bytes)) {
            return Charset.forName("Windows-1251")
        }
        
        return null
    }
    
    /**
     * Проверяет, является ли последовательность байтов валидным UTF-8
     */
    private fun isValidUTF8(bytes: ByteArray): Boolean {
        var i = 0
        while (i < bytes.size) {
            val byte = bytes[i].toInt() and 0xFF
            
            when {
                byte < 0x80 -> i++ // ASCII
                byte in 0xC2..0xDF -> {
                    // 2-byte sequence
                    if (i + 1 >= bytes.size) return false
                    if ((bytes[i + 1].toInt() and 0xC0) != 0x80) return false
                    i += 2
                }
                byte in 0xE0..0xEF -> {
                    // 3-byte sequence
                    if (i + 2 >= bytes.size) return false
                    if ((bytes[i + 1].toInt() and 0xC0) != 0x80) return false
                    if ((bytes[i + 2].toInt() and 0xC0) != 0x80) return false
                    i += 3
                }
                byte in 0xF0..0xF4 -> {
                    // 4-byte sequence
                    if (i + 3 >= bytes.size) return false
                    if ((bytes[i + 1].toInt() and 0xC0) != 0x80) return false
                    if ((bytes[i + 2].toInt() and 0xC0) != 0x80) return false
                    if ((bytes[i + 3].toInt() and 0xC0) != 0x80) return false
                    i += 4
                }
                else -> return false // Invalid byte
            }
        }
        return true
    }
    
    /**
     * Проверяет паттерн UTF-16 LE
     */
    private fun hasUTF16LEPattern(bytes: ByteArray): Boolean {
        if (bytes.size < 2) return false
        var nullBytes = 0
        for (i in 1 until bytes.size step 2) {
            if (bytes[i].toInt() == 0) nullBytes++
        }
        // Если много нулевых байтов на четных позициях, вероятно UTF-16 LE
        return nullBytes > bytes.size / 4
    }
    
    /**
     * Проверяет паттерн UTF-16 BE
     */
    private fun hasUTF16BEPattern(bytes: ByteArray): Boolean {
        if (bytes.size < 2) return false
        var nullBytes = 0
        for (i in 0 until bytes.size step 2) {
            if (bytes[i].toInt() == 0) nullBytes++
        }
        return nullBytes > bytes.size / 4
    }
    
    /**
     * Проверяет паттерн Windows-1251 (кириллица)
     */
    private fun hasWindows1251Pattern(bytes: ByteArray): Boolean {
        var cyrillicBytes = 0
        for (byte in bytes) {
            val b = byte.toInt() and 0xFF
            // Диапазон кириллицы в Windows-1251: 0xC0-0xFF
            if (b in 0xC0..0xFF) {
                cyrillicBytes++
            }
        }
        return cyrillicBytes > bytes.size / 10 // Если больше 10% кириллических символов
    }
}


