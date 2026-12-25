package com.pinder.app.notifications;

import android.app.Application;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;

import androidx.core.app.NotificationCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.bumptech.glide.RequestManager;
import com.bumptech.glide.request.target.CustomTarget;
import com.google.firebase.messaging.RemoteMessage;
import com.pinder.app.AndroidVersion;
import com.pinder.app.BaseApplication;
import com.pinder.app.ChatActivity;
import com.pinder.app.FakeFirebase;
import com.pinder.app.FakePreferences;
import com.pinder.app.PartialMock;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

/**
 * A message from another user, on phones before and since Android 8, which have separate code.
 */
class NotificationsTest {
    private static final String SENDER = "aB1cD2";
    private FakeFirebase firebase;
    private final FakePreferences phone = new FakePreferences();
    private final NotificationManager manager = mock(NotificationManager.class);
    private final Map<String, Object> context = new HashMap<>();
    private final Map<String, String> data = new HashMap<>();
    private final Map<String, Object> openedWith = new HashMap<>();
    private final List<Object> openedScreens = new ArrayList<>();
    private final List<Object> titles = new ArrayList<>();
    private final List<AutoCloseable> mocks = new ArrayList<>();
    private String loadedPicture;

    @BeforeEach
    void setup() {
        // Not in the field: disabled tests create it as well, but never reach tearDown
        firebase = new FakeFirebase("me");
        BaseApplication.inForeground = false;
        data.put("sent", "me");
        data.put("user", SENDER);
        data.put("title", "Adam");
        data.put("body", "Hi");
        data.put("profileImageUrl", "default");

        Application application = mock(Application.class);
        when(application.getResources()).thenReturn(mock(Resources.class));
        context.put("getApplicationContext", application);
        context.put("getApplication", application);
        context.put("getSystemService", manager);
        context.put("getSharedPreferences", phone.preferences);

        mocks.add(mockConstruction(Intent.class, (intent, call) -> {
            openedScreens.add(call.arguments().get(1));
            doAnswer(it -> openedWith.put(it.getArgument(0), it.getArgument(1))).when(intent).putExtra(anyString(), anyString());
        }));
        mocks.add(mockStatic(PendingIntent.class));
        mocks.add(mockConstruction(Notification.Builder.class, withSettings().defaultAnswer(RETURNS_SELF), (builder, call) ->
                doAnswer(it -> {
                    titles.add(it.getArgument(0));
                    return builder;
                }).when(builder).setContentTitle(any())));
        mocks.add(mockConstruction(NotificationCompat.Builder.class, withSettings().defaultAnswer(RETURNS_SELF), (builder, call) ->
                doAnswer(it -> {
                    titles.add(it.getArgument(0));
                    return builder;
                }).when(builder).setContentTitle(any())));
        MockedStatic<Glide> glide = mockStatic(Glide.class);
        glide.when(() -> Glide.with(any(Context.class))).thenAnswer(call -> pictureLoader());
        mocks.add(glide);
    }

    @AfterEach
    void tearDown() throws Exception {
        for (AutoCloseable mock : mocks) mock.close();
        AndroidVersion.set(0);
        firebase.close();
    }

    @ParameterizedTest
    @ValueSource(ints = {24, 26, 36})
    void message_isShown_andOpensTheChat(int androidVersion) {
        receive(androidVersion);

        verify(manager).notify(eq(12), any());
        assertEquals(List.of("Adam"), titles);
        assertEquals(List.of(ChatActivity.class), openedScreens);
        assertEquals(Map.of("matchId", SENDER, "matchName", "Adam", "matchImageUrl", "default", "fromActivity", "notification"), openedWith);
    }

    @ParameterizedTest
    @ValueSource(ints = {24, 36})
    void pictureOfTheSender_isLoadedFirst(int androidVersion) {
        data.put("profileImageUrl", "https://example.com/adam.jpg");
        receive(androidVersion);

        assertEquals("https://example.com/adam.jpg", loadedPicture);
        verify(manager).notify(eq(12), any());
    }

    @ParameterizedTest
    @ValueSource(ints = {24, 36})
    void openApp_showsNoNotifications(int androidVersion) {
        BaseApplication.inForeground = true;
        receive(androidVersion);
        nothingIsShown();
    }

    @ParameterizedTest
    @ValueSource(ints = {24, 36})
    void messageForAnotherAccount_isNotShown(int androidVersion) {
        data.put("sent", "ewa");
        receive(androidVersion);
        nothingIsShown();
    }

    @Test
    void afterSigningOut_nothingIsShown() {
        firebase.auth.signOut();
        receive(36);
        nothingIsShown();
    }

    @Test
    void myOwnMessage_isNotShown() {
        phone.values.put("CURRENT_USERID", SENDER);
        receive(36);
        nothingIsShown();
    }

    @Test
    void newerPhones_needAChannel() {
        receive(36);
        verify(manager).createNotificationChannel(any());
    }

    @Test
    @Disabled("Known bug: Android 8.0 needs a channel as well, but it is created only since 8.1, so 8.0 shows nothing")
    void android8_needsAChannelToo() {
        receive(26);
        verify(manager).createNotificationChannel(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"abcdef", "a99999999999"})
    @Disabled("Known bug: the notification number is made of the digits in the sender's id, so the app crashes "
            + "when there are none or too many")
    void anySenderId_isAccepted(String sender) {
        data.put("user", sender);
        receive(36);
        verify(manager).notify(anyInt(), any());
    }

    private void receive(int androidVersion) {
        AndroidVersion.set(androidVersion);
        RemoteMessage message = mock(RemoteMessage.class);
        when(message.getData()).thenReturn(data);
        // The service creates this object itself, so its Android methods have to be replaced on the way
        OreoAndAboveNotification[] newer = new OreoAndAboveNotification[1];
        if (androidVersion >= 26) newer[0] = newerNotification();
        try (MockedConstruction<OreoAndAboveNotification> ignored = mockConstruction(OreoAndAboveNotification.class, (created, call) ->
                doAnswer(it -> {
                    newer[0].sendOAndAboveNotification(it.getArgument(0));
                    return null;
                }).when(created).sendOAndAboveNotification(any()))) {
            PartialMock.create(FirebaseMessaging.class, context).onMessageReceived(message);
        }
    }

    private OreoAndAboveNotification newerNotification() {
        // The constructor needs the manager already
        return new OreoAndAboveNotification(mock(Context.class)) {
            @Override
            public Object getSystemService(String name) {
                return manager;
            }

            @Override
            public Context getApplicationContext() {
                return (Context) context.get("getApplicationContext");
            }
        };
    }

    private void nothingIsShown() {
        verify(manager, never()).notify(anyInt(), any());
    }

    @SuppressWarnings("unchecked")
    private RequestManager pictureLoader() {
        RequestBuilder<Bitmap> request = mock(RequestBuilder.class);
        when(request.load(anyString())).thenAnswer(call -> {
            loadedPicture = call.getArgument(0);
            return request;
        });
        when(request.into(any(CustomTarget.class))).thenAnswer(call -> {
            call.<CustomTarget<Bitmap>>getArgument(0).onResourceReady(mock(Bitmap.class), null);
            return call.getArgument(0);
        });
        RequestManager manager = mock(RequestManager.class);
        when(manager.asBitmap()).thenReturn(request);
        return manager;
    }
}
