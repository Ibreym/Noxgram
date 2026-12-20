package org.telegram.ui.Components;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.SimpleActionBar;
import org.telegram.ui.ActionBar.SimpleTextView;
import org.telegram.ui.ActionBar.Theme;

/**
 * Noxgram: an iOS Large Title over a list. The list gets room above its first item where a big bold title is drawn;
 * it scrolls with the content and, once it goes under the header, the small title of the header fades in.
 */
public class NoxLargeTitle extends RecyclerView.ItemDecoration {

    private static final int TITLE_SIZE_DP = 32;
    private static final int TITLE_SPACE_DP = 54;

    private final RecyclerListView listView;
    private final ActionBar actionBar;
    private final SimpleActionBar simpleActionBar;
    private final Theme.ResourcesProvider resourcesProvider;
    private final TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);

    private CharSequence lastTitle;
    private CharSequence lastEllipsized;
    private int lastWidth;
    private float lastCollapse = -1;

    private NoxLargeTitle(RecyclerListView listView, ActionBar actionBar, SimpleActionBar simpleActionBar, Theme.ResourcesProvider resourcesProvider) {
        this.listView = listView;
        this.actionBar = actionBar;
        this.simpleActionBar = simpleActionBar;
        this.resourcesProvider = resourcesProvider;
        paint.setTypeface(AndroidUtilities.bold());
        paint.setTextSize(dp(TITLE_SIZE_DP));
    }

    /** Puts a Large Title over the list when it is a plain vertical list under a header with a title. */
    public static NoxLargeTitle attach(RecyclerListView listView, View header, Theme.ResourcesProvider resourcesProvider) {
        if (listView == null || header == null) {
            return null;
        }
        final RecyclerView.LayoutManager layoutManager = listView.getLayoutManager();
        if (!(layoutManager instanceof LinearLayoutManager) || layoutManager instanceof GridLayoutManager) {
            return null;
        }
        final LinearLayoutManager linear = (LinearLayoutManager) layoutManager;
        if (linear.getOrientation() != RecyclerView.VERTICAL || linear.getReverseLayout() || linear.getStackFromEnd()) {
            return null;
        }
        final NoxLargeTitle largeTitle;
        if (header instanceof ActionBar) {
            largeTitle = new NoxLargeTitle(listView, (ActionBar) header, null, resourcesProvider);
        } else if (header instanceof SimpleActionBar) {
            largeTitle = new NoxLargeTitle(listView, null, (SimpleActionBar) header, resourcesProvider);
        } else {
            return null;
        }
        listView.addItemDecoration(largeTitle);
        return largeTitle;
    }

    private CharSequence getTitle() {
        if (actionBar != null) {
            if (actionBar.isActionModeShowed() || actionBar.isSearchFieldVisible()) {
                return null;
            }
            final SimpleTextView subtitle = actionBar.getSubtitleTextView();
            if (subtitle != null && subtitle.getVisibility() == View.VISIBLE && !TextUtils.isEmpty(subtitle.getText())) {
                return null;
            }
            return actionBar.getTitle();
        }
        return simpleActionBar != null ? simpleActionBar.getTitle() : null;
    }

    private boolean isEnabled() {
        return !TextUtils.isEmpty(getTitle());
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        if (parent.getChildAdapterPosition(view) == 0 && isEnabled()) {
            outRect.top += dp(TITLE_SPACE_DP);
        }
    }

    @Override
    public void onDrawOver(@NonNull Canvas canvas, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        final CharSequence title = getTitle();
        if (TextUtils.isEmpty(title)) {
            setSmallTitleAlpha(1f);
            return;
        }
        View first = null;
        for (int i = 0; i < parent.getChildCount(); i++) {
            final View child = parent.getChildAt(i);
            if (parent.getChildAdapterPosition(child) == 0) {
                first = child;
                break;
            }
        }
        final float headerBottom = parent.getPaddingTop();
        if (first == null) {
            setSmallTitleAlpha(1f);
            return;
        }
        final float baseline = first.getTop() + first.getTranslationY() - dp(16);
        final float textTop = baseline - dp(TITLE_SIZE_DP) * 0.75f;

        final int width = parent.getWidth() - dp(20) * 2;
        if (width <= 0) {
            return;
        }
        if (title != lastTitle && !TextUtils.equals(title, lastTitle) || width != lastWidth) {
            lastTitle = title;
            lastWidth = width;
            lastEllipsized = TextUtils.ellipsize(title, paint, width, TextUtils.TruncateAt.END);
        }

        paint.setColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
        final String text = lastEllipsized.toString();
        final float x = LocaleController.isRTL ? parent.getWidth() - dp(20) - paint.measureText(text) : dp(20);
        canvas.drawText(text, x, baseline, paint);

        // the small title shows once the large one is under the header
        final float collapse = Math.max(0f, Math.min(1f, (headerBottom - textTop) / (baseline - textTop)));
        setSmallTitleAlpha(collapse);
    }

    private void setSmallTitleAlpha(float alpha) {
        if (Math.abs(alpha - lastCollapse) < 0.005f) {
            return;
        }
        lastCollapse = alpha;
        if (simpleActionBar != null) {
            simpleActionBar.setTitlesAlpha(alpha);
        } else if (actionBar != null) {
            final SimpleTextView titleView = actionBar.getTitleTextView();
            if (titleView != null && !actionBar.isActionModeShowed() && !actionBar.isSearchFieldVisible()) {
                titleView.setAlpha(alpha);
            }
        }
    }

    /** Shows the small title again, for a screen that leaves the Large Title. */
    public void detach() {
        listView.removeItemDecoration(this);
        lastCollapse = -1;
        setSmallTitleAlpha(1f);
    }
}
