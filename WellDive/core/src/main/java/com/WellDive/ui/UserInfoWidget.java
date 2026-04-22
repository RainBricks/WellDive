package com.WellDive.ui;

import com.WellDive.util.Constants;
import com.WellDive.storage.UserDataManager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Scaling;

/**
 * A component to show username and avatar
 */
public class UserInfoWidget extends Table implements Disposable {

    private Texture avatarTexture;
    private final Image avatarImage;

    public UserInfoWidget(Skin skin) {
        this.align(Align.left);

        // Get data
        String username = UserDataManager.getUserName();
        // If no username, show a guest(Normally this should not happen!)
        if (username == null || username.isEmpty()) {
            username = "Guest";
        }

        loadAvatarTexture();

        // Create components
        avatarImage = new Image(new TextureRegionDrawable(new TextureRegion(avatarTexture)));
        avatarImage.setScaling(Scaling.fit);

        Label nameLabel = new Label(username, skin);
        nameLabel.setFontScale(4f);

        // Layout variables
        Value avatarSize = Value.percentHeight(1.0f, this);

        Value spacing = Value.percentWidth(0.05f, this);

        this.add(avatarImage).width(avatarSize).height(avatarSize).padRight(spacing);
        this.add(nameLabel);
    }

    // Update avatar if user changed avatar
    public void updateAvatar() {

        Gdx.app.log("UserInfoWidget", "Start update avatar");
        // Dispose old avatar
        if (this.avatarTexture != null) {
            this.avatarTexture.dispose();
        }

        // Load new one
        loadAvatarTexture();

        // Replace image
        this.avatarImage.setDrawable(new TextureRegionDrawable(new TextureRegion(avatarTexture)));
    }


    private void loadAvatarTexture(){
        String avatarName = UserDataManager.getAvatarName();

        if (avatarName != null && !avatarName.isEmpty()) {
            FileHandle avatarFile = Gdx.files.local(Constants.LOCAL_AVATAR_PATH + "/" + avatarName);

            if (avatarFile.exists()) {
                try {
                    // Try to read local file
                    avatarTexture = new Texture(avatarFile);
                } catch (Exception e) {
                    // If image is broken
                    Gdx.app.error("UserInfoWidget", "Local avatar is broken, using default avatar");

                    // Delete this broken image
                    avatarFile.delete();

                    createDefaultAvatar();
                }
            } else {
                createDefaultAvatar();
            }
        } else {
            createDefaultAvatar();
        }
    }

    // Generate a default avatar
    private void createDefaultAvatar() {
        Pixmap pixmap = new Pixmap(80, 80, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.LIGHT_GRAY);
        pixmap.fill();
        avatarTexture = new Texture(pixmap);
        pixmap.dispose();
    }


    @Override
    public void dispose() {
        if (avatarTexture != null) {
            avatarTexture.dispose();
        }
    }
}
