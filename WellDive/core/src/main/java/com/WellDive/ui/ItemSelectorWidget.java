package com.WellDive.ui;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;

/**
 * Selector to select map/character
 */
public class ItemSelectorWidget extends Table {

    private final String[] items;
    private int currentIndex = 0;
    private final Label itemLabel;

    // Inform MenuScreen when player switched selection
    public interface SelectionListener {
        void onSelectionChanged(String selectedItem);
    }
    private final SelectionListener listener;

    public ItemSelectorWidget(String title, String[] items, Skin skin, SelectionListener listener) {
        this.items = items;
        this.listener = listener;

        // Title
        Label titleLabel = new Label(title, skin);
        titleLabel.setFontScale(2.5f);
        titleLabel.setAlignment(Align.center);

        // Arrow
        TextButton leftBtn = new TextButton("<", skin);
        TextButton rightBtn = new TextButton(">", skin);
        leftBtn.getLabel().setFontScale(3f);
        rightBtn.getLabel().setFontScale(3f);

        // Current selection
        itemLabel = new Label(items[0], skin);
        itemLabel.setFontScale(3f);
        itemLabel.setAlignment(Align.center);

        // Tap arrow
        leftBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) { selectPrevious(); }
        });
        rightBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) { selectNext(); }
        });

        // Swipe left and right
        this.addListener(new ActorGestureListener() {
            @Override
            public void fling(InputEvent event, float velocityX, float velocityY, int button) {
                if (Math.abs(velocityX) > Math.abs(velocityY)) {
                    if (velocityX > 0) {
                        selectPrevious(); // Right
                    } else {
                        selectNext(); // Left
                    }
                }
            }
        });

        // Layout variables
        Value titlePadBottom = Value.percentHeight(0.15f, this);

        Value arrowWidth = Value.percentWidth(0.15f, this);
        Value arrowHeight = Value.percentHeight(0.80f, this);

        Value arrowPad = Value.percentWidth(0.03f, this);

        Value labelWidth = Value.percentWidth(0.60f, this);
        Value labelHeight = Value.percentHeight(0.80f, this);

        // Add components
        this.add(titleLabel).colspan(3).padBottom(titlePadBottom).row();

        this.add(leftBtn).width(arrowWidth).height(arrowHeight).padRight(arrowPad);
        this.add(itemLabel).width(labelWidth).height(labelHeight);
        this.add(rightBtn).width(arrowWidth).height(arrowHeight).padLeft(arrowPad);

        updateUI();
    }

    // Selections are in a loop
    private void selectNext() {
        currentIndex = (currentIndex + 1) % items.length;
        updateUI();
    }

    private void selectPrevious() {
        currentIndex = (currentIndex - 1 + items.length) % items.length;
        updateUI();
    }

    private void updateUI() {
        itemLabel.setText(items[currentIndex]);
        if (listener != null) {
            listener.onSelectionChanged(items[currentIndex]);
        }
    }
}
