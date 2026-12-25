package com.pinder.app.adapters;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.pinder.app.R;
import com.pinder.app.models.TagsObject;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdaptersTest {
    private final View item = mock(View.class);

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

    private <T extends View> T view(int id, Class<T> type) {
        T view = mock(type);
        when(item.<T>findViewById(id)).thenReturn(view);
        return view;
    }
}
