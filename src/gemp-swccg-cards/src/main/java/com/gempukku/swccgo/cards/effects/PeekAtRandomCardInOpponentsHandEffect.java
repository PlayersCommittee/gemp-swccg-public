package com.gempukku.swccgo.cards.effects;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.timing.Action;

import java.util.List;

/**
 * An effect that peeks at a random card from the opponent's hand.
 */
public class PeekAtRandomCardInOpponentsHandEffect extends PeekAtRandomCardsInOpponentsHandEffect {

    /**
     * Creates an effect that peeks at a random cards from the opponent's hand.
     * @param action the action performing this effect
     * @param playerId the player peeking at a card from opponent's hand
     */
    public PeekAtRandomCardInOpponentsHandEffect(Action action, String playerId) {
        super(action, playerId, 1);
    }

    @Override
    protected final void cardsPeekedAt(List<PhysicalCard> peekedAtCards) {
        if (peekedAtCards.size() == 1) {
            cardPeekedAt(peekedAtCards.iterator().next());
        }
    }

    /**
     * A callback method for the card peeked at.
     * @param peekedAtCard the card peeked at
     */
    protected void cardPeekedAt(PhysicalCard peekedAtCard) {
    }
}
