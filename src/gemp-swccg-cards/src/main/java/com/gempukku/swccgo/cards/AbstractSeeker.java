package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.AbstractGameTextAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.effects.LoseCardsFromTableEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.DefinedByGameTextDeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.DeploysAndMovesLikeUndercoverSpyModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

/**
 * The abstract class providing the common implementation for seekers.
 */
public abstract class AbstractSeeker extends AbstractAutomatedWeapon {

    /**
     * Creates a blueprint for a seeker.
     * @param side the side of the Force
     * @param destiny the destiny value
     * @param title the card title
     * @param uniqueness the uniqueness
     * @param expansionSet the expansionSet
     * @param rarity the rarity
     */
    protected AbstractSeeker(Side side, float destiny, String title, Uniqueness uniqueness, ExpansionSet expansionSet, Rarity rarity) {
        super(side, destiny, PlayCardZoneOption.OPPONENTS_SIDE_OF_LOCATION, title, uniqueness, expansionSet, rarity);
        addKeyword(Keyword.SEEKER);
    }

    @Override
    public final boolean isMovesLikeCharacter() {
        return true;
    }


    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.unoccupied, Filters.site);
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DefinedByGameTextDeployCostModifier(self, 1));
        modifiers.add(new DeploysAndMovesLikeUndercoverSpyModifier(self));
        return modifiers;
    }

    /**
     * Gets the filter for characters that this Seeker can make lost (without presentWith / canBeTargetedBy wrappers).
     */
    protected abstract Filter getEligibleSeekerTargetFilter(SwccgGame game, PhysicalCard self);

    private Filter getFullEligibleTargetFilter(SwccgGame game, PhysicalCard self) {
        return Filters.and(getEligibleSeekerTargetFilter(game, self), Filters.presentWith(self),
                Filters.canBeTargetedBy(self, TargetingReason.TO_BE_LOST));
    }

    private boolean mayIgnoreTargets(SwccgGame game, PhysicalCard self) {
        return GameConditions.isFlagActiveForPlayer(game, ModifierFlag.SEEKERS_MAY_IGNORE_TARGETS, self.getOwner());
    }

    private Set<String> getIgnoreList(PhysicalCard self) {
        WhileInPlayData data = self.getWhileInPlayData();
        if (data == null || data.getTextValues() == null) {
            return new HashSet<String>();
        }
        return data.getTextValues();
    }

    private void ensureIgnoreList(PhysicalCard self) {
        if (self.getWhileInPlayData() == null) {
            self.setWhileInPlayData(new WhileInPlayData(new HashSet<String>()));
        }
    }

    private boolean hasChosenCharacter(PhysicalCard self) {
        return self.getWhileInPlayData() != null && self.getWhileInPlayData().getBooleanValue();
    }

    private void clearIgnoreList(PhysicalCard self) {
        self.setWhileInPlayData(null);
    }

    private void maintainIgnoreList(SwccgGame game, PhysicalCard self) {
        if (!mayIgnoreTargets(game, self)) {
            clearIgnoreList(self);
            return;
        }
        Set<String> ignoreList = getIgnoreList(self);
        if (ignoreList.isEmpty()) {
            return;
        }
        Collection<PhysicalCard> presentWithSeeker = Filters.filterActive(game, self, Filters.presentWith(self));
        Set<String> presentIds = new HashSet<String>();
        for (PhysicalCard card : presentWithSeeker) {
            presentIds.add(String.valueOf(card.getCardId()));
        }
        ignoreList.removeIf(id -> !presentIds.contains(id));
        if (ignoreList.isEmpty()) {
            clearIgnoreList(self);
        }
    }

    private Filter getNonIgnoredEligibleTargetFilter(SwccgGame game, final PhysicalCard self) {
        final Set<String> ignoreList = getIgnoreList(self);
        return Filters.and(getFullEligibleTargetFilter(game, self), new Filter() {
            @Override
            public boolean accepts(com.gempukku.swccgo.game.state.GameState gameState, com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return !ignoreList.contains(String.valueOf(physicalCard.getCardId()));
            }
        });
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        if (hasChosenCharacter(self)) {
            return null;
        }
        maintainIgnoreList(game, self);

        if (!TriggerConditions.isTableChanged(game, effectResult)) {
            return null;
        }

        final String playerId = self.getOwner();
        final Filter nonIgnored = getNonIgnoredEligibleTargetFilter(game, self);

        if (!GameConditions.canSpot(game, self, nonIgnored)) {
            return null;
        }

        final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
        action.setSingletonTrigger(true);
        action.setText("Make a character lost");
        if (mayIgnoreTargets(game, self)) {
            // The Seeker's owner decides, even though the player whose turn it is orders the automatic actions.
            action.setText("Make a character lost or ignore all potential targets");
            action.appendEffect(
                    new PlayoutDecisionEffect(action, playerId,
                            new YesNoDecision("Have " + GameUtils.getCardLink(self) + " ignore all potential targets?") {
                                @Override
                                protected void yes() {
                                    game.getGameState().sendMessage(GameUtils.getCardLink(self) + " ignores all potential targets");
                                    ignoreAllTargets(game, self);
                                }
                                @Override
                                protected void no() {
                                    action.appendEffect(
                                            getMakeCharacterLostEffect(action, playerId, self, nonIgnored));
                                }
                            }
                    )
            );
        }
        else {
            action.appendTargeting(
                    getMakeCharacterLostEffect(action, playerId, self, nonIgnored));
        }
        return Collections.singletonList(action);
    }

    private void ignoreAllTargets(SwccgGame game, PhysicalCard self) {
        ensureIgnoreList(self);
        for (PhysicalCard target : Filters.filterActive(game, self, getFullEligibleTargetFilter(game, self))) {
            getIgnoreList(self).add(String.valueOf(target.getCardId()));
        }
    }

    /**
     * Gets the effect in which the Seeker's owner chooses a character that is lost along with the Seeker.
     */
    private ChooseCardOnTableEffect getMakeCharacterLostEffect(final AbstractGameTextAction action, String playerId, final PhysicalCard self, Filter targetFilter) {
        return new ChooseCardOnTableEffect(action, playerId, "Choose character to make lost", targetFilter) {
            @Override
            protected void cardSelected(final PhysicalCard character) {
                // The character may reach the Lost Pile before the Seeker does; the Seeker takes only one.
                self.setWhileInPlayData(new WhileInPlayData(true));
                action.addAnimationGroup(character);
                action.setActionMsg("Make " + GameUtils.getCardLink(character) + " lost");
                action.appendEffect(
                        new LoseCardsFromTableEffect(action, Arrays.asList(character, self), true));
                action.appendEffect(
                        new PassthruEffect(action) {
                            @Override
                            protected void doPlayEffect(SwccgGame game) {
                                self.setWhileInPlayData(null);
                            }
                        });
            }
        };
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        maintainIgnoreList(game, self);

        if (!mayIgnoreTargets(game, self) || getIgnoreList(self).isEmpty()) {
            return null;
        }

        Filter filter = getFullEligibleTargetFilter(game, self);
        if (!GameConditions.canSpot(game, self, filter)) {
            return null;
        }

        final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_2);
        action.setText("Stop ignoring potential targets");
        action.setActionMsg("Stop ignoring potential targets for " + GameUtils.getCardLink(self));
        // Targeting runs when the action is taken, so make-lost is immediate (does not wait for table-changed).
        action.appendTargeting(
                getMakeCharacterLostEffect(action, playerId, self, filter));
        return Collections.singletonList(action);
    }
}
