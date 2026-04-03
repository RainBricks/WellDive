package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.game.GameConfig;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;

public class LoginScreen extends BaseScreen {
    private final Stage stage;
    private final Skin skin;
    private TextField useremailField;
    private TextField passwordField;

    private Label statusLabel;

    public LoginScreen(Main game) {
        super(game);

        // Initialize the Stage
        this.stage = new Stage(viewport, game.getBatch());

        AssetManager assetManager = game.getAssets().getAssetManager();
        this.skin = assetManager.get(GameConfig.SKIN_PATH, Skin.class);

        initUI();
    }

    private void initUI() {
        Table table = new Table();
        table.setFillParent(true); // Fill the entire screen

        // Labels setup
        // Title label
        Label titleLabel = new Label("WELL DIVE", skin);
        titleLabel.setFontScale(6f);

        // Normal labels
        Label userLabel = new Label("USER:", skin);
        userLabel.setFontScale(4f);

        Label passLabel = new Label("PASS:", skin);
        passLabel.setFontScale(4f);

        // Status label
        statusLabel = new Label("", skin);
        statusLabel.setColor(Color.RED);
        statusLabel.setFontScale(0.75f);

        // Input fields setup
        // UserEmail field
        useremailField = new TextField("", skin);
        useremailField.setMessageText("USEREMAIL");

        passwordField = new TextField("", skin);
        passwordField.setMessageText("PASSWORD");
        passwordField.setPasswordMode(true);
        passwordField.setPasswordCharacter('*');

        // Status label
        statusLabel = new Label("", skin);
        statusLabel.setColor(Color.RED);

        // Login button setup
        TextButton loginButton = new TextButton("LOGIN", skin);
        loginButton.getLabel().setFontScale(4f);
        loginButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleLogin();
            }
        });

        // Define dynamic padding proportions
        Value padLarge = Value.percentHeight(0.08f, table);  // Large padding
        Value padMedium = Value.percentHeight(0.03f, table); // Medium padding
        Value padSmall = Value.percentHeight(0.015f, table); // Small padding

        // Define uniform control proportions
        Value fieldWidth = Value.percentWidth(0.35f, table); // Input field width at 35%
        Value fieldHeight = Value.percentHeight(0.055f, table); // Height 5.5%

        // Button width at 45%
        Value btnWidth = Value.percentWidth(0.45f, table);
        Value btnHeight = Value.percentHeight(0.07f, table);


        // Add components to the table layout
        // Title
        table.add(titleLabel).padBottom(padLarge).colspan(2).row();

        // Username row
        table.add(userLabel).padRight(10).align(Align.right);
        table.add(useremailField)
            .width(fieldWidth)
            .height(fieldHeight)
            .padBottom(padMedium)
            .row();

        // Password row
        table.add(passLabel).padRight(10).align(Align.right);
        table.add(passwordField)
            .width(fieldWidth)
            .height(fieldHeight)
            .padBottom(padMedium)
            .row();

        // Status text row
        table.add(statusLabel).colspan(2).padBottom(padSmall).row();

        // Login button
        table.add(loginButton)
            .width(btnWidth)
            .height(btnHeight)
            .padTop(padSmall)
            .colspan(2);

        stage.addActor(table);
    }

    private void handleLogin() {
        String user = useremailField.getText();
        String pass = passwordField.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            statusLabel.setText("FIELDS CANNOT BE EMPTY");
            statusLabel.setColor(Color.RED);
            return;
        }

        statusLabel.setText("CONNECTING...");
        statusLabel.setColor(Color.WHITE);

        // TODO: Delegate to your separate Network class here.
        // Example: NetworkManager.authenticateUser(user, pass, new AuthenticationCallback() { ... });
    }

    @Override
    public void show() {
        // Set the input processor so the stage can receive UI events
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        super.beginFrame();

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void hide() {
        // Remove the input processor when navigating away from this screen
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
    }
}
