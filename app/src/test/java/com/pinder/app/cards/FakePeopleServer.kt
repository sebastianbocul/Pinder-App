package com.pinder.app.cards

import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.HttpsCallableReference
import com.google.firebase.functions.HttpsCallableResult
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when` as whenever

/** The function findPeople with prepared answers. The last one is repeated. */
class FakePeopleServer {
    val functions: FirebaseFunctions = mock(FirebaseFunctions::class.java)
    val questions = mutableListOf<Any?>()
    private val answers = ArrayDeque<Any?>()
    private var isBroken = false

    init {
        val function = mock(HttpsCallableReference::class.java)
        whenever(functions.getHttpsCallable("findPeople")).thenReturn(function)
        whenever(function.call(any())).thenAnswer {
            questions += it.arguments[0]
            if (isBroken) task(null) else task(if (answers.size > 1) answers.removeFirst() else answers.first())
        }
    }

    fun answer(vararg newAnswers: Any?) {
        isBroken = false
        answers.clear()
        answers.addAll(newAnswers)
    }

    fun fail() {
        isBroken = true
    }

    @Suppress("UNCHECKED_CAST")
    private fun task(data: Any?): Task<HttpsCallableResult> {
        val failed = isBroken
        val task = mock(Task::class.java) as Task<HttpsCallableResult>
        whenever(task.addOnSuccessListener(any())).thenAnswer {
            if (!failed) (it.arguments[0] as OnSuccessListener<HttpsCallableResult>).onSuccess(result(data))
            task
        }
        whenever(task.addOnFailureListener(any())).thenAnswer {
            if (failed) (it.arguments[0] as OnFailureListener).onFailure(IllegalStateException("The server is broken"))
            task
        }
        return task
    }

    /** The constructor is hidden from Kotlin. */
    private fun result(data: Any?) = HttpsCallableResult::class.java.constructors.single().newInstance(data) as HttpsCallableResult

    companion object {
        /** The same fields as in functions/people.js. */
        fun person(id: String) = mapOf("userId" to id, "name" to "Name of $id", "profileImageUrl" to "$id.jpg", "images" to listOf("$id.jpg"),
                "gender" to "Female", "dateOfBirth" to "01/01/1995", "mutualTags" to listOf("default", "bike"), "distance" to 11,
                "location" to "Warsaw", "likesMe" to true, "description" to "Hello")
    }
}
