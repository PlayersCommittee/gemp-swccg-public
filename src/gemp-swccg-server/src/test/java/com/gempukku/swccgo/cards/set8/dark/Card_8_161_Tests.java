package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_8_161_Tests {

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wuta", "8_33");
                    put("wutaV", "225_10");
                }},
                new HashMap<>() {{
                    put("darkForest", "8_161");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void EndorDarkForestStatsAndKeywordsAreCorrect() {
        /**
         * Title: Endor: Dark Forest
         * Uniqueness: Unique
         * Side: Dark
         * Type: Location
         * Subtype: Site
         * Destiny: 0
         * Icons: Dark Force (2), Light Force (1), Exterior, Planet, Endor
         * Game Text (Light): Your Ewoks are each deploy +1 here. If your Ewok present, Force drain +1 here.
         * Game Text (Dark): Your Yuzzum are each power +1 here. If your Imperial is present, Force drain +1 here.
         * Set: Endor
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("darkForest").getBlueprint();

        assertEquals("Endor: Dark Forest", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.ENDOR);
        }});
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FOREST);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
    }

    @Test
    public void EndorDarkForestAddsOneToLSForceDrainWithOriginalEwokPresent() {
        var scn = GetScenario();
        InitiateLSForceDrain(scn, scn.GetLSCard("wuta"));

        assertEquals(3, scn.GetForceDrainTotal()); //2 dark icons + 1
    }

    @Test
    public void EndorDarkForestAddsOneToLSForceDrainWithVirtualEwokPresent() {
        var scn = GetScenario();
        InitiateLSForceDrain(scn, scn.GetLSCard("wutaV"));

        assertEquals(3, scn.GetForceDrainTotal()); //2 dark icons + 1
    }

    @Test
    public void EndorDarkForestDoesNotAddToLSForceDrainWithoutEwokPresent() {
        var scn = GetScenario();
        InitiateLSForceDrain(scn, scn.GetLSFiller(1));

        assertEquals(2, scn.GetForceDrainTotal()); //2 dark icons
    }

    private void InitiateLSForceDrain(VirtualTableScenario scn, PhysicalCardImpl character) {
        var darkForest = scn.GetDSCard("darkForest");

        scn.StartGame();
        scn.MoveLocationToTable(darkForest);
        scn.MoveCardsToLocation(darkForest, character);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSForceDrainAvailable(darkForest));
        scn.LSForceDrainAt(darkForest);
        scn.PassForceDrainStartResponses();
    }
}
