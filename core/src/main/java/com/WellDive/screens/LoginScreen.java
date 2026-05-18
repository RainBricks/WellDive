package com.WellDive.screens;

import com.WellDive.Main;
import com.WellDive.assets.GameAssets;
import com.WellDive.net.HeartbeatManager;
import com.WellDive.net.NetworkManager;
import com.WellDive.storage.UserDataManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.Scaling;

public class LoginScreen extends BaseScreen {
    private final Stage stage;
    private final Skin skin;
    private TextField useremailField;
    private TextField passwordField;

    private Label statusLabel;
    private CheckBox saveEmailCheck;
    private CheckBox savePassCheck;

    public LoginScreen(Main game) {
        super(game);

        // Initialize the Stage
        this.stage = new Stage(viewport, game.getBatch());
        this.skin = GameAssets.getGameAssets().getUiSkin();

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
        Label useremailLabel = new Label("EMAIL:", skin);
        useremailLabel.setFontScale(4f);

        Label passLabel = new Label(" PASS:", skin);
        passLabel.setFontScale(4f);

        // Status label
        statusLabel = new Label("", skin);
        statusLabel.setColor(Color.RED);
        statusLabel.setFontScale(2f);

        // Input fields setup
        // UserEmail field
        useremailField = new TextField("", skin);
        useremailField.setMessageText("USEREMAIL");

        passwordField = new TextField("", skin);
        passwordField.setMessageText("PASSWORD");
        passwordField.setPasswordMode(true);
        passwordField.setPasswordCharacter('*');

        useremailField.addListener(new ClickListener(){
           @Override
           public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
               passwordField.setText("");
           }
        });

        passwordField.addListener(new ClickListener(){
           @Override
           public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
               passwordField.setText("");
           }
        });

        // Login button setup
        TextButton loginButton = new TextButton("LOGIN", skin);
        loginButton.getLabel().setFontScale(4f);
        loginButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleLogin();
            }
        });

        // Register button setup
        TextButton registerButton = new TextButton("REGISTER", skin);
        registerButton.getLabel().setFontScale(4f);
        registerButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleRegister();
            }
        });

        // CheckBox setup
        saveEmailCheck = new CheckBox(" SAVE EMAIL", skin);
        savePassCheck = new CheckBox(" SAVE PASS", skin);

        saveEmailCheck.getLabel().setFontScale(3f);
        savePassCheck.getLabel().setFontScale(3f);

        saveEmailCheck.getImageCell().size(60, 60).padRight(10);
        savePassCheck.getImageCell().size(60, 60).padRight(10);

        saveEmailCheck.getImage().setScaling(Scaling.fit);
        savePassCheck.getImage().setScaling(Scaling.fit);

        saveEmailCheck.setChecked(UserDataManager.getUserDataManager().isSaveUser());
        savePassCheck.setChecked(UserDataManager.getUserDataManager().isSavePass());

        // If Email and password is saved, fill it
        if (saveEmailCheck.isChecked()) {
            useremailField.setText(UserDataManager.getUserDataManager().getEmail());
        }
        if (savePassCheck.isChecked()) {
            passwordField.setText(UserDataManager.getUserDataManager().getPassword());
        }

        Value padLarge = Value.percentHeight(0.08f, table);  // Large padding
        Value padSmall = Value.percentHeight(0.015f, table); // Small padding


        Value fieldWidth = Value.percentWidth(0.60f, table);
        Value fieldHeight = Value.percentHeight(0.06f, table);
        Value rowSpacing = Value.percentHeight(0.04f, table);

        // Button width at 45%
        Value btnWidth = Value.percentWidth(0.45f, table);
        Value btnHeight = Value.percentHeight(0.07f, table);


        // Add components to the table layout
        // Title
        table.add(titleLabel).padBottom(padLarge).colspan(2).row();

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

        // Status text row: Centered across both columns
        table.add(statusLabel).colspan(2).padBottom(padSmall).row();

        // Checkbox row
        table.add(saveEmailCheck).colspan(2).padBottom(padSmall).padLeft(45).row();
        table.add(savePassCheck).colspan(2).padBottom(padSmall).row();

        // Login button
        table.add(loginButton)
            .width(btnWidth)
            .height(btnHeight)
            .padTop(padSmall)
            .colspan(2)
            .row();

        // Register button
        table.add(registerButton)
            .width(btnWidth)
            .height(btnHeight)
            .padTop(padSmall)
            .colspan(2)
            .row();

        stage.addActor(table);
    }

    private void handleLogin() {
        String email = useremailField.getText();
        String pass = passwordField.getText();

        if (email.isEmpty() || pass.isEmpty()) {
            statusLabel.setText("FIELDS CANNOT BE EMPTY");
            statusLabel.setColor(Color.RED);
            return;
        }

        statusLabel.setText("CONNECTING...");
        statusLabel.setColor(Color.WHITE);

        NetworkManager.login(email, pass, new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    if (response != null && !response.isEmpty()) {
                        JsonReader reader = new JsonReader();
                        JsonValue root = reader.parse(response);

                        JsonValue data = root.get(0);

                            String status = data.getString("status");
                            String userName = data.getString("username");
                            String avatarName = email.replaceAll("[^a-zA-Z0-9]", "_") + ".jpg";

                            switch (status)
                            {
                                case "success":
                                    Gdx.app.log("Login", "Authentication successful for user: " + userName);
                                    // Save info
                                    UserDataManager.getUserDataManager().saveLoginInfo(userName, email, pass, avatarName, saveEmailCheck.isChecked(), savePassCheck.isChecked());
                                    // Start auto heartbeat
                                    HeartbeatManager.getHeartbeatManager().start(email);
                                    // Download avatar
                                    statusLabel.setText("DOWNLOADING USER INFO...");
                                    statusLabel.setColor(Color.WHITE);
                                    NetworkManager.downloadAvatar(avatarName, new NetworkManager.NetworkCallback() {
                                        @Override
                                        public void onSuccess(String avatarPath) {
                                            Gdx.app.log("Login", "Avatar successfully saved to:" + avatarPath);
                                            // Go to Menu
                                            game.setScreen(new MenuScreen(game));
                                            dispose();
                                        }
                                        @Override
                                        public void onFailure(String errorMessage) {
                                            Gdx.app.error("Login", "Avatar failed: " + errorMessage + ", but proceeding to menu.");
                                            // Still go to Menu
                                            game.setScreen(new MenuScreen(game));
                                            dispose();
                                        }
                                    });
                                    break;
                                case "loggedin":
                                    statusLabel.setText("ALREADY LOGGED IN!");
                                    statusLabel.setColor(Color.RED);
                                    break;
                                case "failed":
                                    statusLabel.setText("INVALID EMAIL\n OR PASSWORD");
                                    statusLabel.setColor(Color.RED);
                                    break;
                                default:
                                    statusLabel.setText("UNKNOWN ERROR");
                                    statusLabel.setColor(Color.RED);
                            }

                    } else {
                        // Null response
                        Gdx.app.error("Login", "Null response from server");
                        statusLabel.setText("SERVER ERROR: NULL RESPONSE");
                        statusLabel.setColor(Color.RED);
                    }
                } catch (Exception e) {
                    // Handle cases where the server sends invalid JSON
                    Gdx.app.error("Login", "Error parsing server response: " + response, e);
                    statusLabel.setText("SERVER ERROR: INVALID DATA");
                    statusLabel.setColor(Color.RED);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                statusLabel.setText("NETWORK ERROR");
                statusLabel.setColor(Color.RED);
            }
        });
    }

    private void handleRegister() {
        game.setScreen(new RegisterScreen(game));
    }

    @Override
    public void show() {

        // Catch back button
        Gdx.input.setCatchKey(Input.Keys.BACK, true);

        InputMultiplexer inputMultiplexer = new InputMultiplexer();

        // Process back button, this must be added before stage to get a higher priority
        inputMultiplexer.addProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    Gdx.app.log("Input", "Quit Game");
                    Gdx.app.exit();
                    return true;
                }
                return false;
            }
        });

        // Add stage so the stage can receive UI events
        inputMultiplexer.addProcessor(stage);

        Gdx.input.setInputProcessor(inputMultiplexer);
    }

    @Override
    public void updateAndDraw(float delta) {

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
    }
}
