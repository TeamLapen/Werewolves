package de.teamlapen.werewolves.client.gui;

import de.teamlapen.faction.client.gui.screens.AppearanceScreen;
import de.teamlapen.faction.client.gui.screens.ILastScreenProvider;
import de.teamlapen.gui.components.DropdownWidget;
import de.teamlapen.werewolves.WerewolvesMod;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForms;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearance;
import de.teamlapen.werewolves.client.WerewolvesModClient;
import de.teamlapen.werewolves.client.core.ModPlayerRenderer;
import de.teamlapen.werewolves.common.core.ModSkills;
import de.teamlapen.werewolves.common.network.ServerboundWerewolfAppearancePacket;
import de.teamlapen.werewolves.common.world.entities.player.werewolf.WerewolfPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.IntStream;

public class WerewolfPlayerAppearanceScreen extends AppearanceScreen<Player> {

    private static final Component NAME = Component.translatable("gui.werewolves.appearance");

    private final WerewolfPlayer werewolf;
    @Nullable
    private final ILastScreenProvider backScreen;

    private final Holder<WerewolfForm> activeForm;
    /**
     * Selected values of the appearance options of the active form
     */
    private final Map<WerewolfAppearance<?>, Object> selected = new LinkedHashMap<>();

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
        this.selected.forEach((appearance, value) -> addToPatch(patch, appearance, value));
        WerewolvesMod.proxy.sendToServer(new ServerboundWerewolfAppearancePacket(this.entity.getId(), this.activeForm, patch.build()));
    }

    @SuppressWarnings("unchecked")
    private static <T> void addToPatch(DataComponentPatch.Builder patch, WerewolfAppearance<T> appearance, Object value) {
        patch.set(appearance.type(), (T) value);
    }

    @Override
    protected void init() {
        this.selected.clear();
        for (WerewolfAppearance<?> appearance : this.activeForm.value().getAppearances()) {
            this.selected.put(appearance, this.werewolf.getAppearance(this.activeForm, appearance));
        }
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

        for (WerewolfAppearance<?> appearance : this.activeForm.value().getAppearances()) {
            switch (appearance) {
                case WerewolfAppearance.Choice choice -> addChoice(vertical, choice);
                case WerewolfAppearance.Toggle toggle -> addToggle(vertical, toggle);
            }
        }

        return vertical;
    }

    /**
     * Adds a dropdown for the choice. The number of variants is defined by the renderer of the form. Choices without variants are not shown.
     */
    private void addChoice(LinearLayout layout, WerewolfAppearance.Choice choice) {
        ModPlayerRenderer renderer = WerewolvesModClient.services().playerRenderer();
        int count = renderer != null ? renderer.getChoiceCount(this.activeForm, choice) : 0;
        if (count <= 0) return;
        int current = (Integer) this.selected.get(choice);
        layout.addChild(DropdownWidget.simple(0, 0)
                .width(99)
                .itemHeight(20)
                .maxVisibleItems(5)
                .initialSelection(Math.floorMod(current, count))
                .onSelect(value -> select(choice, value))
                .onHover((value, hovered) -> preview(choice, value, hovered))
                .simpleItems(IntStream.range(0, count).mapToObj(type -> (Component) choice.getName().append(" " + (type + 1))).toList())
                .build());
    }

    private void addToggle(LinearLayout layout, WerewolfAppearance.Toggle toggle) {
        layout.addChild(Checkbox.builder(toggle.getName(), this.font).selected((Boolean) this.selected.get(toggle)).onValueChange((button, value) -> select(toggle, value)).build());
    }

    /**
     * Selects the value and shows it on the client until the changes are sent to the server
     */
    private <T> void select(WerewolfAppearance<T> appearance, T value) {
        this.selected.put(appearance, value);
        this.werewolf.setAppearance(this.activeForm, appearance, value);
    }

    /**
     * Previews the hovered value. Restores the selected value when the value is no longer hovered
     */
    private <T> void preview(WerewolfAppearance<T> appearance, T value, boolean hovered) {
        if (hovered) {
            this.werewolf.setAppearance(this.activeForm, appearance, value);
        } else if (value.equals(this.werewolf.getAppearance(this.activeForm, appearance))) {
            //noinspection unchecked
            this.werewolf.setAppearance(this.activeForm, appearance, (T) this.selected.get(appearance));
        }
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
