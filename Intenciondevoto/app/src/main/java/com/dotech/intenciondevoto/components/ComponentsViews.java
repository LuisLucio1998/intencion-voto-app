package com.dotech.intenciondevoto.components;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.text.InputFilter;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.dotech.intenciondevoto.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ComponentsViews {
    private final Activity activity;
    private final HashMap<String, Integer> hashMapSources = new HashMap<>();
    private final LinearLayout linearLayout;
    public static final String TAG = ComponentsViews.class.getName();

    public ComponentsViews(Activity activity, LinearLayout linearLayout) {
        this.activity = activity;
        this.linearLayout = linearLayout;
    }

    private Spinner createSpinner(String hint, String[] options, ComponentItemLister<Object> itemSelectedListener, List<?> info, String tag, int index) {
        final Spinner spinner = new Spinner(activity, Spinner.MODE_DIALOG);
        spinner.setBackground(ContextCompat.getDrawable(activity, R.drawable.bg_spinner));
        String[] optSend = new String[options.length + 1];
        optSend[0] = "";
        System.arraycopy(options, 0, optSend, 1, options.length);
        spinner.setAdapter(new ArrayAdapter<CharSequence>(activity, R.layout.template_spinner, optSend));
        spinner.setId(View.generateViewId());
        spinner.setTag(R.string.hint, hint);
        spinner.setTag(R.string.column, tag);
        spinner.setTag(R.string.info_array, info == null ? Arrays.stream(options).collect(Collectors.toList()) : info);

        spinner.setSelection(index, false);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (i == 0) { // la pos 0 es para un campo vacio, no tiene validez en acciones
                    return;
                }
                if (itemSelectedListener != null) {
                    List<?> arreglo = (List<?>) spinner.getTag(R.string.info_array);
                    if (arreglo == null) {
                        return;
                    }
                    Object something = arreglo.get(i - 1);
                    itemSelectedListener.onSelectItem(something, i);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
        int margin = (int) activity.getResources().getDimension(R.dimen.marginTopBottom);
        spinner.setPadding(margin, margin, margin, margin);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = margin;
        params.topMargin = margin;
        params.leftMargin = margin;
        params.rightMargin = margin;
        spinner.setLayoutParams(params);
        return spinner;
    }

    private TextInputLayout createEditText(String hint, int maxLength, int inputType, String tag, boolean isEnabled, String text) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        int margin = (int) activity.getResources().getDimension(R.dimen.marginTopBottom);
        TextInputLayout textInputLayout = new TextInputLayout(new ContextThemeWrapper(activity, com.google.android.material.R.style.Widget_MaterialComponents_TextInputLayout_OutlinedBox));
        textInputLayout.setPadding(margin, margin, margin, margin);
        textInputLayout.setId(View.generateViewId());
        textInputLayout.setHint(hint);
        textInputLayout.setTag(R.string.hint, hint);
        textInputLayout.setTag(R.string.column, tag);
        textInputLayout.setEnabled(isEnabled);
        TextInputEditText editText = new TextInputEditText(textInputLayout.getContext());
        editText.setText(text);
        editText.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        editText.setInputType(inputType);
        editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(maxLength)});
        editText.setTextColor(ContextCompat.getColor(activity, R.color.black));
        textInputLayout.addView(editText);

        textInputLayout.setLayoutParams(layoutParams);
        textInputLayout.setBoxCornerRadii(5, 5, 5, 5);
        return textInputLayout;
    }

    @NonNull
    private TextView createLabel(String hint, String tag) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        TextView textView = new TextView(new ContextThemeWrapper(activity, R.style.template_textViewDynamics));
        if (hint != null) textView.setText(hint);
        int margin = (int) activity.getResources().getDimension(R.dimen.marginTopBottom);
        textView.setPadding(margin, margin, margin, margin);
        textView.setId(View.generateViewId());
        textView.setTag(R.string.hint, hint);
        textView.setTag(R.string.column, tag);
        textView.setLayoutParams(layoutParams);
        return textView;
    }

    private View createCheckBox(String[] options, CheckBoxItemChange<Object> checkBoxItemChange, List<?> info, String tag, int maxInLine) {
        LinearLayout layParent = new LinearLayout(activity);
        layParent.setTag(R.string.column, tag + "_p");
        layParent.setOrientation(LinearLayout.VERTICAL);
        layParent.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        layParent.setId(View.generateViewId());

        LinearLayout tmp = new LinearLayout(activity);
        tmp.setId(View.generateViewId());
        tmp.setOrientation(LinearLayout.HORIZONTAL);
        tmp.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tmp.setWeightSum(maxInLine);
        int j = 1;
        for (int i = 0; i < options.length; i++) {
            CheckBox checkBox = new CheckBox(activity);
            checkBox.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            checkBox.setText(options[i]);
            checkBox.setId(View.generateViewId());
            checkBox.setButtonTintList(ColorStateList.valueOf(ContextCompat.getColor(activity, R.color.secondary)));
            int finalI = i;
            checkBox.setOnCheckedChangeListener((compoundButton, b) -> {
                Object something = info.get(finalI);
                if (checkBoxItemChange != null) {
                    checkBoxItemChange.onCheckBoxCheck(something, options[finalI], finalI, b);
                }
            });
            String tagCheckbox = String.format(Locale.getDefault(), "%s_%d", tag, i);
            hashMapSources.put(tagCheckbox, checkBox.getId());
            tmp.addView(checkBox);
            if (j == maxInLine) {
                layParent.addView(tmp);
                tmp = new LinearLayout(activity);
                tmp.setId(View.generateViewId());
                tmp.setOrientation(LinearLayout.HORIZONTAL);
                tmp.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                tmp.setWeightSum(maxInLine);
                j = 0;
            }
            j++;
        }
        if (j != 0) {
            layParent.addView(tmp);
        }
        return layParent;
    }

    @NonNull
    private View createCheckBoxSingleton(String hint, String tag, boolean checked, CheckBoxItemChange<Object> checkBoxItemChange, boolean isEnabled) {
        CheckBox checkBox = new CheckBox(activity);
        checkBox.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        checkBox.setText(hint);
        checkBox.setTag(R.string.hint, hint);
        checkBox.setTag(R.string.column, tag);
        checkBox.setId(View.generateViewId());
        checkBox.setChecked(checked);
        checkBox.setEnabled(!isEnabled);
        checkBox.setButtonTintList(ColorStateList.valueOf(ContextCompat.getColor(activity, R.color.secondary)));
        checkBox.setOnCheckedChangeListener((compoundButton, b) -> {
            if (checkBoxItemChange != null) {
                checkBoxItemChange.onCheckBoxCheck(null, tag, 0, b);
            }
        });
        return checkBox;
    }

    public void fillLinearLayout(List<CompontentResource<?>> resources) {
        View view = null;
        for (CompontentResource<?> resource : resources) {
            switch (resource.getComponentTypeEnum()) {
                case LABEL:
                    view = createLabel(resource.getHint(), resource.getTag());
                    break;
                case SPINNER:
                    view = createSpinner(resource.getHint(), resource.getOptions(), (ComponentItemLister<Object>) resource.getOnItemSelectedListener(), resource.getInfo(), resource.getTag(), resource.getSpinnerIndex());
                    break;
                case EDITTEXT:
                    view = createEditText(resource.getHint(), resource.getMaxLength(), resource.getInputType(), resource.getTag(), resource.isEnabled(), resource.getText());
                    break;
                case CHECKBOX:
                    view = createCheckBox(resource.getOptions(), (CheckBoxItemChange<Object>) resource.getCheckBoxItemChange(), resource.getInfo(), resource.getTag(), resource.getMaxInLine());
                    break;
                case CHECKBOX_SINGLETON:
                    view = createCheckBoxSingleton(resource.getHint(), resource.getTag(), resource.isCheckedInitial(), (CheckBoxItemChange<Object>) resource.getCheckBoxItemChange(), resource.isEnabled());
                    break;
            }
            if (view != null) {
                if (resource.getComponentTypeEnum().equals(ComponentTypeEnum.CHECKBOX)) {
                    hashMapSources.put(resource.getTag() + "_p", view.getId());
                } else {
                    hashMapSources.put(resource.getTag(), view.getId());
                    view.setVisibility(resource.isVisible() ? View.VISIBLE : View.GONE);
                }
                linearLayout.addView(view);
            }
        }
    }


    /**
     * Checa que todos los campos del linearlayout se hayan llenado con al menos un valor
     * En el spinner, te dice que valor
     * Si el campo no esta visible, no se considera como valido
     * Nota: los labels y checkbox no se verifican
     *
     * @return el hint del campo que falta
     */
    public String checkFillInputs() {
        for (int i = 0; i < linearLayout.getChildCount(); i++) {
            View view = linearLayout.getChildAt(i);
            if (view.getVisibility() == View.GONE) {
                continue;
            }
            if (view instanceof Spinner) {
                Spinner spinner = (Spinner) view;
                if (spinner.getSelectedItemPosition() == 0) {
                    return spinner.getTag(R.string.hint).toString();
                }
            }
            if (view instanceof TextInputLayout) {
                TextInputLayout textInputLayout = (TextInputLayout) view;
                EditText editText = textInputLayout.getEditText();
                if (editText != null && editText.getText().toString().isEmpty()) {
                    return editText.getHint().toString();
                }
            }
        }
        return null;
    }

    /**
     * Obtiene los inputs mapeados, el column tag es la llave, y el texto el valor
     * Solo aplica para spinner y editext
     * Si es spinner, obtiene el valor de la opcion elegida
     * Si el spinner o el texto se encuentran vacios, no afectara en los textos.
     * Con {@link #checkFillInputs()} puedes revisar antes si todos los campos estan llenados
     * Los Checkbox se lanza en un string con el sig formato : $pos:$estatus (1:false,2:true,3:true)
     *
     * @return hashmap
     */
    public HashMap<String, String> getValueInputs() {
        HashMap<String, String> hashMap = new HashMap<>();
        for (int i = 0; i < linearLayout.getChildCount(); i++) {
            View view = linearLayout.getChildAt(i);
            if (view instanceof Spinner) {
                Spinner spinner = (Spinner) view;
                hashMap.put(spinner.getTag(R.string.column).toString(), spinner.getSelectedItem().toString());
            } else if (view instanceof TextInputLayout) {
                TextInputLayout textInputLayout = (TextInputLayout) view;
                EditText editText = textInputLayout.getEditText();
                assert editText != null;
                hashMap.put(textInputLayout.getTag(R.string.column).toString(), editText.getText().toString());
            } else if (view instanceof CheckBox) {
                CheckBox checkBox = (CheckBox) view;
                hashMap.put(checkBox.getTag(R.string.column).toString(), checkBox.isChecked() + "");
            } else if (view instanceof LinearLayout) {
                LinearLayout lnParent = (LinearLayout) view;
                String t = lnParent.getTag(R.string.column).toString();
                StringBuilder value = new StringBuilder();
                int contador = 0;
                for (int j = 0; j < lnParent.getChildCount(); j++) {
                    LinearLayout layoutC = (LinearLayout) lnParent.getChildAt(j);
                    for (int k = 0; k < layoutC.getChildCount(); k++) {
                        CheckBox checkBox = (CheckBox) layoutC.getChildAt(k);
                        if (contador > 0) {
                            value.append(",");
                        }
                        value.append(contador).append(":").append(checkBox.isChecked());
                        contador++;
                    }
                }
                hashMap.put(t, value.toString());
            }
        }
        return hashMap;
    }

    /**
     * Obtiene las vistas, en checkbox solo obtiene el padre
     *
     * @param tag tag
     * @return view
     */
    public View getViewByTag(String tag) {
        Integer id = hashMapSources.get(tag);
        if (id == null) {
            return null;
        }
        return linearLayout.findViewById(id);
    }

    public void setInfoSpinner(String tag, String[] options, List<?> info) {
        View v = getViewByTag(tag);
        if (!(v instanceof Spinner)) {
            Log.d(TAG, "setInfoSpinner: no se encontro el spinner");
            return;
        }
        Spinner spinner = (Spinner) v;
        String[] optSend = new String[options.length + 1];
        optSend[0] = "";
        System.arraycopy(options, 0, optSend, 1, options.length);
        spinner.setAdapter(new ArrayAdapter<CharSequence>(activity, R.layout.template_spinner, optSend));
        spinner.setTag(R.string.info_array, info);
        spinner.setSelection(0, false);
    }
}
