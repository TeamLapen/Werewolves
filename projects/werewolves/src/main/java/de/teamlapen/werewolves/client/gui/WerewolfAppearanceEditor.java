package de.teamlapen.werewolves.client.gui;

import de.teamlapen.gui.components.DropdownWidget;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearance;
import de.teamlapen.werewolves.client.WerewolvesModClient;
import de.teamlapen.werewolves.client.core.ModFormRenderers;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * Creates the controls for the {@link WerewolfForm#getAppearances() appearance options} of a form and keeps track of the selected values.
 * Used by the appearance screens of werewolf players and minions.
 * <p>
 * The number of variants of a choice is defined by the form renderer. Selected and hovered values are applied to the {@link Target} to preview them.
 */
public class WerewolfAppearanceEditor {

    /**
     * Holds the appearance values that are edited
     */
    public interface Target {
        <T> T get(WerewolfAppearance<T> appearance);

        <T> void set(WerewolfAppearance<T> appearance, T value);
    }

    private final Holder<WerewolfForm> form;
    private final Target target;
    private final Map<WerewolfAppearance<?>, Object> selected = new LinkedHashMap<>();

    public WerewolfAppearanceEditor(Holder<WerewolfForm> form, Target target) {
        this.form = form;
        this.target = target;
        for (WerewolfAppearance<?> appearance : form.value().getAppearances()) {
            this.selected.put(appearance, target.get(appearance));
        }
    }

    /**
     * @return the selected values of all appearance options of the form
     */
    public Map<WerewolfAppearance<?>, Object> getSelected() {
        return Collections.unmodifiableMap(this.selected);
    }

    /**
     * Adds the controls for all appearance options of the form to the layout
     */
    public void addWidgets(LinearLayout layout, Font font) {
        for (WerewolfAppearance<?> appearance : this.form.value().getAppearances()) {
            switch (appearance) {
                case WerewolfAppearance.Choice choice -> addChoice(layout, choice);
                case WerewolfAppearance.Toggle toggle -> addToggle(layout, font, toggle);
            }
        }
    }

    /**
     * Adds a dropdown for the choice. Choices without variants are not shown.
     */
    private void addChoice(LinearLayout layout, WerewolfAppearance.Choice choice) {
        ModFormRenderers renderers = WerewolvesModClient.services().formRenderers();
        int count = renderers != null ? renderers.getChoiceCount(this.form, choice) : 0;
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

    private void addToggle(LinearLayout layout, Font font, WerewolfAppearance.Toggle toggle) {
        layout.addChild(Checkbox.builder(toggle.getName(), font).selected((Boolean) this.selected.get(toggle)).onValueChange((button, value) -> select(toggle, value)).build());
    }

    private <T> void select(WerewolfAppearance<T> appearance, T value) {
        this.selected.put(appearance, value);
        this.target.set(appearance, value);
    }

    /**
     * Previews the hovered value. Restores the selected value when the value is no longer hovered
     */
    @SuppressWarnings("unchecked")
    private <T> void preview(WerewolfAppearance<T> appearance, T value, boolean hovered) {
        if (hovered) {
            this.target.set(appearance, value);
        } else if (value.equals(this.target.get(appearance))) {
            this.target.set(appearance, (T) this.selected.get(appearance));
        }
    }
}
