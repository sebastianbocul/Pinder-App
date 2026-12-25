package com.pinder.app.util;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.os.IBinder;
import android.text.TextPaint;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.Transformation;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.core.app.ActivityCompat;
import androidx.core.view.ViewCompat;

import com.pinder.app.StartActivity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ViewHelpersTest {
    private final View view = mock(View.class);
    private final ViewGroup.LayoutParams size = new ViewGroup.LayoutParams(0, 0);

    @BeforeEach
    void setup() {
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2;
        Resources resources = mock(Resources.class);
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        Context context = mock(Context.class);
        when(context.getResources()).thenReturn(resources);
        when(view.getContext()).thenReturn(context);
        when(view.getResources()).thenReturn(resources);
        when(view.getLayoutParams()).thenReturn(size);
        when(view.getMeasuredHeight()).thenReturn(200);
        ViewGroup parent = mock(ViewGroup.class);
        when(view.getParent()).thenReturn(parent);
    }

    @Test
    void expandedView_growsToItsFullHeight() throws Exception {
        for (Consumer<View> expand : List.<Consumer<View>>of(ExpandCollapseView::expand, ExpandCollapseView::expandAdBanner)) {
            Animation animation = start(expand);
            verify(view).setVisibility(View.VISIBLE);
            assertEquals(1, size.height);
            assertEquals(100, heightAt(animation, 0.5f));
            assertEquals(ViewGroup.LayoutParams.WRAP_CONTENT, heightAt(animation, 1));
            assertTrue(animation.willChangeBounds());
        }
    }

    @Test
    void collapsedView_shrinksAndDisappears() throws Exception {
        for (Consumer<View> collapse : List.<Consumer<View>>of(ExpandCollapseView::collapse, ExpandCollapseView::collapseAdBanner)) {
            Animation animation = start(collapse);
            assertEquals(150, heightAt(animation, 0.25f));
            heightAt(animation, 1);
            verify(view).setVisibility(View.GONE);
            assertTrue(animation.willChangeBounds());
        }
    }

    @Test
    void visibleView_isCollapsed_andHiddenOneExpanded() throws Exception {
        when(view.getVisibility()).thenReturn(View.VISIBLE);
        assertEquals(150, heightAt(start(ExpandCollapseView::decideExpandOrCollapse), 0.25f));
        when(view.getVisibility()).thenReturn(View.GONE);
        assertEquals(50, heightAt(start(ExpandCollapseView::decideExpandOrCollapse), 0.25f));
    }

    @Test
    void keyboard_isHiddenForTheFocusedField() {
        InputMethodManager keyboard = mock(InputMethodManager.class);
        IBinder window = mock(IBinder.class);
        when(view.getWindowToken()).thenReturn(window);
        Activity activity = mock(Activity.class);
        when(activity.getSystemService(Context.INPUT_METHOD_SERVICE)).thenReturn(keyboard);
        when(activity.getCurrentFocus()).thenReturn(view);

        HideSoftKeyboard.hideKeyboard(activity);
        verify(keyboard).hideSoftInputFromWindow(window, 0);

        when(activity.getCurrentFocus()).thenReturn(null);
        HideSoftKeyboard.hideKeyboard(activity);
        verify(keyboard).hideSoftInputFromWindow(null, 0);
    }

    @Test
    void logo_isPaintedAcrossItsWidth() {
        TextPaint paint = mock(TextPaint.class);
        when(paint.measureText("Pinder")).thenReturn(120f);
        TextView logo = mock(TextView.class);
        when(logo.getPaint()).thenReturn(paint);
        List<Object> widths = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        try (MockedConstruction<LinearGradient> gradient = mockConstruction(LinearGradient.class, (mock, call) -> {
            widths.add(call.arguments().get(2));
            for (int color : (int[]) call.arguments().get(4)) colors.add(color);
        }); MockedStatic<Color> color = mockStatic(Color.class)) {
            color.when(() -> Color.parseColor(any())).thenAnswer(call -> (int) Long.parseLong(call.<String>getArgument(0).substring(1), 16));
            PaintText.paintLogo(logo, "Pinder");
            verify(paint).setShader(gradient.constructed().get(0));
        }

        assertEquals(List.of(120f), widths);
        assertEquals(8, colors.size());
        verify(logo).setTextColor(0xE0232B);
    }

    @Test
    void locationPermission_isRequestedOnlyForTheArea() {
        Activity activity = mock(Activity.class);
        try (MockedStatic<ActivityCompat> compat = mockStatic(ActivityCompat.class)) {
            LocationPermission.request(activity);
            compat.verify(() -> ActivityCompat.requestPermissions(eq(activity),
                    eq(new String[]{"android.permission.ACCESS_COARSE_LOCATION"}), eq(Constants.requestLocationPermission)));
        }
    }

    @Test
    void ourScreens_areKeptBetweenTheSystemBars() {
        StartActivity activity = mock(StartActivity.class);
        when(activity.findViewById(android.R.id.content)).thenReturn(view);
        try (MockedStatic<ViewCompat> compat = mockStatic(ViewCompat.class)) {
            new SystemBarInsets().onActivityPostCreated(activity, null);
            compat.verify(() -> ViewCompat.setOnApplyWindowInsetsListener(eq(view), any()));
        }
    }

    @Test
    void screensOfLibraries_areLeftAlone() {
        try (MockedStatic<ViewCompat> compat = mockStatic(ViewCompat.class)) {
            new SystemBarInsets().onActivityPostCreated(mock(Activity.class), null);
            compat.verifyNoInteractions();
        }
    }

    private Animation start(Consumer<View> change) {
        clearInvocations(view);
        change.accept(view);
        ArgumentCaptor<Animation> animation = ArgumentCaptor.forClass(Animation.class);
        verify(view).startAnimation(animation.capture());
        return animation.getValue();
    }

    private int heightAt(Animation animation, float time) throws Exception {
        Method method = animation.getClass().getDeclaredMethod("applyTransformation", float.class, Transformation.class);
        method.setAccessible(true);
        method.invoke(animation, time, mock(Transformation.class));
        return size.height;
    }
}
