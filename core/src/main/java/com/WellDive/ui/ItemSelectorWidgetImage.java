package com.WellDive.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;

import java.util.function.Consumer;

public class ItemSelectorWidgetImage<T> extends Table {
    private final ItemSelectorImageOption<T>[] options;
    private final Consumer<T> onSelected;
    private int selectedIndex = 0;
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

        Label titleLabel = new Label(title, skin);
        titleLabel.setAlignment(Align.center);
        titleLabel.setFontScale(2.4f);

        TextButton leftButton = new TextButton("<", skin);
        TextButton rightButton = new TextButton(">", skin);

        leftButton.getLabel().setFontScale(3.2f);
        rightButton.getLabel().setFontScale(3.2f);

        selectedImage = new Image();
        selectedImage.setScaling(Scaling.fit);
        selectedLabel = new Label("", skin);
        selectedLabel.setAlignment(Align.center);
        selectedLabel.setFontScale(2f);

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

        defaults().pad(24);

        add(titleLabel).colspan(3).center().row();

        add(leftButton).size(120, 120).padRight(300);

        Table centerTable = new Table();
        centerTable.add(selectedImage).size(180, 180).center().row();
        centerTable.add(selectedLabel).padTop(24).center();

        add(centerTable).width(128).center();
        add(rightButton).size(120, 120).padLeft(300).row();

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
