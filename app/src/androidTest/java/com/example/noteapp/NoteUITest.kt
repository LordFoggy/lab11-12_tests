package com.example.noteapp

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.espresso.matcher.ViewMatchers.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NoteUITest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun testFullNoteLifecycle() {
        val testTitle = "РОБОТ ЗАГОЛОВОК"
        val testContent = "РОБОТ ТЕКСТ"
        val editedTitle = "РОБОТ ИЗМЕНЕН"

        // 1. СОЗДАНИЕ
        onView(withId(R.id.fabAddNote)).perform(click())

        // ИСПОЛЬЗУЕМ replaceText ВМЕСТО typeText
        onView(withId(R.id.editTitle)).perform(replaceText(testTitle), closeSoftKeyboard())
        onView(withId(R.id.editContent)).perform(replaceText(testContent), closeSoftKeyboard())

        onView(withId(R.id.buttonSave)).perform(click())

        // Проверяем
        onView(withText(testTitle)).check(matches(isDisplayed()))

        // 2. РЕДАКТИРОВАНИЕ
        onView(withText(testTitle)).perform(click())

        onView(withId(R.id.editTitle)).perform(replaceText(editedTitle), closeSoftKeyboard())
        onView(withId(R.id.buttonSave)).perform(click())

        // Проверяем
        onView(withText(editedTitle)).check(matches(isDisplayed()))

        // 3. УДАЛЕНИЕ
        onView(withText(editedTitle)).perform(longClick())

        // Проверяем
        onView(withText(editedTitle)).check(doesNotExist())
    }
}