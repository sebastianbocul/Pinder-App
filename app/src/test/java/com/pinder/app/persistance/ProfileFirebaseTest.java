package com.pinder.app.persistance;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.net.Uri;
import android.provider.MediaStore;

import androidx.exifinterface.media.ExifInterface;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.pinder.app.FakeFirebase;
import com.pinder.app.InstantExecutorExtension;
import com.pinder.app.models.ProfileMessage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(InstantExecutorExtension.class)
class ProfileFirebaseTest {
    private final FakeFirebase firebase = new FakeFirebase("me");
    private final ContentResolver resolver = mock(ContentResolver.class);
    private final Context context = mock(Context.class);
    private final Uri picture = mock(Uri.class);
    private final List<String> deletedFiles = new ArrayList<>();
    private MockedStatic<FirebaseStorage> storageStatic;
    private MockedStatic<MediaStore.Images.Media> media;
    private Exception uploadError;
    private Exception addressError;
    private Exception deletionError;

    @BeforeEach
    void setup() throws Exception {
        firebase.set("Users/me/name", "Ania");
        firebase.set("Users/me/description", "Bio");
        firebase.set("Users/me/images", Arrays.asList(image("a"), image("b")));
        FirebaseStorage storage = mock(FirebaseStorage.class);
        when(storage.getReference()).thenAnswer(call -> file(""));
        storageStatic = mockStatic(FirebaseStorage.class);
        storageStatic.when(() -> FirebaseStorage.getInstance()).thenReturn(storage);
        media = mockStatic(MediaStore.Images.Media.class);
        media.when(() -> MediaStore.Images.Media.getBitmap(any(), any())).thenReturn(mock(Bitmap.class));
        when(context.getContentResolver()).thenReturn(resolver);
        when(resolver.openInputStream(picture)).thenAnswer(call -> new ByteArrayInputStream(new byte[100]));
    }

    @AfterEach
    void tearDown() {
        media.close();
        storageStatic.close();
        firebase.close();
    }

    @Test
    void savedProfile_isLoaded() {
        ProfileFirebase profile = load();

        assertEquals("Ania", profile.getName().getValue().data);
        assertEquals("Bio", profile.getDescription().getValue().data);
        assertEquals(Arrays.asList("uri-a", "uri-b"), profile.getImages().getValue().data);
        assertEquals(false, profile.getShowProgressBar().getValue());
    }

    @Test
    void firstImage_isTheProfilePicture() {
        load();
        assertEquals("uri-a", firebase.get("Users/me/profileImageUrl"));
        firebase.set("Users/me/images", null);
        load();
        assertEquals("default", firebase.get("Users/me/profileImageUrl"));
    }

    @Test
    void gapsBetweenImages_areRemoved() {
        firebase.set("Users/me/images", null);
        firebase.set("Users/me/images/1", image("a"));
        firebase.set("Users/me/images/4", image("b"));
        load();
        assertEquals(Arrays.asList(image("a"), image("b")), firebase.get("Users/me/images"));
    }

    @Test
    void gapAfterTheFirstImage_losesNoImages() {
        firebase.set("Users/me/images/1", null);
        firebase.set("Users/me/images/2", image("b"));
        load();
        assertEquals(Arrays.asList(image("a"), image("b")), firebase.get("Users/me/images"));
    }

    @Test
    void editedProfile_isSaved() {
        ProfileFirebase profile = load();
        profile.saveUserInformation("Anna", "");

        assertEquals("Anna", firebase.get("Users/me/name"));
        assertEquals("", firebase.get("Users/me/description"));
        assertEquals("Anna", profile.getName().getValue().data);
    }

    @Test
    void chosenImage_becomesTheProfilePicture() {
        ProfileFirebase profile = load();
        profile.setImagePosition(1);
        profile.setDefault();

        assertEquals(Arrays.asList(image("b"), image("a")), firebase.get("Users/me/images"));
        assertEquals("uri-b", firebase.get("Users/me/profileImageUrl"));
        assertEquals(Arrays.asList("uri-b", "uri-a"), profile.getImages().getValue().data);
        assertEquals(ProfileMessage.PROFILE_PICTURE_CHANGED, message(profile));
    }

    @Test
    void deletedImage_isRemovedWithItsFile() {
        ProfileFirebase profile = load();
        profile.setImagePosition(1);
        profile.deleteImage();

        assertEquals(Collections.singletonList("images/me/b"), deletedFiles);
        assertEquals(Collections.singletonList(image("a")), firebase.get("Users/me/images"));
        assertEquals(Collections.singletonList("uri-a"), profile.getImages().getValue().data);
        assertEquals(ProfileMessage.IMAGE_DELETED, message(profile));
    }

    @Test
    void deletedProfilePicture_isReplacedWithTheNextImage() {
        ProfileFirebase profile = load();
        profile.deleteImage();

        assertEquals(Collections.singletonList(image("b")), firebase.get("Users/me/images"));
        assertEquals("uri-b", firebase.get("Users/me/profileImageUrl"));
    }

    @Test
    void withoutImages_thereIsNothingToDelete() {
        firebase.set("Users/me/images", null);
        ProfileFirebase profile = load();
        profile.deleteImage();

        assertEquals(Collections.emptyList(), deletedFiles);
        assertNull(profile.getMessage().getValue());
    }

    @Test
    void addedImage_isTheLastOne() {
        ProfileFirebase profile = load();
        profile.addImage(picture);

        assertEquals(Arrays.asList(image("a"), image("b"), image("pushed1")), firebase.get("Users/me/images"));
        assertEquals(Arrays.asList("uri-a", "uri-b", "uri-pushed1"), profile.getImages().getValue().data);
        assertEquals(ProfileMessage.IMAGE_ADDED, message(profile));
        assertEquals(false, profile.getShowProgressBar().getValue());
    }

    @Test
    void imageThatCannotBeRead_isNotAdded() throws Exception {
        media.when(() -> MediaStore.Images.Media.getBitmap(any(), any())).thenThrow(new FileNotFoundException());
        checkImageIsNotAdded();
    }

    @Test
    void imageThatCannotBeUploaded_isNotAdded() {
        uploadError = new Exception("offline");
        checkImageIsNotAdded();
    }

    @Test
    void addressThatCannotBeRead_meansNoImage() {
        addressError = new Exception("offline");
        checkImageIsNotAdded();
    }

    @Test
    void fileThatCannotBeDeleted_isReported() {
        deletionError = new Exception("offline");
        ProfileFirebase profile = load();
        profile.deleteImage();
        assertEquals(ProfileMessage.IMAGE_NOT_DELETED, message(profile));
    }

    @ParameterizedTest
    @CsvSource({"6, 90", "3, 180", "8, 270"})
    void photoTakenSideways_isRotated(int orientation, float angle) {
        List<Float> angles = new ArrayList<>();
        ProfileFirebase profile = load();
        try (MockedConstruction<ExifInterface> exif = mockConstruction(ExifInterface.class, (mock, call) ->
                when(mock.getAttributeInt(any(), anyInt())).thenReturn(orientation));
             MockedConstruction<Matrix> matrix = mockConstruction(Matrix.class, (mock, call) ->
                     when(mock.postRotate(anyFloat())).thenAnswer(it -> angles.add(it.getArgument(0))));
             MockedStatic<Bitmap> bitmap = mockStatic(Bitmap.class)) {
            Bitmap rotated = mock(Bitmap.class);
            bitmap.when(() -> Bitmap.createBitmap(any(Bitmap.class), anyInt(), anyInt(), anyInt(), anyInt(), any(Matrix.class), anyBoolean())).thenReturn(rotated);
            profile.addImage(picture);
            verify(rotated).compress(any(), anyInt(), any());
        }
        assertEquals(Collections.singletonList(angle), angles);
        assertEquals(ProfileMessage.IMAGE_ADDED, message(profile));
    }

    private void checkImageIsNotAdded() {
        ProfileFirebase profile = load();
        profile.addImage(picture);

        assertEquals(ProfileMessage.IMAGE_NOT_ADDED, message(profile));
        assertEquals(false, profile.getShowProgressBar().getValue());
        assertEquals(Arrays.asList(image("a"), image("b")), firebase.get("Users/me/images"));
    }

    private ProfileFirebase load() {
        ProfileFirebase profile = new ProfileFirebase(context);
        profile.loadImages();
        return profile;
    }

    private static ProfileMessage message(ProfileFirebase profile) {
        return profile.getMessage().getValue().getContentIfNotHandled();
    }

    private StorageReference file(String path) {
        StorageReference file = mock(StorageReference.class);
        when(file.child(anyString())).thenAnswer(call -> file(path.isEmpty() ? call.getArgument(0) : path + "/" + call.getArgument(0)));
        when(file.delete()).thenAnswer(call -> {
            deletedFiles.add(path);
            return deletionError == null ? FakeFirebase.done(null) : FakeFirebase.failed(deletionError);
        });
        when(file.putBytes(any())).thenAnswer(call ->
                FakeFirebase.finish(mock(UploadTask.class), mock(UploadTask.TaskSnapshot.class), uploadError));
        when(file.getDownloadUrl()).thenAnswer(call -> {
            Uri uri = mock(Uri.class);
            when(uri.toString()).thenReturn("uri-" + path.substring(path.lastIndexOf('/') + 1));
            return addressError == null ? FakeFirebase.done(uri) : FakeFirebase.failed(addressError);
        });
        return file;
    }

    private static Map<String, Object> image(String name) {
        Map<String, Object> image = new HashMap<>();
        image.put("name", name);
        image.put("uri", "uri-" + name);
        return image;
    }
}
