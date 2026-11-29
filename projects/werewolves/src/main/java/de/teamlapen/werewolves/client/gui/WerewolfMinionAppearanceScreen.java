package de.teamlapen.werewolves.client.gui;

import de.teamlapen.faction.api.world.entities.minion.IMinionData;
import de.teamlapen.faction.api.world.entities.minion.MinionAppearance;
import de.teamlapen.faction.client.gui.screens.AppearanceScreen;
import de.teamlapen.faction.client.gui.screens.ILastScreenProvider;
import de.teamlapen.faction.common.factions.minions.MinionData;
import de.teamlapen.faction.common.network.packets.server.ServerboundCustomizationPacket;
import de.teamlapen.faction.common.world.entities.customization.CustomizationData;
import de.teamlapen.werewolves.WerewolvesMod;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearance;
import de.teamlapen.werewolves.common.world.entities.minion.WerewolfMinionEntity;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.network.chat.Component;

/**
 * Appearance screen of werewolf minions. Besides the name, the minion can be customized with the appearance options of its form, like werewolf players.
 */
public class WerewolfMinionAppearanceScreen extends AppearanceScreen<WerewolfMinionEntity> {

    private static final Component NAME = Component.translatable("gui.factionapi.minion.appearance");

    private String minionName = "";
    private final IMinionData data;
    private WerewolfAppearanceEditor editor;

    public WerewolfMinionAppearanceScreen(WerewolfMinionEntity entity, ILastScreenProvider backScreen) {
        this.data = entity.getData().orElseThrow();
        super(NAME, entity, backScreen);
    }

    @Override
    protected void init() {
        this.minionName = MinionAppearance.NAME_TYPE.currentValue(this.entity, data);
        this.editor = new WerewolfAppearanceEditor(this.entity.getForm(), new WerewolfAppearanceEditor.Target() {
            @Override
            public <T> T get(WerewolfAppearance<T> appearance) {
                return entity.getAppearance(entity.getForm(), appearance);
            }

            @Override
            public <T> void set(WerewolfAppearance<T> appearance, T value) {
                data.set(appearance.type(), value);
            }
        });
        super.init();
    }

    @Override
    protected LayoutElement createLayout() {
        LinearLayout vertical = LinearLayout.vertical()
                .spacing(4);

        var name = new EditBox(this.font, 98, 12, Component.translatable("gui.werewolves.minion_appearance.name"));
        name.setTextColorUneditable(-1);
        name.setTextColor(-1);
        name.insertText(this.minionName);
        name.setMaxLength(MinionData.MAX_NAME_LENGTH);
        name.setResponder(this::onNameChanged);
        vertical.addChild(name);

        this.editor.addWidgets(vertical, this.font);

        return vertical;
    }

    @Override
    public void removed() {
        String name = minionName;
        if (name.isEmpty()) {
            name = Component.translatable("gui.werewolves.minion_appearance.minion").getString() + entity.getMinionId().orElse(0);
        }
        CustomizationData.Builder customization = CustomizationData.with(MinionAppearance.NAME_TYPE, name);
        this.editor.getSelected().forEach((appearance, value) -> addCustomization(customization, appearance, value));
        WerewolvesMod.proxy.sendToServer(new ServerboundCustomizationPacket(this.entity.getId(), customization));
        super.removed();
    }

    @SuppressWarnings("unchecked")
    private static <T> void addCustomization(CustomizationData.Builder customization, WerewolfAppearance<T> appearance, Object value) {
        customization.with(appearance, (T) value);
    }

    private void onNameChanged(String newName) {
        this.minionName = newName;
        MinionAppearance.NAME_TYPE.setValue(this.entity, this.data, newName);
    }
}
