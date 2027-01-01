package com.dsh.dsumanager;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;

/** 统一翻译弹窗标题、正文、列表与按钮。 */
public final class I18nDialog {

    public static class Builder extends AlertDialog.Builder {
        private final Context context;

        public Builder(Context c) {
            super(c);
            this.context = c;
        }

        public Builder(Context c, int themeResId) {
            super(c, themeResId);
            this.context = c;
        }

        private CharSequence t(CharSequence s) {
            return s == null ? null : I18n.t(context, s.toString());
        }

        private CharSequence[] t(CharSequence[] items) {
            if (items == null) return null;
            CharSequence[] out = new CharSequence[items.length];
            for (int i = 0; i < items.length; i++) out[i] = t(items[i]);
            return out;
        }

        @Override
        public Builder setTitle(CharSequence title) {
            super.setTitle(t(title));
            return this;
        }

        @Override
        public Builder setMessage(CharSequence message) {
            super.setMessage(t(message));
            return this;
        }

        @Override
        public Builder setItems(CharSequence[] items, DialogInterface.OnClickListener listener) {
            super.setItems(t(items), listener);
            return this;
        }

        @Override
        public Builder setSingleChoiceItems(CharSequence[] items, int checkedItem,
                                            DialogInterface.OnClickListener listener) {
            super.setSingleChoiceItems(t(items), checkedItem, listener);
            return this;
        }

        @Override
        public Builder setMultiChoiceItems(CharSequence[] items, boolean[] checkedItems,
                                           DialogInterface.OnMultiChoiceClickListener listener) {
            super.setMultiChoiceItems(t(items), checkedItems, listener);
            return this;
        }

        @Override
        public Builder setPositiveButton(CharSequence text, DialogInterface.OnClickListener listener) {
            super.setPositiveButton(t(text), listener);
            return this;
        }

        @Override
        public Builder setNegativeButton(CharSequence text, DialogInterface.OnClickListener listener) {
            super.setNegativeButton(t(text), listener);
            return this;
        }

        @Override
        public Builder setNeutralButton(CharSequence text, DialogInterface.OnClickListener listener) {
            super.setNeutralButton(t(text), listener);
            return this;
        }
    }

    private I18nDialog() {}
}
