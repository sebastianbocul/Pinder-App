package com.pinder.app.viewmodels;

import com.pinder.app.MainDispatcherExtension;
import com.pinder.app.repository.ProfileRepository;
import com.pinder.app.util.Resource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;

import java.util.ArrayList;
import java.util.Arrays;

import kotlinx.coroutines.flow.MutableStateFlow;

import static kotlinx.coroutines.flow.StateFlowKt.MutableStateFlow;
import static com.pinder.app.MainDispatcherExtension.show;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MainDispatcherExtension.class)
class ProfileViewModelTest {
    private final MutableStateFlow<Resource<String>> name = MutableStateFlow(null);
    private final MutableStateFlow<Resource<String>> description = MutableStateFlow(null);
    private final MutableStateFlow<Resource<ArrayList<String>>> images = MutableStateFlow(null);
    private final ProfileRepository repository = mock(ProfileRepository.class);
    private ProfileViewModel viewModel;

    @BeforeEach
    void setup() {
        when(repository.getName()).thenReturn(name);
        when(repository.getDescription()).thenReturn(description);
        when(repository.getImages()).thenReturn(images);
        doAnswer(call -> {
            name.setValue(Resource.success(call.getArgument(0)));
            description.setValue(Resource.success(call.getArgument(1)));
            return null;
        }).when(repository).saveUserInformation(any(), any());
        viewModel = new ProfileViewModel(repository);
        show(viewModel.getText());
        show(viewModel.getPhotos());
    }

    @Test
    void beforeProfileIsLoaded_nothingIsShownOrSaved() {
        viewModel.editName("Ania");
        viewModel.saveText();

        assertNull(viewModel.getText().getValue());
        assertNothingSaved();
    }

    @Test
    void unchangedProfile_isNotSaved() {
        load("Ania", "Bio");
        viewModel.saveText();
        viewModel.editDescription("Bio!");
        viewModel.editDescription("Bio");
        viewModel.saveText();

        assertNothingSaved();
    }

    @Test
    void profileWithoutDescription_canGetOne() {
        name.setValue(Resource.success("Ania"));
        assertEquals(new ProfileText("Ania", ""), viewModel.getText().getValue());
        viewModel.editDescription("Bio");
        viewModel.saveText();
        verify(repository).saveUserInformation("Ania", "Bio");
    }

    @Test
    void changedText_isSavedOnce_andWithoutSpacesAround() {
        load("Ania", "Bio");
        viewModel.editName("Anna ");
        viewModel.editDescription("");
        viewModel.saveText();
        viewModel.saveText();

        verify(repository).saveUserInformation("Anna", "");
        assertEquals(new ProfileText("Anna", ""), viewModel.getText().getValue());
    }

    @Test
    void emptyName_isNotSaved_andTheOldOneComesBack() {
        load("Ania", "Bio");
        viewModel.editName(" ");
        assertEquals(" ", viewModel.getText().getValue().getName());
        viewModel.editDescription("New bio");
        viewModel.saveText();

        verify(repository).saveUserInformation("Ania", "New bio");
        assertEquals(new ProfileText("Ania", "New bio"), viewModel.getText().getValue());
    }

    @Test
    void profileLoadedAgain_doesNotReplaceUnsavedText() {
        load("Ania", "Bio");
        viewModel.editDescription("New bio");
        load("Ania", "Bio");
        assertEquals("New bio", viewModel.getText().getValue().getDescription());
    }

    @Test
    void afterSaving_changesFromAnotherPhoneAreShown() {
        load("Ania", "Bio");
        viewModel.editDescription("New bio");
        viewModel.saveText();
        load("Ania", "From another phone");
        assertEquals("From another phone", viewModel.getText().getValue().getDescription());
    }

    @Test
    void tooLongTexts_areCut() {
        load("Ania", "Bio");
        viewModel.editName("A name longer than allowed");
        assertEquals("A name longer t", viewModel.getText().getValue().getName());
        viewModel.editDescription("1\n2\n3\n4\n5");
        viewModel.editDescription("1\n2\n3\n4\n5\n");
        assertEquals("1\n2\n3\n4\n5", viewModel.getText().getValue().getDescription());
        viewModel.editDescription(String.join("", java.util.Collections.nCopies(201, "a")));
        assertEquals(200, viewModel.getText().getValue().getDescription().length());
    }

    @Test
    void photos_areChosenByTheirPosition() {
        images.setValue(Resource.success(new ArrayList<>(Arrays.asList("a", "b", "c"))));
        assertEquals(Arrays.asList("a", "b", "c"), viewModel.getPhotos().getValue());

        viewModel.deletePhoto(2);
        viewModel.makePhotoMain(1);
        InOrder order = inOrder(repository);
        order.verify(repository).setImagePosition(2);
        order.verify(repository).deleteImage();
        order.verify(repository).setImagePosition(1);
        order.verify(repository).setDefault();
    }

    private void load(String name, String description) {
        this.name.setValue(Resource.success(name));
        this.description.setValue(Resource.success(description));
    }

    private void assertNothingSaved() {
        verify(repository, never()).saveUserInformation(any(), any());
    }
}
