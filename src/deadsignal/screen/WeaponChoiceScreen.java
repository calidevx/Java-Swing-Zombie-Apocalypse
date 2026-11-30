package deadsignal.screen;

import deadsignal.core.Const;
import deadsignal.core.Input;
import deadsignal.core.Util;
import deadsignal.game.Game;
import deadsignal.gfx.Fonts;
import deadsignal.progress.PlayerProfile;
import deadsignal.story.WeaponReward;
import deadsignal.ui.MenuList;
import deadsignal.weapon.Armory;
import deadsignal.weapon.Weapon;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;

/**
 * Shown after every cleared stage: the player picks ONE new weapon from the armory.
 * Works with any {@link Weapon} subclass through its abstract API (name, model, ratings, description).
 */
public final class WeaponChoiceScreen extends Screen {
    private static final String[] RATING_NAMES = {"DAMAGE", "FIRE RATE", "RANGE", "AMMO"};
    private final List<Weapon> choices;
    private int selected, lastMx = -1, lastMy = -1;
    private float time, chosenTimer = -1;
    private Weapon chosen;

    public WeaponChoiceScreen(Game game) {
        super(game);
        choices = choicesFor(game.getProfile());
    }

    /** Every armory weapon the player does not own yet. */
    public static List<Weapon> choicesFor(PlayerProfile p) {
        List<Weapon> list = new ArrayList<>();
        for (Weapon w : Armory.allChoices()) if (!p.ownsWeapon(w.getSlot())) list.add(w);
        return list;
    }

    public List<Weapon> getChoices() { return java.util.Collections.unmodifiableList(choices); }

    private Rectangle bounds(int i) {
        int n = choices.size(), perRow = Math.min(4, n), row = i / 4, inRow = row == 0 ? perRow : n - 4;
        int cw = 212, ch = 232, gap = 14, total = inRow * cw + (inRow - 1) * gap;
        return new Rectangle(Const.WIDTH / 2 - total / 2 + (i % 4) * (cw + gap), 112 + row * (ch + 12), cw, ch);
    }

    @Override
    public void update(float dt) {
        time += dt;
        game.getBackdrop().update(dt);
        if (chosenTimer >= 0) { chosenTimer -= dt; if (chosenTimer < 0) game.afterWeaponChoice(); return; }
        Input in = game.getInput();
        int n = choices.size();
        boolean moved = in.getMouseX() != lastMx || in.getMouseY() != lastMy;
        lastMx = in.getMouseX(); lastMy = in.getMouseY();
        for (int i = 0; i < n; i++) {
            if (moved && bounds(i).contains(lastMx, lastMy)) selected = i;
            if (in.leftClickedIn(bounds(i))) { choose(i); return; }
        }
        if (in.wasPressed(KeyEvent.VK_LEFT, KeyEvent.VK_A)) selected = (selected + n - 1) % n;
        if (in.wasPressed(KeyEvent.VK_RIGHT, KeyEvent.VK_D)) selected = (selected + 1) % n;
        if (in.wasPressed(KeyEvent.VK_UP, KeyEvent.VK_W, KeyEvent.VK_DOWN, KeyEvent.VK_S) && n > 4) selected = selected >= 4 ? selected - 4 : Math.min(n - 1, selected + 4);
        for (int k = 0; k < n && k < 9; k++) if (in.wasPressed(KeyEvent.VK_1 + k)) { choose(k); return; }
        if (in.wasPressed(KeyEvent.VK_ENTER, KeyEvent.VK_SPACE)) choose(selected);
    }

    /** Takes weapon {@code index}. Public so the automated test can pick one. */
    public void choose(int index) {
        if (chosen != null || index < 0 || index >= choices.size()) return;
        chosen = choices.get(index);
        selected = index;
        new WeaponReward(chosen::copy, chosen.getName()).grantTo(game.getProfile());
        game.getAudio().play("buy");
        game.getAudio().play("reload", 1f, 0.8f);
        chosenTimer = 1.1f;
    }

    @Override
    public void render(Graphics2D g) {
        game.getBackdrop().render(g);
        int W = Const.WIDTH;
        g.setColor(new Color(0, 0, 0, 205)); g.fillRect(0, 0, W, Const.HEIGHT);
        g.setFont(Fonts.XL); Util.ctext(g, "ARMORY  -  CHOOSE YOUR WEAPON", W / 2, 50, new Color(255, 200, 90));
        g.setFont(Fonts.MEDIUM);
        Util.ctext(g, chosen == null ? "Stage cleared! Pick ONE weapon to keep for the rest of the campaign." : chosen.getName() + " ADDED TO SLOT " + (chosen.getSlot() + 1),
                W / 2, 80, chosen == null ? new Color(210, 210, 210) : new Color(140, 255, 160));
        for (int i = 0; i < choices.size(); i++) drawCard(g, choices.get(i), bounds(i), i);
        g.setFont(Fonts.SMALL);
        Util.ctext(g, "Click a card or press its number  -  the rest stay in the armory for later stages", W / 2, Const.HEIGHT - 14, new Color(160, 160, 160));
        MenuList.drawPointer(g, game.getInput());
    }

    private void drawCard(Graphics2D g, Weapon w, Rectangle r, int i) {
        boolean sel = i == selected, picked = w == chosen, dim = chosen != null && !picked;
        float pulse = picked ? 0.5f + 0.5f * (float) Math.sin(time * 14) : 0;
        g.setColor(picked ? new Color(30, 70, 34, 240) : sel ? new Color(60, 30, 20, 240) : new Color(18, 18, 22, 230));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 14, 14);
        Color tagColor = "LEGENDARY".equals(w.getTag()) ? new Color(90, 200, 255) : new Color(255, 170, 90);
        g.setColor(picked ? new Color(140, 255, 160, 160 + (int) (95 * pulse)) : sel ? new Color(255, 150, 90) : new Color(80, 80, 88));
        g.setStroke(new BasicStroke(sel || picked ? 2.5f : 1.5f)); g.drawRoundRect(r.x, r.y, r.width, r.height, 14, 14);
        g.setFont(new Font("SansSerif", Font.BOLD, 11)); Util.text(g, "[" + (i + 1) + "]", r.x + 10, r.y + 18, new Color(150, 150, 150));
        Util.text(g, "SLOT " + (w.getSlot() + 1), r.x + r.width - 52, r.y + 18, new Color(150, 150, 150));
        // weapon model, big
        g.setColor(new Color(40, 40, 48)); g.fillRoundRect(r.x + 14, r.y + 25, r.width - 28, 68, 10, 10);
        AffineTransform at = g.getTransform();
        if (sel && chosen == null) g.rotate(Math.sin(time * 3) * 0.04, r.x + r.width / 2.0, r.y + 59);
        w.drawIcon(g, r.x + r.width / 2.0, r.y + 59, 140);
        g.setTransform(at);
        g.setFont(Fonts.MEDIUM); Util.ctext(g, w.getName(), r.x + r.width / 2, r.y + 110, Color.WHITE);
        g.setFont(Fonts.TINY); Util.ctext(g, w.getTag(), r.x + r.width / 2, r.y + 125, tagColor);
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        List<String> lines = Util.wrap(g.getFontMetrics(), w.getDescription(), r.width - 24);
        for (int k = 0; k < lines.size() && k < 3; k++) Util.ctext(g, lines.get(k), r.x + r.width / 2, r.y + 142 + k * 13, new Color(200, 200, 200));
        int[] ratings = w.getRatings();
        for (int k = 0; k < RATING_NAMES.length; k++) {
            int by = r.y + 184 + k * 11;
            g.setFont(Fonts.TINY); Util.text(g, RATING_NAMES[k], r.x + 14, by + 7, new Color(160, 160, 170));
            for (int p = 0; p < 5; p++) {
                g.setColor(p < ratings[k] ? tagColor : new Color(60, 60, 66));
                g.fillRoundRect(r.x + 86 + p * 22, by, 18, 7, 3, 3);
            }
        }
        if (dim) { g.setColor(new Color(0, 0, 0, 150)); g.fillRoundRect(r.x, r.y, r.width, r.height, 14, 14); }
    }
}
