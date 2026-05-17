package com.WellDive.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;

import java.util.function.Consumer;

public class ItemSelectorWidgetImage<T> extends Table {
    private final ItemSelectorImageOption<T>[] options;
    private final Consumer<T> onSelected;

    private int selectedIndex = 0;

    private final Label titleLabel;
    private final TextButton leftButton;
    private final TextButton rightButton;
    private final Image selectedImage;
    private final Label selectedLabel;

    public ItemSelectorWidgetImage(
        String title,
        ItemSelectorImageOption<T>[] options,
        Skin skin,
        Consumer<T> onSelected
    ) {
        this.options = options;
        this.onSelected = onSelected;

        titleLabel = new Label(title, skin);
        titleLabel.setAlignment(Align.center);
        titleLabel.setFontScale(2f);

        leftButton = new TextButton("<", skin);
        rightButton = new TextButton(">", skin);

        leftButton.getLabel().setFontScale(2f);
        rightButton.getLabel().setFontScale(2f);

        selectedImage = new Image();
        selectedLabel = new Label("", skin);
        selectedLabel.setAlignment(Align.center);
        selectedLabel.setFontScale(1.5f);

        leftButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                selectedIndex = (selectedIndex - 1 + options.length) % options.length;
                refresh();
            }
        });

        rightButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                selectedIndex = (selectedIndex + 1) % options.length;
                refresh();
            }
        });

        defaults().pad(6);

        add(titleLabel).colspan(3).center().row();

        add(leftButton).size(70, 70);

        Table centerTable = new Table();
        centerTable.add(selectedImage).size(128, 128).row();
        centerTable.add(selectedLabel).padTop(6);

        add(centerTable).expandX().center();
        add(rightButton).size(70, 70).row();

        refresh();
    }

    private void refresh() {
        ItemSelectorImageOption<T> current = options[selectedIndex];
        selectedImage.setDrawable(current.drawable);
        selectedLabel.setText(current.label);

        if (onSelected != null) {
            onSelected.accept(current.value);
        }
    }
}
