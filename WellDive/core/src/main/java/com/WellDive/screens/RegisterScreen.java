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
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.Timer;

public class RegisterScreen extends BaseScreen{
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
        statusLabel.setFontScale(0.75f);

        // Input fields setup
        usernameField = new TextField("", skin);
        usernameField.setMessageText("USERNAME");

        useremailField = new TextField("", skin);
        useremailField.setMessageText("USEREMAIL");

        passwordField = new TextField("", skin);
        passwordField.setMessageText("PASSWORD");
        passwordField.setPasswordMode(true);
        passwordField.setPasswordCharacter('*');

        passwordRepeatField = new TextField("", skin);
        passwordRepeatField.setMessageText("REPEAT");
        passwordRepeatField.setPasswordMode(true);
        passwordRepeatField.setPasswordCharacter('*');

        // Status label
        statusLabel = new Label("", skin);
        statusLabel.setColor(Color.RED);


        // Register button setup
        TextButton registerButton = new TextButton("REGISTER", skin);
        registerButton.getLabel().setFontScale(4f);
        registerButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleRegister();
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

        table.add(usernameLabel).padRight(10).align(Align.right);
        table.add(usernameField)
            .width(fieldWidth)
            .height(fieldHeight)
            .padBottom(padMedium)
            .row();

        table.add(useremailLabel).padRight(10).align(Align.right);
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

        table.add(passRepeatLabel).padRight(10).align(Align.right);
        table.add(passwordRepeatField)
            .width(fieldWidth)
            .height(fieldHeight)
            .padBottom(padMedium)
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
                        // If email already exists, webApi will return an error message rather than JSON Array, so an Exception will be thrown when trying to decode the response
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
                    statusLabel.setText("REGISTER FAILED: ACCOUNT ALREADY EXIST");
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
        Gdx.input.setInputProcessor(null);
        stage.dispose();
        skin.dispose();
    }
}
