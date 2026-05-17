package com.WellDive.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/** Scene2D overlay and pause button used while the run is paused. */
public class PauseScreenOverlay {
    private final Stage stage;
    private final Image dim;
    private final Table root;
    private final Table pauseButtonRoot;

    public PauseScreenOverlay(
        SpriteBatch batch,
        Skin skin,
        Runnable pauseAction,
        Runnable backAction,
        Runnable restartAction,
        Runnable menuAction
    ) {
        stage = new Stage(new ScreenViewport(), batch);

        dim = new Image(skin.getDrawable("dialogDim"));
        dim.setFillParent(true);
        dim.setTouchable(Touchable.disabled);
        dim.setVisible(false);
        stage.addActor(dim);

        root = new Table();
        root.setFillParent(true);
        root.setVisible(false);
        stage.addActor(root);

        pauseButtonRoot = new Table();
        pauseButtonRoot.setFillParent(true);
        stage.addActor(pauseButtonRoot);

        TextButton pauseButton = new TextButton("||", skin);
        pauseButton.getLabel().setFontScale(2.3f);
        pauseButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                pauseAction.run();
            }
        });
        pauseButtonRoot.top().left();
        pauseButtonRoot.add(pauseButton)
            .width(Value.percentWidth(0.12f, pauseButtonRoot))
            .maxWidth(100f)
            .height(Value.percentHeight(0.08f, pauseButtonRoot))
            .maxHeight(70f)
            .padTop(Value.percentHeight(0.1f, pauseButtonRoot))
            .padLeft(Value.percentWidth(0.035f, pauseButtonRoot));

        Table panel = new Table();
        panel.setBackground(skin.getDrawable("window"));
        panel.pad(0f, 32f, 0f, 32f);

        LabelStyle titleStyle = new LabelStyle(skin.get(LabelStyle.class));
        titleStyle.fontColor = Color.SCARLET;
        Label titleLabel = new Label("PAUSE", titleStyle);
        titleLabel.setAlignment(Align.center);
        titleLabel.setFontScale(3.8f);

        TextButton backButton = new TextButton("BACK", skin);
        backButton.getLabel().setFontScale(2.6f);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                backAction.run();
            }
        });

        TextButton restartButton = new TextButton("RESTART", skin);
        restartButton.getLabel().setFontScale(2.6f);
        restartButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                restartAction.run();
            }
        });

        TextButton menuButton = new TextButton("MENU", skin);
        menuButton.getLabel().setFontScale(2.6f);
        menuButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                menuAction.run();
            }
        });

        panel.add().height(Value.percentHeight(0.1f, panel)).row();
        panel.add(backButton)
            .width(Value.percentWidth(0.52f, root))
            .maxWidth(420f)
            .height(Value.percentHeight(0.2f, panel))
            .maxHeight(82f)
            .row();
        panel.add().height(Value.percentHeight(0.05f, panel)).row();
        panel.add(restartButton)
            .width(Value.percentWidth(0.52f, root))
            .maxWidth(420f)
            .height(Value.percentHeight(0.2f, panel))
            .maxHeight(82f)
            .row();
        panel.add().height(Value.percentHeight(0.05f, panel)).row();
        panel.add(menuButton)
            .width(Value.percentWidth(0.52f, root))
            .maxWidth(420f)
            .height(Value.percentHeight(0.2f, panel))
            .maxHeight(82f)
            .row();
        panel.add().height(Value.percentHeight(0.2f, panel)).row();

        root.add(titleLabel).expandX().fillX().padBottom(2f).row();
        root.add(panel)
            .width(Value.percentWidth(0.88f, root))
            .maxWidth(680f)
            .height(Value.percentHeight(0.48f, root))
            .maxHeight(380f);
    }

    public void show() {
        dim.setVisible(true);
        root.setVisible(true);
        pauseButtonRoot.setVisible(false);
    }

    public void hide() {
        dim.setVisible(false);
        root.setVisible(false);
        pauseButtonRoot.setVisible(true);
    }

    public boolean isVisible() {
        return root.isVisible();
    }

    public void setPauseButtonVisible(boolean visible) {
        pauseButtonRoot.setVisible(visible && !root.isVisible());
    }

    public Stage getStage() {
        return stage;
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void act(float delta) {
        stage.act(delta);
    }

    public void draw() {
        stage.draw();
    }

    public void dispose() {
        stage.dispose();
    }
}
