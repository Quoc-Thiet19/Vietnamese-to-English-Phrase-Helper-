/*
 * Author: Quoc Thiet Pham
 * Last modified by: Duc Hoang Nguyen
 * Last modified date: 2026-12-09
 * Description: Starter instrumented test that checks the app context and package name.
 * Revision history:
 * 2026-12-09 Duc Hoang Nguyen Added the program header.
 */
package com.example.vietnamese_to_englishphrasehelper

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.vietnamese_to_englishphrasehelper", appContext.packageName)
    }
}