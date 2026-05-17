package com.WellDive.ui;

import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

public class ItemSelectorImageOption<T> {
    public final T value;
    public final String label;
    public final Drawable drawable;

    public ItemSelectorImageOption(T value, String label, Drawable drawable) {
        this.value = value;
        this.label = label;
        this.drawable = drawable;
    }
}
