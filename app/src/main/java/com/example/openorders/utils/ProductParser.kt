package com.example.openorders.utils

import com.example.openorders.data.model.ProductDetails

object ProductParser {
    fun parseProductResponse(response: String): ProductDetails {
        val lines = response.lines()
        
        var productName = ""
        var brand = ""
        var model = ""
        var category = ""
        var color = ""
        var keySpecs = ""
        var priceRange = ""
        
        // Enhanced parsing logic
        lines.forEach { line ->
            val lowerLine = line.lowercase()
            when {
                // Product Name
                lowerLine.contains("product name") || lowerLine.contains("title") || 
                lowerLine.contains("1.") || lowerLine.contains("name:") -> {
                    productName = extractValue(line)
                }
                
                // Brand
                lowerLine.contains("brand") || lowerLine.contains("2.") || 
                lowerLine.contains("manufacturer") -> {
                    brand = extractValue(line)
                }
                
                // Model/Variant
                lowerLine.contains("model") || lowerLine.contains("variant") || 
                lowerLine.contains("3.") || lowerLine.contains("version") ||
                lowerLine.contains("edition") || lowerLine.contains("series") -> {
                    model = extractValue(line)
                }
                
                // Category
                lowerLine.contains("category") || lowerLine.contains("5.") || 
                lowerLine.contains("type") || lowerLine.contains("device") -> {
                    category = extractValue(line)
                }
                
                // Color
                lowerLine.contains("color") || lowerLine.contains("colour") || 
                lowerLine.contains("finish") -> {
                    color = extractValue(line)
                }
                
                // Price Range
                lowerLine.contains("price") || lowerLine.contains("6.") || 
                lowerLine.contains("cost") || lowerLine.contains("₹") || 
                lowerLine.contains("rupees") || lowerLine.contains("inr") -> {
                    priceRange = extractValue(line)
                }
                
                // Specifications
                lowerLine.contains("specification") || lowerLine.contains("4.") || 
                lowerLine.contains("specs") || lowerLine.contains("features") -> {
                    keySpecs = extractSpecifications(lines, lines.indexOf(line))
                }
            }
        }
        
        // Smart defaults and enhancements
        if (productName.isBlank()) {
            productName = "$brand $model".trim()
        }
        
        if (model.isBlank() && brand.isNotEmpty()) {
            // Try to extract model from product name
            val nameWords = productName.split(" ")
            if (nameWords.size > 1) {
                model = nameWords.drop(1).joinToString(" ")
            }
        }
        
        if (priceRange.isBlank()) {
            priceRange = estimatePriceRange(category, brand)
        }
        
        return ProductDetails(
            productName = productName.ifBlank { "Product" },
            brand = brand,
            model = model,
            category = category,
            color = color,
            keySpecifications = keySpecs,
            priceRange = priceRange
        )
    }
    
    private fun extractSpecifications(lines: List<String>, startIndex: Int): String {
        val specs = mutableListOf<String>()
        
        for (i in startIndex + 1 until lines.size) {
            val specLine = lines[i].trim()
            
            if (specLine.startsWith("-")) {
                specs.add(specLine.removePrefix("-").trim())
            } else if (specLine.contains("RAM") || specLine.contains("Storage") || 
                      specLine.contains("Camera") || specLine.contains("Display") ||
                      specLine.contains("Processor") || specLine.contains("Battery") ||
                      specLine.contains("Screen") || specLine.contains("Memory") ||
                      specLine.contains("OS") || specLine.contains("Operating System")) {
                specs.add(specLine)
            } else if (specLine.matches(Regex("^\\d+\\..*"))) {
                break
            }
        }
        
        return specs.joinToString("\n- ", "- ")
    }
    
    private fun extractValue(line: String): String {
        return line.substringAfter(":")
            .substringAfter(".")
            .trim()
            .removeSurrounding("*")
            .removeSurrounding("**")
            .replace("*", "")
            .replace("•", "")
            .trim()
    }
    
    private fun estimatePriceRange(category: String, brand: String): String {
        val lowerCategory = category.lowercase()
        val lowerBrand = brand.lowercase()
        
        return when {
            lowerCategory.contains("smartphone") || lowerCategory.contains("mobile") -> {
                when {
                    lowerBrand.contains("apple") || lowerBrand.contains("iphone") -> "₹50,000 - ₹1,50,000"
                    lowerBrand.contains("samsung") -> "₹15,000 - ₹80,000"
                    lowerBrand.contains("oneplus") -> "₹25,000 - ₹60,000"
                    lowerBrand.contains("xiaomi") || lowerBrand.contains("redmi") -> "₹8,000 - ₹35,000"
                    lowerBrand.contains("realme") -> "₹8,000 - ₹40,000"
                    lowerBrand.contains("oppo") || lowerBrand.contains("vivo") -> "₹10,000 - ₹50,000"
                    else -> "₹8,000 - ₹60,000"
                }
            }
            lowerCategory.contains("laptop") -> {
                when {
                    lowerBrand.contains("apple") || lowerBrand.contains("macbook") -> "₹80,000 - ₹3,00,000"
                    lowerBrand.contains("dell") -> "₹35,000 - ₹1,50,000"
                    lowerBrand.contains("hp") -> "₹30,000 - ₹1,20,000"
                    lowerBrand.contains("lenovo") -> "₹25,000 - ₹1,00,000"
                    lowerBrand.contains("asus") -> "₹40,000 - ₹1,80,000"
                    else -> "₹25,000 - ₹2,00,000"
                }
            }
            lowerCategory.contains("tablet") -> {
                when {
                    lowerBrand.contains("apple") || lowerBrand.contains("ipad") -> "₹30,000 - ₹1,20,000"
                    lowerBrand.contains("samsung") -> "₹15,000 - ₹60,000"
                    else -> "₹8,000 - ₹80,000"
                }
            }
            lowerCategory.contains("headphone") || lowerCategory.contains("earphone") -> {
                when {
                    lowerBrand.contains("apple") || lowerBrand.contains("airpods") -> "₹8,000 - ₹25,000"
                    lowerBrand.contains("sony") -> "₹2,000 - ₹30,000"
                    lowerBrand.contains("bose") -> "₹15,000 - ₹40,000"
                    else -> "₹500 - ₹15,000"
                }
            }
            lowerCategory.contains("watch") || lowerCategory.contains("smartwatch") -> {
                when {
                    lowerBrand.contains("apple") || lowerBrand.contains("apple watch") -> "₹25,000 - ₹80,000"
                    lowerBrand.contains("samsung") -> "₹15,000 - ₹40,000"
                    else -> "₹2,000 - ₹50,000"
                }
            }
            lowerCategory.contains("camera") -> {
                when {
                    lowerBrand.contains("canon") || lowerBrand.contains("nikon") -> "₹20,000 - ₹2,00,000"
                    lowerBrand.contains("sony") -> "₹15,000 - ₹1,50,000"
                    else -> "₹10,000 - ₹1,00,000"
                }
            }
            else -> "₹1,000 - ₹1,00,000"
        }
    }
}


