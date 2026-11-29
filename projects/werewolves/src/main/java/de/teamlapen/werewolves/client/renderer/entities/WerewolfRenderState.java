package de.teamlapen.werewolves.client.renderer.entities;

import de.teamlapen.werewolves.api.entities.werewolf.IWerewolfDataholder;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForms;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearances;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;

/**
 * Render state shared by all werewolf models (entities, minions and transformed players)
 */
public class WerewolfRenderState extends HumanoidRenderState {

    public Holder<WerewolfForm> form = WerewolfForms.NONE;
    public Identifier texture = MissingTextureAtlasSprite.getLocation();
    public int skinType;
    public int eyeType;
    public boolean glowingEyes;

    /**
     * Extracts the werewolf specific data of the given form into the state
     *
     * @param form the form that should be rendered. Data is extracted for this form
     */
    public static void extractWerewolf(IWerewolfDataholder werewolf, Holder<WerewolfForm> form, WerewolfRenderState state) {
        state.form = form;
        state.skinType = werewolf.getAppearance(form, WerewolfAppearances.SKIN);
        state.eyeType = werewolf.getAppearance(form, WerewolfAppearances.EYES);
        state.glowingEyes = werewolf.getAppearance(form, WerewolfAppearances.GLOWING_EYES);
    }
}
