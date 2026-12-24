package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.cards.AbstractDroid;
import com.gempukku.swccgo.cards.conditions.DuringForceDrainAtCondition;
import com.gempukku.swccgo.cards.conditions.PresentWithCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.ReactActionOption;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TriggerAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.StackActionEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardFromHandOrDeployableAsIfFromHandEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardsFromHandOrDeployableAsIfFromHandEffect;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayDeployOtherCardsAsReactToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotReactFromLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotReactToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Special Edition
 * Type: Character
 * Subtype: Droid
 * Title: IM4-099 (Eyeemmfour)
 */
public class Card7_181 extends AbstractDroid {
    public Card7_181() {
        super(Side.DARK, 4, 1, 0, 3, "IM4-099 (Eyeemmfour)", Uniqueness.UNRESTRICTED, ExpansionSet.SPECIAL_EDITION, Rarity.F);
        setManeuver(4);
        setLore("Imperial Mark IV Patrol Droid. Identifies criminal activity and transmits information to local authorities. Monitors random comm signals for illegal activity.");
        setGameText("Whenever opponent Force drains at same or adjacent site, may deploy up to four troopers there as a 'react.' When IM4 is present with your trooper, Rebels are deploy +2 to same site and opponent may not 'react' to or from same site.");
        addIcons(Icon.SPECIAL_EDITION);
        addModelType(ModelType.PATROL);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        Filter sameOrAdjacentSite = Filters.sameOrAdjacentSite(self);
        Condition duringOpponentForceDrainAtSameOrAdjacent = new DuringForceDrainAtCondition(sameOrAdjacentSite);
        Condition presentWithYourTrooper = new PresentWithCondition(self, Filters.and(Filters.your(self), Filters.trooper));
        Filter sameSite = Filters.sameSite(self);

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayDeployOtherCardsAsReactToLocationModifier(self, "Deploy a trooper as a 'react'",
                duringOpponentForceDrainAtSameOrAdjacent, playerId, Filters.and(Filters.your(self), Filters.trooper), sameOrAdjacentSite));
        modifiers.add(new DeployCostToLocationModifier(self, Filters.Rebel, presentWithYourTrooper, 2, sameSite));
        modifiers.add(new MayNotReactToLocationModifier(self, sameSite, presentWithYourTrooper, opponent));
        modifiers.add(new MayNotReactFromLocationModifier(self, sameSite, presentWithYourTrooper, opponent));
        return modifiers;
    }

    /**
     * All of the troopers deploy in one 'react': the first cancels the Force drain and up to three more may follow.
     */
    @Override
    protected List<TriggerAction> getDeployOtherCardsAsReactAction(final String playerId, SwccgGame game, PhysicalCard self) {
        List<TriggerAction> reactTriggerActions = new LinkedList<TriggerAction>();
        for (final ReactActionOption reactActionOption : game.getModifiersQuerying().getDeployOtherCardsAsReactOption(playerId, game.getGameState(), self)) {
            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, playerId, self.getCardId(), GameTextActionId.OTHER_CARD_ACTION_REACT_DEPLOY_OTHER_CARDS);
            action.setText("Deploy up to four troopers as a 'react'");
            action.appendTargeting(
                    new ChooseCardFromHandOrDeployableAsIfFromHandEffect(action, playerId, reactActionOption.getCardToReactFilter()) {
                        @Override
                        protected void cardSelected(SwccgGame game, PhysicalCard trooper) {
                            deployTrooperThenAnother(action, playerId, game, trooper, reactActionOption, 3);
                        }

                        @Override
                        public String getChoiceText(int numCardsToChoose) {
                            return "Choose trooper to deploy as a 'react'";
                        }
                    }
            );
            reactTriggerActions.add(action);
        }
        return reactTriggerActions;
    }

    private void deployTrooperThenAnother(final OptionalGameTextTriggerAction action, final String playerId, SwccgGame game, PhysicalCard trooper,
                                          final ReactActionOption reactActionOption, final int remaining) {
        Action deployAsReactAction = trooper.getBlueprint().getDeployAsReactAction(playerId, game, trooper, reactActionOption, reactActionOption.getTargetFilter());
        if (deployAsReactAction == null) {
            return;
        }
        action.appendEffect(
                new StackActionEffect(action, deployAsReactAction));
        if (remaining == 0) {
            return;
        }
        action.appendEffect(
                new PassthruEffect(action) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        // The Force drain being canceled does not stop the rest of this 'react'
                        for (final ReactActionOption nextOption : game.getModifiersQuerying().getDeployOtherCardsAsReactOption(playerId, game.getGameState(), action.getActionSource())) {
                            action.appendEffect(
                                    new ChooseCardsFromHandOrDeployableAsIfFromHandEffect(action, playerId, 0, 1, nextOption.getCardToReactFilter()) {
                                        @Override
                                        protected void cardsSelected(SwccgGame game, Collection<PhysicalCard> selectedCards) {
                                            for (PhysicalCard selectedCard : selectedCards) {
                                                deployTrooperThenAnother(action, playerId, game, selectedCard, nextOption, remaining - 1);
                                            }
                                        }

                                        @Override
                                        public String getChoiceText(int numCardsToChoose) {
                                            return "Choose another trooper to deploy as a 'react', or click 'Done' to stop";
                                        }
                                    }
                            );
                        }
                    }
                }
        );
    }
}
