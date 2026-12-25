package com.pinder.app.adapters;

import androidx.fragment.app.FragmentManager;

import com.pinder.app.ui.MainFragment;
import com.pinder.app.ui.MatchesFragment;
import com.pinder.app.ui.ProfileFragment;
import com.pinder.app.ui.SettingsFragment;
import com.pinder.app.ui.TagsManagerFragment;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class MainFragmentManagerPagerAdapterTest {
    @Test
    void tabs_areInTheirOrder() {
        MainFragmentManagerPagerAdapter main = new MainFragmentManagerPagerAdapter(mock(FragmentManager.class), 5);
        List<Object> tabs = new ArrayList<>();
        for (int i = 0; i < main.getCount(); i++) tabs.add(main.getItem(i).getClass());
        assertEquals(Arrays.asList(SettingsFragment.class, ProfileFragment.class, MainFragment.class,
                MatchesFragment.class, TagsManagerFragment.class), tabs);
    }
}
