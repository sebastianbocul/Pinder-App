package com.pinder.app.adapters;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.pinder.app.R;
import com.pinder.app.models.ChatObject;
import com.pinder.app.models.TagsObject;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdaptersTest {
    private final View item = mock(View.class);

    @Test
    void chat_showsMyMessagesOnTheRight() {
        ChatAdapter adapter = new ChatAdapter(Arrays.asList(theirs(), mine()), mock(Context.class));

        assertEquals(2, adapter.getItemCount());
        assertEquals(ChatAdapter.MSG_TYPE_LEFT, adapter.getItemViewType(0));
        assertEquals(ChatAdapter.MSG_TYPE_RIGHT, adapter.getItemViewType(1));
    }

    @Test
    void chat_showsThePictureOnceForMessagesInARow() {
        List<ChatObject> messages = Arrays.asList(theirs(), theirs(), mine(), theirs());
        assertEquals(View.INVISIBLE, pictureVisibility(messages, 0));
        assertEquals(View.VISIBLE, pictureVisibility(messages, 1));
        assertEquals(View.GONE, pictureVisibility(messages, 2));
        assertEquals(View.VISIBLE, pictureVisibility(messages, 3));
    }

    @Test
    void tag_isDescribedByItsPreferences() {
        TextView name = view(R.id.tag, TextView.class);
        TextView gender = view(R.id.tag_gender, TextView.class);
        TextView age = view(R.id.tag_age, TextView.class);
        TextView distance = view(R.id.tag_distance, TextView.class);
        bindTag(new TagsObject("bike", "Female", "20", "30", "50"));

        verify(name).setText("#bike");
        verify(gender).setText("Female");
        verify(age).setText("20-30");
        verify(distance).setText("50");
    }

    @Test
    void tagWithTheBiggestDistance_hasNoLimit() {
        TextView distance = view(R.id.tag_distance, TextView.class);
        view(R.id.tag, TextView.class);
        view(R.id.tag_gender, TextView.class);
        view(R.id.tag_age, TextView.class);
        bindTag(new TagsObject("bike", "Any", "18", "99", "100000"));

        verify(distance).setText("∞");
    }

    private void bindTag(TagsObject tag) {
        view(R.id.tag_delete, ImageView.class);
        TagsAdapter adapter = new TagsAdapter(new ArrayList<>(Collections.singletonList(tag)));
        assertEquals(1, adapter.getItemCount());
        adapter.onBindViewHolder(new TagsAdapter.TagsViewHolder(item, null), 0);
    }

    private int pictureVisibility(List<ChatObject> messages, int position) {
        CircleImageView picture = view(R.id.chatImage, CircleImageView.class);
        view(R.id.message, TextView.class);
        view(R.id.container, LinearLayout.class);
        int[] visibility = {-1};
        doAnswer(call -> visibility[0] = call.getArgument(0)).when(picture).setVisibility(anyInt());
        ChatAdapter adapter = new ChatAdapter(messages, mock(Context.class));
        try (MockedStatic<Glide> ignored = mockStatic(Glide.class, RETURNS_DEEP_STUBS)) {
            adapter.onBindViewHolder(adapter.new ChatViewHolders(item, null), position);
        }
        return visibility[0];
    }

    private <T extends View> T view(int id, Class<T> type) {
        T view = mock(type);
        when(item.<T>findViewById(id)).thenReturn(view);
        return view;
    }

    private static ChatObject mine() {
        return new ChatObject("Hi", true, "default");
    }

    private static ChatObject theirs() {
        return new ChatObject("Hello", false, "default");
    }
}
