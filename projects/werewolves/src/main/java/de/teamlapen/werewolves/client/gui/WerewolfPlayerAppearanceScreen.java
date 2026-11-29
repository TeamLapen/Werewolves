package de.teamlapen.werewolves.client.gui;

import de.teamlapen.faction.client.gui.screens.AppearanceScreen;
import de.teamlapen.faction.client.gui.screens.ILastScreenProvider;
import de.teamlapen.werewolves.WerewolvesMod;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForms;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearance;
import de.teamlapen.werewolves.common.core.ModSkills;
import de.teamlapen.werewolves.common.network.ServerboundWerewolfAppearancePacket;
import de.teamlapen.werewolves.common.world.entities.player.werewolf.WerewolfPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.gui.widget.ExtendedButton;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


public class WerewolfPlayerAppearanceScreen extends AppearanceScreen<Player> {

    private static final Component NAME = Component.translatable("gui.werewolves.appearance");

    private final WerewolfPlayer werewolf;
    @Nullable
    private final ILastScreenProvider backScreen;

    private final Holder<WerewolfForm> activeForm;
    private WerewolfAppearanceEditor editor;

    private boolean renderForm;

    public WerewolfPlayerAppearanceScreen(@Nullable ILastScreenProvider backScreen) {
        this(backScreen, WerewolfForms.HUMAN);
    }

    @SuppressWarnings("DataFlowIssue")
    public WerewolfPlayerAppearanceScreen(@Nullable ILastScreenProvider backScreen, Holder<WerewolfForm> form) {
        super(NAME, Minecraft.getInstance().player, backScreen);
        this.backScreen = backScreen;
        this.werewolf = WerewolfPlayer.get(Minecraft.getInstance().player);
        this.activeForm = form;
    }

    @Override
    public void removed() {
        updateServer();
        super.removed();
    }

    private void updateServer() {
        DataComponentPatch.Builder patch = DataComponentPatch.builder();
        this.editor.getSelected().forEach((appearance, value) -> addToPatch(patch, appearance, value));
        WerewolvesMod.proxy.sendToServer(new ServerboundWerewolfAppearancePacket(this.entity.getId(), this.activeForm, patch.build()));
    }

    @SuppressWarnings("unchecked")
    private static <T> void addToPatch(DataComponentPatch.Builder patch, WerewolfAppearance<T> appearance, Object value) {
        patch.set(appearance.type(), (T) value);
    }

    @Override
    protected void init() {
        this.editor = new WerewolfAppearanceEditor(this.activeForm, new WerewolfAppearanceEditor.Target() {
            @Override
            public <T> T get(WerewolfAppearance<T> appearance) {
                return werewolf.getAppearance(activeForm, appearance);
            }

            @Override
            public <T> void set(WerewolfAppearance<T> appearance, T value) {
                werewolf.setAppearance(activeForm, appearance, value);
            }
        });
        super.init();
    }

    @Override
    protected @NotNull LayoutElement createLayout() {
        LinearLayout vertical = LinearLayout.vertical().spacing(4);

        Tooltip notUnlocked = Tooltip.create(Component.translatable("text.werewolves.not_unlocked"));
        boolean beastUnlocked = this.werewolf.getSkillHandler().isSkillEnabled(ModSkills.BEAST_FORM);
        boolean survivalUnlocked = this.werewolf.getSkillHandler().isSkillEnabled(ModSkills.SURVIVAL_FORM);

        LinearLayout forms = vertical.addChild(LinearLayout.horizontal());
        Button human = forms.addChild(new ExtendedButton(0, 0, 40, 20, WerewolfForms.HUMAN.value().getTextComponent(), (button) -> switchToForm(WerewolfForms.HUMAN)));
        human.active = !this.activeForm.is(WerewolfForms.HUMAN.getKey());
        Button beast = forms.addChild(new ExtendedButton(0, 0, 40, 20, WerewolfForms.BEAST.value().getTextComponent(), (button) -> switchToForm(WerewolfForms.BEAST)));
        beast.active = beastUnlocked && !this.activeForm.is(WerewolfForms.BEAST.getKey());
        if (!beastUnlocked) {
            beast.setTooltip(notUnlocked);
        }
        Button survival = forms.addChild(new ExtendedButton(0, 0, 55, 20, WerewolfForms.SURVIVALIST.value().getTextComponent(), (button) -> switchToForm(WerewolfForms.SURVIVALIST)));
        survival.active = survivalUnlocked && !this.activeForm.is(WerewolfForms.SURVIVALIST.getKey());
        if (!survivalUnlocked) {
            survival.setTooltip(notUnlocked);
        }

        this.editor.addWidgets(vertical, this.font);

        return vertical;
    }

    /**
     * Reopens the screen for the given form. The changes of the current form are sent to the server in {@link #removed()}
     */
    private void switchToForm(Holder<WerewolfForm> form) {
        if (form.equals(this.activeForm)) return;
        Minecraft.getInstance().setScreen(new WerewolfPlayerAppearanceScreen(this.backScreen, form));
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderForm = true;
        super.extractRenderState(graphics, mouseX, mouseY, partialTicks);
        this.renderForm = false;
    }

    /**
     * used by werewolf renderer
     */
    public boolean isRenderForm() {
        return renderForm;
    }

    public Holder<WerewolfForm> getActiveForm() {
        return this.activeForm;
    }
}
