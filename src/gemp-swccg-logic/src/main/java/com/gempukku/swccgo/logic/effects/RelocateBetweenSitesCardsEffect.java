package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.timing.AbstractSubActionEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.util.ArrayList;
import java.util.List;

/**
 * An effect that lets the player relocate each card that is between two sites accepted by a filter (such as
 * Laser Gate) to between any two adjacent sites accepted by that filter. Each relocation is optional.
 */
public class RelocateBetweenSitesCardsEffect extends AbstractSubActionEffect {
    private final String _playerId;
    private final Filter _siteFilter;

    /**
     * @param action the action performing this effect
     * @param playerId the player relocating the cards
     * @param siteFilter the sites the cards may be between
     */
    public RelocateBetweenSitesCardsEffect(Action action, String playerId, Filter siteFilter) {
        super(action);
        _playerId = playerId;
        _siteFilter = siteFilter;
    }

    @Override
    public boolean isPlayableInFull(SwccgGame game) {
        return true;
    }

    @Override
    protected SubAction getSubAction(SwccgGame game) {
        final SubAction subAction = new SubAction(_action, _playerId);
        for (final PhysicalCard card : game.getGameState().getVisualRowCardsInOrder()) {
            if (card.getZone() == Zone.BETWEEN_SITES) {
                subAction.appendEffect(
                        new PassthruEffect(subAction) {
                            @Override
                            protected void doPlayEffect(SwccgGame game) {
                                chooseNewPlace(game, subAction, card);
                            }
                        });
            }
        }
        return subAction;
    }

    private void chooseNewPlace(SwccgGame game, SubAction subAction, final PhysicalCard card) {
        final GameState gameState = game.getGameState();
        PhysicalCard currentLeft = gameState.getBetweenSiteLeft(card);
        List<PhysicalCard> leftSites = getSitesWithAcceptedSiteToTheRight(game);
        if (currentLeft == null || !leftSites.contains(currentLeft) || leftSites.size() < 2) {
            return;
        }
        subAction.insertEffect(
                new ChooseCardOnTableEffect(subAction, _playerId, "Choose site to relocate " + GameUtils.getCardLink(card)
                        + " to the right of, or click 'Done' to leave it where it is", Filters.in(leftSites), 0) {
                    @Override
                    protected void cardSelected(PhysicalCard leftSite) {
                        List<PhysicalCard> locations = gameState.getLocationsInOrder();
                        PhysicalCard rightSite = locations.get(locations.indexOf(leftSite) + 1);
                        gameState.relocateBetweenSiteCard(card, leftSite, rightSite);
                        gameState.sendMessage(_playerId + " relocates " + GameUtils.getCardLink(card) + " to between "
                                + GameUtils.getCardLink(leftSite) + " and " + GameUtils.getCardLink(rightSite));
                    }
                });
    }

    private List<PhysicalCard> getSitesWithAcceptedSiteToTheRight(SwccgGame game) {
        List<PhysicalCard> locations = game.getGameState().getLocationsInOrder();
        List<PhysicalCard> leftSites = new ArrayList<PhysicalCard>();
        for (int i = 0; i + 1 < locations.size(); i++) {
            if (_siteFilter.accepts(game, locations.get(i)) && _siteFilter.accepts(game, locations.get(i + 1))) {
                leftSites.add(locations.get(i));
            }
        }
        return leftSites;
    }

    @Override
    protected boolean wasActionCarriedOut() {
        return true;
    }
}
