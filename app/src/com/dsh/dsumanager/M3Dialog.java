package com.dsh.dsumanager;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.ListView;
import android.widget.TextView;

/** 设置页统一的 Material 3 风格弹窗，不改变平台对话框的回调和选择逻辑。 */
public final class M3Dialog {

    public static final class Builder extends I18nDialog.Builder {
        public Builder(Context context) {
            super(context, ThemeUtil.isDark(context)
                    ? android.R.style.Theme_Material_Dialog_Alert
                    : android.R.style.Theme_Material_Light_Dialog_Alert);
        }

        @Override
        public AlertDialog create() {
            AlertDialog dialog = super.create();
            configureWindow(dialog);
            View decor = dialog.getWindow().getDecorView();
            decor.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    style(dialog);
                }

                @Override
                public void onViewDetachedFromWindow(View v) { }
            });
            return dialog;
        }

        @Override
        public AlertDialog show() {
            AlertDialog dialog = create();
            dialog.show();
            return dialog;
        }
    }

    private static int dp(Context c, int value) {
        return Math.round(value * c.getResources().getDisplayMetrics().density);
    }

    private static GradientDrawable background(Context c, int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(c, radius));
        return d;
    }

    private static void style(AlertDialog dialog) {
        Context c = dialog.getContext();
        ThemeUtil.Palette p = ThemeUtil.palette(c);
        Window window = dialog.getWindow();
        if (window == null) return;
        window.getDecorView().setElevation(dp(c, 6));

        int titleId = c.getResources().getIdentifier("alertTitle", "id", "android");
        TextView title = dialog.findViewById(titleId);
        if (title != null) {
            title.setTextColor(p.onSurface);
            title.setTextSize(24);
            title.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        }
        TextView message = dialog.findViewById(android.R.id.message);
        if (message != null) {
            message.setTextColor(p.onSurfaceVariant);
            message.setTextSize(14);
            message.setLineSpacing(dp(c, 3), 1f);
        }
        for (int which : new int[]{AlertDialog.BUTTON_POSITIVE,
                AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL}) {
            Button button = dialog.getButton(which);
            if (button == null) continue;
            button.setAllCaps(false);
            button.setTextSize(14);
            button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            button.setTextColor(p.primary);
            button.setMinHeight(dp(c, 48));
            button.setMinimumHeight(dp(c, 48));
            button.setPadding(dp(c, 16), dp(c, 10), dp(c, 16), dp(c, 10));
            button.setBackground(new RippleDrawable(
                    ColorStateList.valueOf((p.primary & 0x00FFFFFF) | 0x1F000000),
                    background(c, android.graphics.Color.TRANSPARENT, 24), null));
        }
        ListView list = dialog.getListView();
        if (list != null) {
            list.setDivider(null);
            list.setDividerHeight(0);
            list.setPadding(dp(c, 8), dp(c, 8), dp(c, 8), dp(c, 8));
            list.setOnScrollListener(new android.widget.AbsListView.OnScrollListener() {
                @Override
                public void onScrollStateChanged(android.widget.AbsListView v, int state) { }

                @Override
                public void onScroll(android.widget.AbsListView v, int first, int count, int total) {
                    styleRows(list, p);
                }
            });
            styleRows(list, p);
        }
    }

    /** 在窗口加入屏幕前确定尺寸与位置，避免显示后重新布局造成跳动。 */
    private static void configureWindow(AlertDialog dialog) {
        Context c = dialog.getContext();
        Window window = dialog.getWindow();
        if (window == null) return;
        window.setBackgroundDrawable(background(c, ThemeUtil.palette(c).surfaceContainerHigh, 28));
        window.setDimAmount(0.32f);
        window.setGravity(Gravity.CENTER);
        int width = c.getResources().getDisplayMetrics().widthPixels - dp(c, 48);
        window.setLayout(Math.min(width, dp(c, 560)), ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static void styleRows(View view, ThemeUtil.Palette p) {
        if (view instanceof TextView) {
            TextView text = (TextView) view;
            text.setTextColor(p.onSurface);
            text.setTextSize(16);
            text.setMinHeight(dp(view.getContext(), 56));
            if (text instanceof CheckedTextView) {
                ((CheckedTextView) text).setCheckMarkTintList(new ColorStateList(
                        new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                        new int[]{p.primary, p.onSurfaceVariant}));
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) styleRows(group.getChildAt(i), p);
        }
    }

    private M3Dialog() { }
}
