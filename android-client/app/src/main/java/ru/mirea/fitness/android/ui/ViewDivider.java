package ru.mirea.fitness.android.ui;

import android.content.Context;
import android.view.View;

public class ViewDivider extends View {

    public ViewDivider(Context context) {
        super(context);

        setBackgroundColor(
                0xFFE0E0E0
        );

        setLayoutParams(
                new android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                        2
                )
        );
    }
}
