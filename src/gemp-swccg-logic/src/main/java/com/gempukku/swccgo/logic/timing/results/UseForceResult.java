package com.gempukku.swccgo.logic.timing.results;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.EffectResult;

public class UseForceResult extends EffectResult {
    private final boolean _lastUsed;

    /**
     * Creates an effect result that is triggered when a player uses 1 Force.
     * @param playerId the player
     * @param lastUsed true if this is the last Force of the amount being used, otherwise false
     */
    public UseForceResult(String playerId, boolean lastUsed) {
        super(Type.FORCE_USED, playerId);
        _lastUsed = lastUsed;
    }

    /**
     * Determines if this is the last Force of the amount being used, i.e. the whole amount has been placed in Used Pile.
     * @return true or false
     */
    public boolean isLastUsed() {
        return _lastUsed;
    }

    /**
     * Gets the text to show to describe the effect result.
     * @param game the game
     * @return the text
     */
    @Override
    public String getText(SwccgGame game) {
        return "Force used";
    }
}
