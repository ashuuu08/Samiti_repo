package com.samiti.app.utils;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.samiti.app.R;

public class UiHelper {

    public static BottomSheetDialog createSheet(Context ctx, String title, LinearLayout bodyContainer, String buttonText, View.OnClickListener onSave) {
        BottomSheetDialog dialog = new BottomSheetDialog(ctx);
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 36, 48, 48);
        root.setBackgroundColor(ctx.getColor(R.color.white));

        TextView tvTitle = new TextView(ctx);
        tvTitle.setText(title);
        tvTitle.setTextSize(19);
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        tvTitle.setTextColor(ctx.getColor(R.color.primary_blue));
        tvTitle.setPadding(0, 0, 0, 24);
        root.addView(tvTitle);

        root.addView(bodyContainer);

        MaterialButton btn = new MaterialButton(ctx);
        btn.setText(buttonText);
        btn.setCornerRadius(24);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 136);
        lp.topMargin = 28;
        btn.setLayoutParams(lp);
        btn.setOnClickListener(onSave);
        root.addView(btn);

        dialog.setContentView(root);
        return dialog;
    }

    public static TextInputEditText addField(Context ctx, LinearLayout parent, String hint, String initialValue, int inputType) {
        TextInputLayout til = new TextInputLayout(ctx, null, com.google.android.material.R.attr.textInputOutlinedStyle);
        til.setHint(hint);
        til.setBoxCornerRadii(24, 24, 24, 24);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = 20;
        til.setLayoutParams(lp);

        TextInputEditText et = new TextInputEditText(til.getContext());
        if (initialValue != null) et.setText(initialValue);
        if (inputType != 0) et.setInputType(inputType);
        til.addView(et);
        parent.addView(til);
        return et;
    }
}
