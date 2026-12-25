package com.pinder.app.userprofile

import com.pinder.app.same
import com.pinder.app.textLike
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions

class ReportViewModelTest {
    private val DATE = "\\d{4}-\\d{2}-\\d{2}"
    private val repository = Mockito.mock(ReportRepository::class.java)
    private val viewModel = ReportViewModel(repository)

    @Test
    fun emptyMessage_isNotSent() {
        assertFalse(viewModel.reportUser("adam", " \n"))
        assertFalse(viewModel.reportProblem(""))

        verifyNoInteractions(repository)
    }

    @Test
    fun userReport_isTrimmedAndDated() {
        assertTrue(viewModel.reportUser("adam", " Rude messages "))

        verify(repository).reportUser(same("adam"), same("Rude messages"), textLike(DATE))
    }

    @Test
    fun problem_isTrimmedAndDated() {
        assertTrue(viewModel.reportProblem("The map is empty\n"))

        verify(repository).reportProblem(same("The map is empty"), textLike(DATE))
    }
}
