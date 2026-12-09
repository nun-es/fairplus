package com.example.plusfair

import com.example.plusfair.viewmodel.ProductInputError
import com.example.plusfair.viewmodel.parseQuantity
import com.example.plusfair.viewmodel.validateProductInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProductInputValidationTest {
    @Test
    fun acceptsCommaOrPointAsDecimalSeparator() {
        assertEquals(1.5, parseQuantity("1,5")!!, 0.0)
        assertEquals(1.5, parseQuantity("1.5")!!, 0.0)
    }

    @Test
    fun rejectsEmptyName() {
        assertEquals(
            ProductInputError.EMPTY_NAME,
            validateProductInput("   ", "1")
        )
    }

    @Test
    fun rejectsInvalidNonPositiveAndNonFiniteQuantities() {
        listOf("", "texto", "0", "-2", "NaN", "Infinity").forEach { quantity ->
            assertEquals(
                ProductInputError.INVALID_QUANTITY,
                validateProductInput("Arroz", quantity)
            )
        }
    }

    @Test
    fun acceptsTrimmedValidInput() {
        assertNull(validateProductInput(" Arroz ", " 2 "))
    }
}
