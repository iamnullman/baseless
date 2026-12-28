package dev.nullman.baseless;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

final class LookScreen extends Screen {

    private static final int WIDTH = 260;

    private final @Nullable Screen parent;
    private Look chosen = Disguise.look();

    LookScreen(@Nullable Screen parent) {
        super(Component.literal("Baseless"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
        layout.addTitleHeader(title, font);
        LinearLayout content = layout.addToContents(LinearLayout.vertical().spacing(10));
        content.defaultCellSetting().alignHorizontallyCenter();
        content.addChild(CycleButton.<Look>builder(look -> Component.translatable(look.key()), chosen)
                .withValues(Look.values())
                .create(0, 0, WIDTH, 20, Component.translatable("baseless.look"), (button, look) -> {
                    chosen = look;
                    rebuildWidgets();
                }));
        content.addChild(new MultiLineTextWidget(Component.translatable(chosen.key() + ".about"), font)
                .setMaxWidth(WIDTH).setCentered(true));
        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(200).build());
        layout.arrangeElements();
        layout.visitWidgets(this::addRenderableWidget);
    }

    @Override
    public void removed() {
        Baseless.change(chosen);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
