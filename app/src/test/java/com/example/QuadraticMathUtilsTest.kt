package com.example

import com.example.model.QuadraticMathUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class QuadraticMathUtilsTest {
    @Test
    fun testDiscriminantVertexAndRoots() {
        assertEquals(4f, QuadraticMathUtils.discriminant(1f, -4f, 3f), 0.001f)
        assertEquals(2f, QuadraticMathUtils.vertexX(1f, -4f), 0.001f)
        assertEquals(-1f, QuadraticMathUtils.vertexY(1f, -4f, 3f), 0.001f)
        val roots = QuadraticMathUtils.xIntercepts(1f, -4f, 3f)
        assertEquals(2, roots.size)
        assertEquals(1f, roots[0], 0.001f)
        assertEquals(3f, roots[1], 0.001f)
    }

    @Test
    fun testFormatEquationAndDuration() {
        assertEquals("f(x) = x² - 2x - 3", QuadraticMathUtils.formatEquation(1f, -2f, -3f))
        assertEquals("f(x) = -2x² + 4", QuadraticMathUtils.formatEquation(-2f, 0f, 4f))
        assertEquals("02:05", QuadraticMathUtils.formatDuration(125L))
        assertEquals("01:01:05", QuadraticMathUtils.formatDuration(3665L))
    }
}
