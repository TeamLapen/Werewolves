package de.teamlapen.werewolves.client.gui;

import de.teamlapen.faction.client.gui.screens.AppearanceScreen;
import de.teamlapen.faction.client.gui.screens.ILastScreenProvider;
import de.teamlapen.werewolves.WerewolvesMod;
import de.teamlapen.werewolves.api.WerewolvesRegistries;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearance;
import de.teamlapen.werewolves.common.network.ServerboundWerewolfAppearancePacket;
import de.teamlapen.werewolves.common.world.entities.player.werewolf.WerewolfPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.gui.widget.ExtendedButton;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Appearance screen of werewolf players. Shows the forms the player has unlocked in the first column and the appearance options of the selected form in the second column.
 */
public class WerewolfPlayerAppearanceScreen extends AppearanceScreen<Player> {

    private static final Component NAME = Component.translatable("gui.werewolves.appearance");
    private static final Component NO_FORMS = Component.translatable("gui.werewolves.appearance.no_forms");

    private final WerewolfPlayer werewolf;
    @Nullable
    private final ILastScreenProvider backScreen;

    /**
     * The forms the player has unlocked, in registry order
     */
    private final List<Holder<WerewolfForm>> availableForms;
    @Nullable
    private final Holder<WerewolfForm> activeForm;
    @Nullable
    private WerewolfAppearanceEditor editor;

    private boolean renderForm;

    /**
     * Opens the screen for the current form of the player, or the first available form if the current form is not available
     */
    public WerewolfPlayerAppearanceScreen(@Nullable ILastScreenProvider backScreen) {
        this(backScreen, null);
    }

    @SuppressWarnings("DataFlowIssue")
    public WerewolfPlayerAppearanceScreen(@Nullable ILastScreenProvider backScreen, @Nullable Holder<WerewolfForm> form) {
        super(NAME, Minecraft.getInstance().player, backScreen);
        this.backScreen = backScreen;
        this.werewolf = WerewolfPlayer.get(Minecraft.getInstance().player);
        this.availableForms = WerewolvesRegistries.WEREWOLF_FORM.get().listElements().<Holder<WerewolfForm>>map(x -> x).filter(this.werewolf.getSpecialAttributes()::isFormAvailable).toList();
        Holder<WerewolfForm> preferred = form != null ? form : this.werewolf.getForm();
        this.activeForm = this.availableForms.stream().filter(f -> isSameForm(f, preferred)).findFirst().orElse(this.availableForms.isEmpty() ? null : this.availableForms.getFirst());
    }

    private static boolean isSameForm(Holder<WerewolfForm> a, Holder<WerewolfForm> b) {
        return a.unwrapKey().map(b::is).orElse(false);
    }

    @Override
    public void removed() {
        updateServer();
        super.removed();
    }

    private void updateServer() {
        if (this.editor == null || this.activeForm == null) return;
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
        Holder<WerewolfForm> form = this.activeForm;
        this.editor = form == null ? null : new WerewolfAppearanceEditor(form, new WerewolfAppearanceEditor.Target() {
            @Override
            public <T> T get(WerewolfAppearance<T> appearance) {
                return werewolf.getAppearance(form, appearance);
            }

            @Override
            public <T> void set(WerewolfAppearance<T> appearance, T value) {
                werewolf.setAppearance(form, appearance, value);
            }
        });
        super.init();
    }

    @Override
    protected @NotNull LayoutElement createLayout() {
        if (this.editor == null) {
            return new MultiLineTextWidget(NO_FORMS, this.font).setMaxWidth(120).setCentered(true);
        }
        LinearLayout columns = LinearLayout.horizontal().spacing(8);

        LinearLayout forms = columns.addChild(LinearLayout.vertical().spacing(2));
        for (Holder<WerewolfForm> form : this.availableForms) {
            Button button = forms.addChild(new ExtendedButton(0, 0, 70, 20, form.value().getTextComponent(), (b) -> switchToForm(form)));
            button.active = form != this.activeForm;
        }

        LinearLayout options = columns.addChild(LinearLayout.vertical().spacing(4));
        this.editor.addWidgets(options, this.font);

        return columns;
    }

    /**
     * Reopens the screen for the given form. The changes of the current form are sent to the server in {@link #removed()}
     */
    private void switchToForm(Holder<WerewolfForm> form) {
        if (form == this.activeForm) return;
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

    /**
     * @return the form that is edited, or null if the player has not unlocked any form
     */
    public @Nullable Holder<WerewolfForm> getActiveForm() {
        return this.activeForm;
    }
}
