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
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/** Scene2D overlay shown when the current run is over. */
public class EndScreenOverlay {
    private final Stage stage;
    private final Table root;
    private final Label scoreLabel;

    public EndScreenOverlay(SpriteBatch batch, Skin skin, Runnable restartAction) {
        this.stage = new Stage(new ScreenViewport(), batch);

        root = new Table();
        root.setFillParent(true);
        root.setVisible(false);

        Image dim = new Image(skin.getDrawable("dialogDim"));
        dim.setFillParent(true);
        dim.setTouchable(Touchable.disabled);
        stage.addActor(dim);
        stage.addActor(root);

        Table panel = new Table();
        panel.setBackground(skin.getDrawable("window"));
        panel.pad(0f, 32f, 0f, 32f);

        LabelStyle titleStyle = new LabelStyle(skin.get(LabelStyle.class));
        titleStyle.fontColor = Color.SCARLET;
        Label titleLabel = new Label("GAME OVER", titleStyle);
        titleLabel.setAlignment(Align.center);
        titleLabel.setFontScale(3.8f);

        scoreLabel = new Label("", skin);
        scoreLabel.setAlignment(Align.center);
        scoreLabel.setFontScale(2.6f);

        TextButton restartButton = new TextButton("RESTART", skin);
        restartButton.getLabel().setFontScale(2.6f);
        restartButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                restartAction.run();
            }
        });

        panel.add().height(Value.percentHeight(0.21f, panel)).row();
        panel.add(scoreLabel)
            .expandX()
            .fillX()
            .height(Value.percentHeight(0.24f, panel))
            .row();
        panel.add().height(Value.percentHeight(0.09f, panel)).row();
        panel.add(restartButton)
            .width(Value.percentWidth(0.52f, root))
            .maxWidth(420f)
            .height(Value.percentHeight(0.24f, panel))
            .maxHeight(82f)
            .row();
        panel.add().height(Value.percentHeight(0.22f, panel)).row();

        root.add(titleLabel).expandX().fillX().padBottom(2f).row();
        root.add(panel)
            .width(Value.percentWidth(0.88f, root))
            .maxWidth(680f)
            .height(Value.percentHeight(0.38f, root))
            .maxHeight(300f);
    }

    public void show(int score) {
        scoreLabel.setText("SCORE " + score);
        root.setVisible(true);
    }

    public boolean isVisible() {
        return root.isVisible();
    }

    public Stage getStage() {
        return stage;
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void act(float delta) {
        if (root.isVisible()) {
            stage.act(delta);
        }
    }

    public void draw() {
        if (root.isVisible()) {
            stage.draw();
        }
    }

    public void dispose() {
        stage.dispose();
    }
}
