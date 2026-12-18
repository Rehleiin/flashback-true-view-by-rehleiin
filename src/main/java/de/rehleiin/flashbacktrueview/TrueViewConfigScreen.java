package de.rehleiin.flashbacktrueview;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class TrueViewConfigScreen extends Screen {
    private final Screen parent;

    public TrueViewConfigScreen(Screen parent) {
        super(Component.translatable("flashback_true_view.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        StringWidget heading = new StringWidget(0, 20, this.title, this.font);
        heading.setX((this.width - heading.getWidth()) / 2);
        this.addRenderableWidget(heading);

        Component on = Component.translatable("flashback_true_view.config.on");
        Component off = Component.translatable("flashback_true_view.config.off");

        this.addRenderableWidget(CycleButton.booleanBuilder(on, off, TrueViewConfig.zoom())
            .create(this.width / 2 - 125, this.height / 2 - 63, 250, 20,
                Component.translatable("flashback_true_view.config.zoom"),
                (button, value) -> TrueViewConfig.setZoom(value)));

        this.addRenderableWidget(CycleButton.booleanBuilder(on, off, TrueViewConfig.perspective())
            .create(this.width / 2 - 125, this.height / 2 - 37, 250, 20,
                Component.translatable("flashback_true_view.config.perspective"),
                (button, value) -> TrueViewConfig.setPerspective(value)));

        this.addRenderableWidget(CycleButton.booleanBuilder(on, off, TrueViewConfig.hideMinimap())
            .create(this.width / 2 - 125, this.height / 2 - 11, 250, 20,
                Component.translatable("flashback_true_view.config.hide_minimap"),
                (button, value) -> TrueViewConfig.setHideMinimap(value)));

        this.addRenderableWidget(CycleButton.booleanBuilder(on, off, TrueViewConfig.handAnimations())
            .create(this.width / 2 - 125, this.height / 2 + 15, 250, 20,
                Component.translatable("flashback_true_view.config.hand_animations"),
                (button, value) -> TrueViewConfig.setHandAnimations(value)));

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
            .bounds(this.width / 2 - 100, this.height - 27, 200, 20).build());
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
