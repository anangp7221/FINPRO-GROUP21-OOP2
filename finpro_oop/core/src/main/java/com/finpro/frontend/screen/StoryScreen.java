package com.finpro.frontend.screen;

import com.badlogic.gdx.graphics.Color;
import com.finpro.frontend.Main;
import com.finpro.frontend.command.CommandResult;
import com.finpro.frontend.story.Speaker;
import com.finpro.frontend.story.StoryChoice;
import com.finpro.frontend.story.StoryManager;
import com.finpro.frontend.story.StoryScene;
import com.finpro.frontend.ui.Ui;
import com.finpro.frontend.ui.UiButton;
import com.finpro.frontend.ui.UiLayout;
import com.finpro.frontend.ui.UiLayout.StoryLayout;
import java.util.ArrayList;
import java.util.List;

/** Menampilkan scene cerita dari StoryManager sampai cerita selesai, lalu menjalankan onDone. */
public class StoryScreen extends BaseScreen {
    private static final int MAX_CHOICES = 3;

    private final StoryManager story;
    private final Runnable onDone;
    private final List<UiButton> choiceButtons = new ArrayList<>();
    private final UiButton continueButton;
    private String lastResult = "";
    private StoryScene shownScene;

    public StoryScreen(Main app, Runnable onDone) {
        super(app);
        this.story = session.getStory();
        this.onDone = onDone;
        for (int i = 0; i < MAX_CHOICES; i++) {
            final int index = i;
            choiceButtons.add(add(new UiButton("", UiLayout.BTN_CHOICE, StoryLayout.choiceButton(i), () -> choose(index))));
        }
        continueButton = add(new UiButton("LANJUT", UiLayout.BTN_LARGE, "story_next", StoryLayout.NEXT, onDone));
    }

    private void choose(int index) {
        CommandResult r = story.choose(index);
        if (r.success()) lastResult = r.message();
    }

    @Override
    protected void update(float dt) {
        boolean active = story.hasActiveScene();
        continueButton.visible = !active;
        StoryScene scene = story.getCurrentScene();
        shownScene = scene;
        for (int i = 0; i < choiceButtons.size(); i++) {
            UiButton b = choiceButtons.get(i);
            if (active && i < scene.choices().size()) {
                StoryChoice c = scene.choices().get(i);
                b.visible = true;
                b.setLabel(c.label() + "   " + hint(c));
                b.enabled = story.canChoose(i);
            } else {
                b.visible = false;
            }
        }
    }

    private static String hint(StoryChoice c) {
        List<String> parts = new ArrayList<>();
        if (c.stat() != null && c.statDelta() != 0) {
            parts.add(c.stat() + (c.statDelta() > 0 ? " +" : " ") + c.statDelta());
        }
        if (c.energyDelta() != 0) {
            parts.add("ENERGI " + (c.energyDelta() > 0 ? "+" : "") + c.energyDelta());
        }
        if (c.requiredStat() != null) {
            parts.add("butuh " + c.requiredStat() + " " + c.requiredValue());
        }
        return parts.isEmpty() ? "" : "[" + String.join(", ", parts) + "]";
    }

    @Override
    protected void draw() {
        art.background(ui, "bg_story");
        Speaker speaker = shownScene == null ? Speaker.NARRATOR : shownScene.speaker();

        if (speaker.getImageName() != null) {
            art.image(ui, speaker.getImageName(), StoryLayout.PORTRAIT);
        }
        art.image(ui, StoryLayout.DIALOG_IMG, StoryLayout.DIALOG);
        if (shownScene != null) {
            if (!speaker.getDisplayName().isEmpty()) {
                art.image(ui, StoryLayout.NAMETAG_IMG, StoryLayout.NAMETAG);
                ui.textCentered(ui.font, speaker.getDisplayName(), StoryLayout.NAMETAG.x(),
                        StoryLayout.NAMETAG.y() + StoryLayout.NAMETAG.h() / 2f + ui.capHeight(ui.font) / 2f,
                        StoryLayout.NAMETAG.w(), Ui.GOLD);
            }
            ui.textWrapped(ui.font, story.currentText(), 415, 620, 800, Color.WHITE);
        } else {
            ui.text(ui.font, "Cerita selesai.", 415, 662, Ui.GOLD);
        }
        if (!lastResult.isEmpty()) {
            ui.textWrapped(ui.small, lastResult, 415, 400, 800, Ui.GREEN);
        }
    }
}
