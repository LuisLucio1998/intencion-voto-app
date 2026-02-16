package com.dotech.intenciondevoto.recyclerviews;

@FunctionalInterface
public interface AccionClickListener<T> {
    void onClickAction(T menu);
}
