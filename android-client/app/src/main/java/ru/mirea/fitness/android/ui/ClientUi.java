package ru.mirea.fitness.android.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class ClientUi {

    public static final int BACKGROUND = Color.rgb(11, 18, 32);
    public static final int CARD = Color.rgb(21, 31, 50);
    public static final int SURFACE = Color.rgb(28, 41, 64);
    public static final int PRIMARY = Color.rgb(59, 130, 246);
    public static final int ACCENT = Color.rgb(45, 212, 191);
    public static final int TEXT = Color.rgb(241, 245, 249);
    public static final int MUTED = Color.rgb(167, 180, 200);
    public static final int BORDER = Color.rgb(48, 65, 94);
    public static final int DANGER = Color.rgb(239, 91, 91);
    public static final int SUCCESS = Color.rgb(52, 211, 153);

    private ClientUi() {}

    public static int dp(Context context, int value) {
        return Math.round(
                value * context.getResources().getDisplayMetrics().density
        );
    }

    public static GradientDrawable background(
            Context context,
            int color,
            int strokeColor,
            int radius
    ) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(context, radius));

        if (strokeColor != Color.TRANSPARENT) {
            drawable.setStroke(dp(context, 1), strokeColor);
        }

        return drawable;
    }

    public static LinearLayout card(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(
                dp(context, 16),
                dp(context, 16),
                dp(context, 16),
                dp(context, 16)
        );
        layout.setBackground(background(context, CARD, BORDER, 18));
        return layout;
    }

    public static TextView text(
            Context context,
            String value,
            float size,
            int color
    ) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    public static TextView heading(Context context, String value) {
        TextView view = text(context, value, 23, TEXT);
        view.setTypeface(null, Typeface.BOLD);
        return view;
    }

    public static Button button(
            Context context,
            String value,
            int color
    ) {
        Button button = new Button(context);
        button.setText(value);
        button.setTextSize(14);
        button.setAllCaps(false);
        button.setTextColor(TEXT);
        button.setMinHeight(dp(context, 48));
        button.setPadding(
                dp(context, 16),
                dp(context, 8),
                dp(context, 16),
                dp(context, 8)
        );
        button.setBackground(background(context, color, Color.TRANSPARENT, 14));
        button.setStateListAnimator(null);
        return button;
    }

    public static EditText edit(Context context, String hint) {
        EditText edit = new EditText(context);
        edit.setSingleLine(true);
        edit.setTextSize(15);
        edit.setTextColor(TEXT);
        edit.setHintTextColor(MUTED);
        edit.setHint(hint);
        edit.setPadding(
                dp(context, 14),
                dp(context, 12),
                dp(context, 14),
                dp(context, 12)
        );
        edit.setBackground(background(context, SURFACE, BORDER, 14));
        return edit;
    }

    public static void space(LinearLayout parent, Context context, int height) {
        View view = new View(context);
        parent.addView(
                view,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(context, height)
                )
        );
    }

    public static void addButton(
            LinearLayout parent,
            Button button,
            Context context
    ) {
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.bottomMargin = dp(context, 9);
        parent.addView(button, params);
    }

    public static void addCard(
            LinearLayout parent,
            View card,
            Context context
    ) {
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.bottomMargin = dp(context, 12);
        parent.addView(card, params);
    }
}