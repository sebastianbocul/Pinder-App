package com.pinder.app.viewmodels;

import com.pinder.app.repository.ReportRepository;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.matches;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class ReportViewModelTest {
    private static final String DATE = "\\d{4}-\\d{2}-\\d{2}";
    private final ReportRepository repository = Mockito.mock(ReportRepository.class);
    private final ReportViewModel viewModel = new ReportViewModel(repository);

    @Test
    void emptyMessage_isNotSent() {
        assertFalse(viewModel.reportUser("adam", " \n"));
        assertFalse(viewModel.reportProblem(""));

        verifyNoInteractions(repository);
    }

    @Test
    void userReport_isTrimmedAndDated() {
        assertTrue(viewModel.reportUser("adam", " Rude messages "));

        verify(repository).reportUser(eq("adam"), eq("Rude messages"), matches(DATE));
    }

    @Test
    void problem_isTrimmedAndDated() {
        assertTrue(viewModel.reportProblem("The map is empty\n"));

        verify(repository).reportProblem(eq("The map is empty"), matches(DATE));
    }
}
