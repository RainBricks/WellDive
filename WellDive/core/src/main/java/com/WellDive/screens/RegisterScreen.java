package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.net.NetworkManager;
import com.WellDive.util.Constants;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.Timer;

public class RegisterScreen extends BaseScreen {
    private final Stage stage;
    private final Skin skin;
    private TextField usernameField;
    private TextField useremailField;
    private TextField passwordField;
    private TextField passwordRepeatField;

    private Label statusLabel;

    public RegisterScreen(Main game) {
        super(game);

        // Initialize the Stage
        this.stage = new Stage(viewport, game.getBatch());

        AssetManager assetManager = game.getAssets().getAssetManager();
        this.skin = assetManager.get(Constants.LOGIN_UI_SKIN_PATH, Skin.class);

        // Scale TextFields Font
        TextField.TextFieldStyle textFieldStyle = skin.get(TextField.TextFieldStyle.class);
        textFieldStyle.font.getData().setScale(3f);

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
        Label usernameLabel = new Label(" NAME:", skin);
        usernameLabel.setFontScale(4f);

        Label useremailLabel = new Label("EMAIL:", skin);
        useremailLabel.setFontScale(4f);

        Label passLabel = new Label(" PASS:", skin);
        passLabel.setFontScale(4f);

        Label passRepeatLabel = new Label(" REPEAT:", skin);
        passRepeatLabel.setFontScale(4f);

        // Status label
        statusLabel = new Label("", skin);
        statusLabel.setColor(Color.RED);
        statusLabel.setFontScale(2f);

        // 局部复制样式，避免影响全局 Skin 或其他界面的 TextField
        TextField.TextFieldStyle customFieldStyle = new TextField.TextFieldStyle(skin.get(TextField.TextFieldStyle.class));
        customFieldStyle.font.getData().setScale(3f);

        // Input fields setup
        usernameField = new TextField("", customFieldStyle);
        usernameField.setMessageText("USERNAME");

        useremailField = new TextField("", customFieldStyle);
        useremailField.setMessageText("USEREMAIL");

        passwordField = new TextField("", customFieldStyle);
        passwordField.setMessageText("PASSWORD");
        passwordField.setPasswordMode(true);
        passwordField.setPasswordCharacter('*');

        passwordRepeatField = new TextField("", customFieldStyle);
        passwordRepeatField.setMessageText("REPEAT");
        passwordRepeatField.setPasswordMode(true);
        passwordRepeatField.setPasswordCharacter('*');

        // Register button setup
        TextButton registerButton = new TextButton("REGISTER", skin);
        registerButton.getLabel().setFontScale(4f);
        registerButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleRegister();
            }
        });

        // Layout variables (Synced with LoginScreen)
        Value padLarge = Value.percentHeight(0.08f, table);
        Value padSmall = Value.percentHeight(0.015f, table);

        Value fieldWidth = Value.percentWidth(0.60f, table);
        Value fieldHeight = Value.percentHeight(0.06f, table);
        Value rowSpacing = Value.percentHeight(0.04f, table);

        Value btnWidth = Value.percentWidth(0.45f, table);
        Value btnHeight = Value.percentHeight(0.07f, table);


        // Add components to the table layout
        // Title
        table.add(titleLabel).padBottom(padLarge).colspan(2).row();

        // Username row
        table.add(usernameLabel)
            .right()
            .padRight(15)
            .padBottom(rowSpacing);
        table.add(usernameField)
            .width(fieldWidth)
            .height(fieldHeight)
            .left()
            .padBottom(rowSpacing)
            .row();

        // UserEmail row
        table.add(useremailLabel)
            .right()
            .padRight(15)
            .padBottom(rowSpacing);
        table.add(useremailField)
            .width(fieldWidth)
            .height(fieldHeight)
            .left()
            .padBottom(rowSpacing)
            .row();

        // Password row
        table.add(passLabel)
            .right()
            .padRight(15)
            .padBottom(rowSpacing);
        table.add(passwordField)
            .width(fieldWidth)
            .height(fieldHeight)
            .left()
            .padBottom(rowSpacing)
            .row();

        // Password Repeat row
        table.add(passRepeatLabel)
            .right()
            .padRight(15)
            .padBottom(rowSpacing);
        table.add(passwordRepeatField)
            .width(fieldWidth)
            .height(fieldHeight)
            .left()
            .padBottom(rowSpacing)
            .row();

        // Status text row
        table.add(statusLabel).colspan(2).padBottom(padSmall).row();

        // Register button
        table.add(registerButton)
            .width(btnWidth)
            .height(btnHeight)
            .padTop(padSmall)
            .colspan(2)
            .row();

        stage.addActor(table);
    }

    private void handleRegister() {
        String user = usernameField.getText().trim();
        String email = useremailField.getText().trim();
        String pass = passwordField.getText().trim();
        String passRepeat = passwordRepeatField.getText().trim();

        if(!pass.equals(passRepeat)) {
            statusLabel.setText("INPUT SAME PASSWORD");
            statusLabel.setColor(Color.RED);
            return;
        }

        if (user.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            statusLabel.setText("ALL FIELDS ARE REQUIRED");
            statusLabel.setColor(Color.RED);
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            statusLabel.setText("INVALID EMAIL FORMAT");
            statusLabel.setColor(Color.RED);
            return;
        }

        statusLabel.setText("CREATING ACCOUNT...");
        statusLabel.setColor(Color.WHITE);

        NetworkManager.register(user, email, pass, new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    if (response != null && !response.isEmpty()) {
                        JsonReader reader = new JsonReader();
                        reader.parse(response);

                        statusLabel.setText("SUCCESS! PLEASE LOGIN.");
                        statusLabel.setColor(Color.GREEN);

                        Timer.schedule(new Timer.Task() {
                            @Override public void run() { game.setScreen(new LoginScreen(game)); }
                        }, 1.0f);

                    } else {
                        // Server Error
                        statusLabel.setText("SERVER ERROR: TRY AGAIN LATER");
                        statusLabel.setColor(Color.RED);
                    }
                } catch (Exception e) {
                    // Register failed
                    Gdx.app.error("Register", "JSON Error: " + response);
                    statusLabel.setText("ACCOUNT ALREADY EXIST");
                    statusLabel.setColor(Color.RED);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                statusLabel.setText("NETWORK ERROR: " + errorMessage.toUpperCase());
                statusLabel.setColor(Color.RED);
            }
        });
    }

    @Override
    public void show() {
        // Catch back button
        Gdx.input.setCatchKey(Input.Keys.BACK, true);

        InputMultiplexer inputMultiplexer = new InputMultiplexer();

        // Add stage so the stage can receive UI events
        inputMultiplexer.addProcessor(stage);

        // Process back button
        inputMultiplexer.addProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    game.setScreen(new LoginScreen(game));
                    return true;
                }
                return false;
            }
        });

        Gdx.input.setInputProcessor(inputMultiplexer);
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
