package com.gempukku.swccgo.logic.modifiers;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * A modifier for "You may not limit battle destiny draws" at specified battle locations. Limits to the number of battle
 * destiny draws from cards owned by the specified player are ignored.
 */
public class MayNotLimitBattleDestinyDrawsModifier extends AbstractModifier {

    /**
     * Creates a modifier that causes the specified player to not be able to limit the number of battle destiny draws.
     * @param source the source of the modifier
     * @param locationFilter the filter for battle locations
     * @param playerId the player that may not limit the number of battle destiny draws
     */
    public MayNotLimitBattleDestinyDrawsModifier(PhysicalCard source, Filterable locationFilter, String playerId) {
        super(source, null, Filters.and(locationFilter, Filters.battleLocation), ModifierType.BATTLE_DESTINY_DRAWS_MAY_NOT_BE_LIMITED_BY_PLAYER, true);
        _playerId = playerId;
    }

    @Override
    public String getText(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard self) {
        String sideText;
        if (gameState.getDarkPlayer().equals(_playerId))
            sideText = "Dark side";
        else
            sideText = "Light side";

        return sideText + " may not limit number of battle destiny draws";
    }
}
