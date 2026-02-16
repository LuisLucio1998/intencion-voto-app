package com.dotech.intenciondevoto.components;

@FunctionalInterface
public interface ComponentItemLister<T> {
    void onSelectItem(T t, int i);
}
