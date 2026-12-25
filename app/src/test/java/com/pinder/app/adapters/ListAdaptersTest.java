package com.pinder.app.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.FragmentManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.bumptech.glide.RequestManager;
import com.mikhaellopez.circularimageview.CircularImageView;
import com.pinder.app.ChatActivity;
import com.pinder.app.PartialMock;
import com.pinder.app.R;
import com.pinder.app.models.Card;
import com.pinder.app.models.MatchesObject;
import com.pinder.app.models.PopularTagsObject;
import com.pinder.app.ui.MainFragment;
import com.pinder.app.ui.MatchesFragment;
import com.pinder.app.ui.PopularTagsFragment;
import com.pinder.app.ui.ProfileFragment;
import com.pinder.app.ui.SettingsFragment;
import com.pinder.app.ui.TagsFragment;
import com.pinder.app.ui.TagsManagerFragment;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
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
    void unansweredMatch_isBold() {
        TextView name = view(R.id.MatchName, TextView.class);
        TextView message = view(R.id.lastMessage, TextView.class);
        view(R.id.MatchImage, CircularImageView.class);
        MatchesAdapter adapter = new MatchesAdapter(Arrays.asList(match(false, PICTURE), match(true, "default")), context);
        assertEquals(2, adapter.getItemCount());

        MatchesAdapter.MatchesViewHolders holder = adapter.onCreateViewHolder(parent, 0);
        adapter.onBindViewHolder(holder, 0);
        verify(name).setText("Adam");
        verify(message).setText("Hi");
        verify(message).setTypeface(null, Typeface.BOLD);
        verify(name).setTypeface(null, Typeface.BOLD);

        adapter.onBindViewHolder(holder, 1);
        verify(message).setTypeface(null, Typeface.NORMAL);
        assertEquals(Arrays.asList(PICTURE, R.drawable.ic_profile_hq), pictures);
    }

    @Test
    void tappedMatch_opensTheirChat() {
        view(R.id.MatchName, TextView.class);
        view(R.id.lastMessage, TextView.class);
        view(R.id.MatchImage, CircularImageView.class);
        MatchesAdapter adapter = new MatchesAdapter(Collections.singletonList(match(true, PICTURE)), context);
        adapter.onBindViewHolder(adapter.onCreateViewHolder(parent, 0), 0);
        Map<String, String> sent = new HashMap<>();
        List<Object> screens = new ArrayList<>();
        try (MockedConstruction<Intent> intents = mockConstruction(Intent.class, (intent, call) -> screens.add(call.arguments().get(1)));
             MockedConstruction<Bundle> bundles = mockConstruction(Bundle.class, (bundle, call) ->
                     doAnswer(it -> sent.put(it.getArgument(0), it.getArgument(1))).when(bundle).putString(any(), any()))) {
            tap(item);
        }

        verify(context).startActivity(any());
        assertEquals(Collections.singletonList(ChatActivity.class), screens);
        assertEquals(Map.of("matchId", "adam", "matchName", "Adam", "matchImageUrl", PICTURE), sent);
    }

    @ParameterizedTest
    @CsvSource({"Male, He likes you!", "Female, She likes you!"})
    void cardOfSomeoneWhoLikesMe_hasAStar(String gender, String message) {
        ImageView star = showCard(card(gender, true, PICTURE));

        verify(star).setVisibility(View.VISIBLE);
        assertEquals(Collections.singletonList(PICTURE), pictures);
        try (MockedStatic<Toast> toast = mockStatic(Toast.class)) {
            List<Object> shown = new ArrayList<>();
            toast.when(() -> Toast.makeText(any(), any(CharSequence.class), anyInt())).thenAnswer(call -> {
                shown.add(call.getArgument(1));
                return mock(Toast.class);
            });
            tap(star);
            assertEquals(Collections.singletonList(message), shown);
        }
    }

    @Test
    void cardOfSomeoneElse_hasNoStar() {
        ImageView star = showCard(card("Male", false, "default"));

        verify(star, never()).setVisibility(View.VISIBLE);
        assertEquals(Collections.singletonList(R.drawable.ic_profile_hq), pictures);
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
    void tagLists_showTheirTexts() {
        TextView popularName = view(R.id.tag_name, TextView.class);
        TextView popularity = view(R.id.tag_popularity, TextView.class);
        PopularTagsAdapter popular = new PopularTagsAdapter(context, new ArrayList<>(Collections.singletonList(new PopularTagsObject("bike", 7))));
        popular.onBindViewHolder(popular.onCreateViewHolder(parent, 0), 0);
        assertEquals(1, popular.getItemCount());
        verify(popularName).setText("bike");
        verify(popularity).setText("7");

        TextView mine = view(R.id.myTags, TextView.class);
        TagsManagerAdapter manager = new TagsManagerAdapter(context, Collections.singletonList("#bike"));
        manager.onBindViewHolder(manager.onCreateViewHolder(parent, 0), 0);
        assertEquals(1, manager.getItemCount());
        verify(mine).setText("#bike");
    }

    @ParameterizedTest
    @ValueSource(ints = {ChatAdapter.MSG_TYPE_LEFT, ChatAdapter.MSG_TYPE_RIGHT})
    void messages_haveALayoutForEachSide(int side) {
        view(R.id.chatImage, CircleImageView.class);
        view(R.id.message, TextView.class);
        view(R.id.container, LinearLayout.class);
        new ChatAdapter(Collections.emptyList(), context).onCreateViewHolder(parent, side);
        verify(inflater).inflate(side == ChatAdapter.MSG_TYPE_RIGHT ? R.layout.item_chat_right : R.layout.item_chat_left, null, false);
    }

    @Test
    void tagAboveMatches_canBeTapped() {
        Button button = view(R.id.itemTagButton, Button.class);
        MatchesTagsAdapter adapter = new MatchesTagsAdapter(context, Collections.singletonList("bike"));
        adapter.onBindViewHolder(adapter.onCreateViewHolder(parent, 0), 0);
        assertEquals(1, adapter.getItemCount());
        verify(button).setText("bike");

        List<View> tapped = new ArrayList<>();
        adapter.setClickListener((view, position) -> tapped.add(view));
        tap(button);
        assertEquals(Collections.singletonList(button), tapped);
    }

    @Test
    void tabs_areInTheirOrder() {
        MainFragmentManagerPagerAdapter main = new MainFragmentManagerPagerAdapter(mock(FragmentManager.class), 5);
        List<Object> tabs = new ArrayList<>();
        for (int i = 0; i < main.getCount(); i++) tabs.add(main.getItem(i).getClass());
        assertEquals(Arrays.asList(SettingsFragment.class, ProfileFragment.class, MainFragment.class,
                MatchesFragment.class, TagsManagerFragment.class), tabs);

        TagsManagerPagerAdapter tags = new TagsManagerPagerAdapter(mock(FragmentManager.class), 2);
        assertEquals(2, tags.getCount());
        assertEquals(TagsFragment.class, tags.getItem(0).getClass());
        assertEquals(PopularTagsFragment.class, tags.getItem(1).getClass());
    }

    private ImageView showCard(Card card) {
        TextView name = view(R.id.name, TextView.class);
        TextView tags = view(R.id.tags, TextView.class);
        view(R.id.image, ImageView.class);
        ImageView star = view(R.id.star_icon, ImageView.class);
        Map<String, Object> results = new HashMap<>();
        results.put("getItem", card);
        results.put("getContext", context);
        PartialMock.create(CardsAdapter.class, results, context, R.layout.item_card, Collections.singletonList(card)).getView(0, null, parent);
        verify(name).setText("Adam");
        verify(tags).setText("#date ");
        return star;
    }

    private Object show(Object picture) {
        pictures.add(picture);
        return mock(RequestBuilder.class);
    }

    private static void tap(View view) {
        ArgumentCaptor<View.OnClickListener> listener = ArgumentCaptor.forClass(View.OnClickListener.class);
        verify(view).setOnClickListener(listener.capture());
        listener.getValue().onClick(view);
    }

    private <T extends View> T view(int id, Class<T> type) {
        T view = mock(type);
        when(item.<T>findViewById(id)).thenReturn(view);
        return view;
    }

    private static MatchesObject match(boolean createdByMe, String picture) {
        return new MatchesObject("adam", "Adam", picture, "Hi", createdByMe, "1", new ArrayList<>());
    }

    private static Card card(String gender, boolean likesMe, String picture) {
        return new Card("adam", "Adam", picture, Collections.emptyList(), gender, "01/01/1990", "#date ", Collections.emptyMap(),
                1, "", likesMe, "");
    }
}
