package com.example

import com.example.system.ParsedDisplayTask
import com.example.system.parseDisplayTasks
import org.junit.Assert.assertEquals
import org.junit.Test

class FloatingWindowTaskParserTest {

    @Test
    fun parsesTasksTaggedByDisplayHeaderAndExactPackage() {
        val dump = """
            Display #7 (activities from top to bottom):
              * Task{a1b2c3 #88 type=standard A=10250:com.instagram.android U=0 visible=true mode=freeform sz=1}
              * Task{d4e5f6 #90 type=standard A=10251:com.instagram.android.lite U=0 visible=false mode=freeform sz=1}
            Display #0 (activities from top to bottom):
              * Task{111222 #42 type=standard A=10250:com.instagram.android U=0 visible=true mode=fullscreen sz=1}
              * Task{333444 #55 type=standard A=10250:com.instagram.android U=0 visible=false mode=freeform sz=1}
        """.trimIndent()

        val parsed = parseDisplayTasks(dump, "com.instagram.android")
        assertEquals(
            listOf(
                ParsedDisplayTask(taskId = 88, displayId = 7, isFreeform = true),
                ParsedDisplayTask(taskId = 42, displayId = 0, isFreeform = false),
                ParsedDisplayTask(taskId = 55, displayId = 0, isFreeform = true)
            ),
            parsed
        )
    }

    @Test
    fun matchesActivityComponentSuffixWithoutDisplayHeader() {
        val dump = """
            * Task{998877 #101 type=standard realActivity=com.example.app/.MainActivity mode=freeform}
            * Task{112233 #102 type=standard origActivity=com.example.app.other/.MainActivity mode=fullscreen}
        """.trimIndent()

        val parsed = parseDisplayTasks(dump, "com.example.app")
        assertEquals(
            listOf(ParsedDisplayTask(taskId = 101, displayId = -1, isFreeform = true)),
            parsed
        )
    }

    @Test
    fun parsesAndroid11ActivityStackWithInlineDisplayId() {
        val dump = """
            Display #0 (activities from top to bottom):
                * ActivityStack{ac104d5 #3610 visible=true type=standard mode=freeform translucent=false A=10235:com.myairtelapp U=0 StackId=3610 DisplayId=8 sz=4}
                * ActivityStack{e8913db #3611 visible=true type=standard mode=fullscreen translucent=false A=10235:com.myairtelapp U=0 StackId=3611 DisplayId=0 sz=1}
        """.trimIndent()

        val parsed = parseDisplayTasks(dump, "com.myairtelapp")
        assertEquals(
            listOf(
                ParsedDisplayTask(taskId = 3610, displayId = 8, isFreeform = true),
                ParsedDisplayTask(taskId = 3611, displayId = 0, isFreeform = false)
            ),
            parsed
        )
    }
}
