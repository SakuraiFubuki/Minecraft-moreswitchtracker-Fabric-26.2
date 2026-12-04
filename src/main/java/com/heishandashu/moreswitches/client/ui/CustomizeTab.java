package com.heishandashu.moreswitches.client.ui;

import com.heishandashu.moreswitches.client.outline.HighContrastOutline;
import com.heishandashu.moreswitches.config.ModSettings;
import com.heishandashu.moreswitches.config.OutlineColorStyle;
import com.heishandashu.moreswitches.i18n.ModLang;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

final class CustomizeTab implements SettingsTab {
    private static final int PADDING_X = 24;
    private static final int ROW_HEIGHT = 26;
    private static final int BOX_PADDING_Y = 5;
    private static final int BOX_PADDING_X = 8;
    private static final int LABEL_GAP = 12;
    private static final int TOGGLE_WIDTH = 44;
    private static final int TOGGLE_HEIGHT = 18;
    private static final int SWATCH_WIDTH = 26;
    private static final int SWATCH_HEIGHT = 18;
    private static final int SWATCH_GAP = 4;
    private static final int TEXT_PRIMARY = -1;
    private static final int TEXT_DIVIDER = 822083583;
    private static final int BOX_BACKGROUND = 318767103;
    private static final String[] ROW_LABEL_KEYS = new String[]{
        "moreswitchtracker.customize.high_contrast", "moreswitchtracker.customize.color", "moreswitchtracker.customize.attack_range"
    };
    private static final int ROW_HIGHLIGHT = 0;
    private static final int ROW_COLOR = 1;
    private static final int ROW_ATTACK_RANGE = 2;
    private static final OutlineColorStyle[] COLORS = new OutlineColorStyle[]{
        OutlineColorStyle.VANILLA, OutlineColorStyle.LIME, OutlineColorStyle.ORANGE, OutlineColorStyle.PURPLE
    };
    private SettingsScreen host;
    private final List<ColorOptionButton> colorButtons = new ArrayList<>();
    private int boxTop;
    private int boxBottom;
    private int boxLeft;
    private int boxRight;

    @Override
    public String titleKey() {
        return "moreswitchtracker.tab.customize";
    }

    @Override
    public String hintKey() {
        return "moreswitchtracker.hint.customize";
    }

    @Override
    public void init(SettingsScreen host) {
        this.host = host;
        this.boxLeft = 24;
        this.boxRight = host.guiWidth() - 24;
        this.boxTop = host.contentTop() + 12;
        int rows = ROW_LABEL_KEYS.length;
        this.boxBottom = this.boxTop + 10 + rows * 26;
        ToggleSwitchWidget toggle = new ToggleSwitchWidget(
            this.boxRight - 8 - 44,
            this.rowCenterY(0) - 9,
            44,
            18,
            Component.literal(ModLang.text(ROW_LABEL_KEYS[0])),
            HighContrastOutline::enabled,
            HighContrastOutline::setEnabled
        );
        toggle.setTooltip(Tooltip.create(Component.literal(ModLang.text("moreswitchtracker.customize.high_contrast.desc"))));
        host.addTabWidget(toggle);
        ToggleSwitchWidget attackRange = new ToggleSwitchWidget(
            this.boxRight - 8 - 44,
            this.rowCenterY(2) - 9,
            44,
            18,
            Component.literal(ModLang.text(ROW_LABEL_KEYS[2])),
            () -> ModSettings.get().attackRangeHighlight(),
            value -> ModSettings.get().setAttackRangeHighlight(value)
        );
        attackRange.setTooltip(Tooltip.create(Component.literal(ModLang.text("moreswitchtracker.customize.attack_range.desc"))));
        host.addTabWidget(attackRange);
        int groupWidth = COLORS.length * 26 + (COLORS.length - 1) * 4;
        int groupX = this.boxRight - 8 - groupWidth;
        int swatchY = this.rowCenterY(1) - 9;
        this.colorButtons.clear();

        for (int index = 0; index < COLORS.length; index++) {
            OutlineColorStyle style = COLORS[index];
            int x = groupX + index * 30;
            ColorOptionButton button = new ColorOptionButton(
                x,
                swatchY,
                26,
                18,
                style.argb(),
                () -> ModSettings.get().outlineColor() == style,
                () -> ModSettings.get().setOutlineColor(style),
                Component.literal(colorName(style))
            );
            button.setTooltip(Tooltip.create(Component.literal(colorTooltip(style))));
            this.colorButtons.add(button);
            host.addTabWidget(button);
        }
    }

    private int rowCenterY(int row) {
        return this.boxTop + 5 + row * 26 + 13;
    }

    private static String colorName(OutlineColorStyle style) {
        return ModLang.text("moreswitchtracker.customize.color." + style.id());
    }

    private static String colorTooltip(OutlineColorStyle style) {
        String name = colorName(style);
        return HighContrastOutline.enabled() ? name : name + "\n" + ModLang.text("moreswitchtracker.customize.color.off_hint");
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(this.boxLeft, this.boxTop, this.boxRight, this.boxBottom, 318767103);
        graphics.fill(this.boxLeft, this.boxTop, this.boxRight, this.boxTop + 1, 822083583);
        graphics.fill(this.boxLeft, this.boxBottom - 1, this.boxRight, this.boxBottom, 822083583);
        int labelX = this.boxLeft + 8;
        int labelMaxWidth = Math.max(1, this.boxRight - this.boxLeft - 16 - 44 - 12);

        for (int row = 0; row < ROW_LABEL_KEYS.length; row++) {
            int textY = this.rowCenterY(row) - 4;
            graphics.text(this.host.guiFont(), this.fit(ModLang.text(ROW_LABEL_KEYS[row]), labelMaxWidth), labelX, textY, -1);
            if (row > 0) {
                int dividerY = this.boxTop + 5 + row * 26;
                graphics.fill(this.boxLeft + 8, dividerY, this.boxRight - 8, dividerY + 1, 822083583);
            }
        }
    }

    private String fit(String text, int maxWidth) {
        if (this.host.guiFont().width(text) <= maxWidth) {
            return text;
        } else {
            String ellipsis = "…";
            int budget = maxWidth - this.host.guiFont().width(ellipsis);
            return budget <= 0 ? "" : this.host.guiFont().plainSubstrByWidth(text, budget) + ellipsis;
        }
    }
}
