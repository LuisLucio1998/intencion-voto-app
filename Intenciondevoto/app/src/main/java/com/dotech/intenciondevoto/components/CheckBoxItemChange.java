package com.dotech.intenciondevoto.components;

@FunctionalInterface
public interface CheckBoxItemChange<T> {
    void onCheckBoxCheck(T t, String tag, int i,boolean checked);
}
