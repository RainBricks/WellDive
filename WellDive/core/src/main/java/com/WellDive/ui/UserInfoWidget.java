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
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Scaling;

/**
 * A component to show username and avatar
 */
public class UserInfoWidget extends Table implements Disposable {

    private Texture avatarTexture;

    public UserInfoWidget(Skin skin) {
        this.align(Align.left);

        // Get data
        String username = UserDataManager.getUserName();
        // If no username, show a guest(Normally this should not happen!)
        if (username == null || username.isEmpty()) {
            username = "Guest";
        }

        String avatarName = UserDataManager.getAvatarName();

        // Load avatar
        if (avatarName != null && !avatarName.isEmpty()) {
            FileHandle avatarFile = Gdx.files.local(Constants.LOCAL_AVATAR_PATH + "/" + avatarName);

            if (avatarFile.exists()) {
                try {
                    // Try to read local file
                    avatarTexture = new Texture(avatarFile);
                } catch (Exception e) {
                    // If image is broken
                    Gdx.app.error("UserInfoWidget", "Local avatar is broken, using default avatar: " + avatarName);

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

        // Create and add components
        Image avatarImage = new Image(new TextureRegionDrawable(new TextureRegion(avatarTexture)));
        avatarImage.setScaling(Scaling.fit);

        Label nameLabel = new Label(username, skin);
        nameLabel.setFontScale(3f);

        this.add(avatarImage).size(80, 80).padRight(20);
        this.add(nameLabel);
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
