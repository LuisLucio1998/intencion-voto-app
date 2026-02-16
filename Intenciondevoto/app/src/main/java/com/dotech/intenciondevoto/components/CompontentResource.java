package com.dotech.intenciondevoto.components;

import java.util.List;
import java.util.function.Function;

public class CompontentResource<T> {
    private final String hint;
    private boolean checkedInitial;
    private int spinnerIndex = 0;
    private String text;
    private int maxInLine;
    private List<T> info = null;
    private int maxLength;
    private int inputType;
    private String [] options;
    private final ComponentTypeEnum componentTypeEnum;
    private String tag = null;
    private ComponentItemLister<T> onItemSelectedListener = null;
    private boolean enabled = false;
    private CheckBoxItemChange<T> checkBoxItemChange = null;
    private boolean visible = true;
    /**
     * Constructor para los edittext
     * @param hint hint
     * @param maxLength max
     * @param inputType tipo
     */
    public CompontentResource(String hint, int maxLength, int inputType, String tag) {
        this(hint, maxLength,inputType, tag, true, "");
    }

    /**
     * Constructor para los edittext
     * @param hint hint
     * @param maxLength max
     * @param inputType tipo
     * @param tag tag
     * @param enabled si esta habilitado
     */
    public CompontentResource(String hint, int maxLength, int inputType, String tag, boolean enabled, String text) {
        this.componentTypeEnum = ComponentTypeEnum.EDITTEXT;
        this.hint = hint;
        this.maxLength = maxLength;
        this.inputType = inputType;
        this.tag = tag;
        this.enabled = enabled;
        this.text = text;
    }

    /**
     * Constructor para los label
     * @param hint hint
     */
    public CompontentResource(String hint) {
        this.componentTypeEnum = ComponentTypeEnum.LABEL;
        this.hint = hint;
    }

    /**
     * constructor de label con tag para ser buscado
     * @param hint hint
     * @param tag tag
     */
    public CompontentResource(String hint, String tag) {
        this.componentTypeEnum = ComponentTypeEnum.LABEL;
        this.hint = hint;
        this.tag = tag;
    }
    /**
     * Constructor para los spinner
     * @param tag tag String[] options
     */
    public CompontentResource(String hint, Function<T, String> i, String tag, List<T> info, ComponentItemLister<T> onItemSelectedListener) {
        this.hint = hint;
        this.componentTypeEnum = ComponentTypeEnum.SPINNER;
        this.options = info.stream().map(i).toArray(String[]::new);
        this.tag = tag;
        this.onItemSelectedListener = onItemSelectedListener;
        this.info = info;
    }

    /**
     * Constructor para los checkboxs
     * @param maxInLine numero maximo de checkbox por linea
     * @param tag tag String[] options
     */
    public CompontentResource(String hint, Function<T, String> i, String tag, List<T> info, int maxInLine, CheckBoxItemChange<T> checkBoxItemChange) {
        this.hint = hint;
        this.componentTypeEnum = ComponentTypeEnum.CHECKBOX;
        this.options = info.stream().map(i).toArray(String[]::new);
        this.tag = tag;
        this.maxInLine = maxInLine;
        this.info = info;
        this.checkBoxItemChange = checkBoxItemChange;
    }
    /**
     * Constructor para un solo checkbox
     * @param tag tag String[] options
     */
    public CompontentResource(String hint, String tag, CheckBoxItemChange<T> checkBoxItemChange, boolean checkedInitial) {
        this.hint = hint;
        this.componentTypeEnum = ComponentTypeEnum.CHECKBOX_SINGLETON;
        this.tag = tag;
        this.checkBoxItemChange = checkBoxItemChange;
        this.checkedInitial = checkedInitial;
        this.enabled = checkedInitial;
    }
    /**
     * Constructor para los spinner simples con selector inical
     * @param options options
     * @param tag tag String[] options
     * @param spinnerIndex index inicial
     */
    public CompontentResource(String hint,String [] options, String tag, ComponentItemLister<T> onItemSelectedListener, int spinnerIndex) {
        this.hint = hint;
        this.componentTypeEnum = ComponentTypeEnum.SPINNER;
        this.options = options;
        this.tag = tag;
        this.onItemSelectedListener = onItemSelectedListener;
        this.spinnerIndex = spinnerIndex;
    }
    /**
     * Constructor para los spinner simples
     * @param options options
     * @param tag tag String[] options
     */
    public CompontentResource(String hint,String [] options, String tag, ComponentItemLister<T> onItemSelectedListener) {
        this.hint = hint;
        this.componentTypeEnum = ComponentTypeEnum.SPINNER;
        this.options = options;
        this.tag = tag;
        this.onItemSelectedListener = onItemSelectedListener;
    }
    public String getHint() {
        return hint;
    }

    public int getMaxLength() {
        return maxLength;
    }

    public int getInputType() {
        return inputType;
    }

    public String[] getOptions() {
        return options;
    }

    public ComponentTypeEnum getComponentTypeEnum() {
        return componentTypeEnum;
    }

    public String getTag() {
        return tag;
    }

    public ComponentItemLister<T> getOnItemSelectedListener() {
        return onItemSelectedListener;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public List<T> getInfo() {
        return info;
    }

    public int getMaxInLine() {
        return maxInLine;
    }

    public CheckBoxItemChange<T> getCheckBoxItemChange() {
        return checkBoxItemChange;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public String getText() {
        return text;
    }

    public int getSpinnerIndex() {
        return spinnerIndex;
    }

    public boolean isCheckedInitial() {
        return checkedInitial;
    }
}

