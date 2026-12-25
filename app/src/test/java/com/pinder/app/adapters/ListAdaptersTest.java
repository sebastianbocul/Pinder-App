package com.pinder.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.fragment.app.FragmentManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.bumptech.glide.RequestManager;
import com.pinder.app.R;
import com.pinder.app.ui.MainFragment;
import com.pinder.app.ui.MatchesFragment;
import com.pinder.app.ui.ProfileFragment;
import com.pinder.app.ui.SettingsFragment;
import com.pinder.app.ui.TagsManagerFragment;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListAdaptersTest {
    private static final String PICTURE = "https://example.com/1.jpg";
    private final Context context = mock(Context.class);
    private final ViewGroup parent = mock(ViewGroup.class);
    private final View item = mock(View.class);
    private final LayoutInflater inflater = mock(LayoutInflater.class);
    /** Addresses, or drawables of the app, in the order in which they were shown. */
    private final List<Object> pictures = new ArrayList<>();
    private MockedStatic<LayoutInflater> inflaters;
    private MockedStatic<Glide> glide;

    @BeforeEach
    void setup() {
        when(inflater.inflate(anyInt(), any(), anyBoolean())).thenReturn(item);
        when(parent.getContext()).thenReturn(context);
        when(item.getContext()).thenReturn(context);
        inflaters = mockStatic(LayoutInflater.class);
        inflaters.when(() -> LayoutInflater.from(any())).thenReturn(inflater);
        RequestManager manager = mock(RequestManager.class);
        when(manager.load(anyString())).thenAnswer(call -> show(call.getArgument(0)));
        when(manager.load(any(Integer.class))).thenAnswer(call -> show(call.getArgument(0)));
        glide = mockStatic(Glide.class);
        glide.when(() -> Glide.with(any(Context.class))).thenReturn(manager);
        glide.when(() -> Glide.with(any(View.class))).thenReturn(manager);
    }

    @AfterEach
    void tearDown() {
        glide.close();
        inflaters.close();
    }

    @Test
    void images_areShownInPages() {
        ArrayList<String> images = new ArrayList<>(Arrays.asList(PICTURE, "default"));
        ImageAdapter adapter = new ImageAdapter(context, images);
        assertEquals(2, adapter.getCount());
        try (MockedConstruction<ImageView> views = mockConstruction(ImageView.class)) {
            Object first = adapter.instantiateItem(parent, 0);
            adapter.instantiateItem(parent, 1);
            assertSame(views.constructed().get(0), first);
            verify(parent).addView((View) first, 0);
            adapter.destroyItem(parent, 0, first);
            verify(parent).removeView((View) first);
            assertEquals(true, adapter.isViewFromObject((View) first, first));
        }
        assertEquals(Arrays.asList(PICTURE, R.drawable.ic_profile_hq), pictures);
    }

    @Test
    void tabs_areInTheirOrder() {
        MainFragmentManagerPagerAdapter main = new MainFragmentManagerPagerAdapter(mock(FragmentManager.class), 5);
        List<Object> tabs = new ArrayList<>();
        for (int i = 0; i < main.getCount(); i++) tabs.add(main.getItem(i).getClass());
        assertEquals(Arrays.asList(SettingsFragment.class, ProfileFragment.class, MainFragment.class,
                MatchesFragment.class, TagsManagerFragment.class), tabs);
    }

    private Object show(Object picture) {
        pictures.add(picture);
        return mock(RequestBuilder.class);
    }
}
