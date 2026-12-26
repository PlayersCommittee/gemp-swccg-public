package com.gempukku.swccgo.game.formats;

import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class SwccgFormatsJsonTests {

    private SwccgFormat GetEwokFormat() {
        return new SwccgoFormatLibrary(new SwccgCardBlueprintLibrary()).getFormat("ewok");
    }

    @Test
    public void EwokFormatIsOfferedInHall() {
        var library = new SwccgoFormatLibrary(new SwccgCardBlueprintLibrary());

        assertTrue(library.getHallFormats().containsKey("ewok"));
        assertEquals("Ewok", library.getFormat("ewok").getName());
    }

    @Test
    public void EwokFormatAllowsDecipherCardsThroughDeathStarII() throws DeckInvalidException {
        var format = GetEwokFormat();

        format.validateCard("1_19", false); //Luke Skywalker
        format.validateCard("8_33", false); //Wuta
        format.validateCard("9_80", false); //Nebulon-B Frigate
    }

    @Test
    public void EwokFormatRejectsCardsFromLaterSets() {
        var format = GetEwokFormat();

        assertThrows(DeckInvalidException.class, () -> format.validateCard("14_116", false)); //DFS-1015
        assertThrows(DeckInvalidException.class, () -> format.validateCard("225_10", false)); //Wuta (V)
    }

    @Test
    public void EwokFormatRejectsBannedCards() {
        var format = GetEwokFormat();

        for (String bannedCard : format.getBannedCards()) {
            assertThrows(DeckInvalidException.class, () -> format.validateCard(bannedCard, false));
        }
        assertTrue(format.getBannedCards().contains("9_94"));
        assertTrue(format.getBannedCards().contains("9_81"));
    }
}
