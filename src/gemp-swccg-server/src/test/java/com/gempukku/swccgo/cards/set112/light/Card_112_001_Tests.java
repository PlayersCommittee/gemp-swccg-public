package com.gempukku.swccgo.cards.set112.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_112_001_Tests {

    /**
     * Agents In The Court with locations to deploy, but no unique alien with species for Rep,
     * so the Objective fails after converting DS Audience Chamber.
     */
    private static final StartingSetup AgentsInTheCourtMissingRep = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("agents", "112_1"); // Agents In The Court / No Love For The Empire
                put("hutt", "112_9"); // Tatooine: Hutt Trade Route (Desert)
                put("chamber_ls", "6_81"); // Jabba's Palace: Audience Chamber (Light)
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int k=0;k<8;k++) { System.err.println("DBG " + scn.GetCurrentDecision().getText() + "|" + scn.GetDecidingPlayer()); var t=scn.GetCurrentDecision().getText(); if (t.contains("On which side")) scn.LSChoose("Left"); else if (t.contains("Verify")||t.contains("Yarna")) scn.PlayerPass(scn.GetDecidingPlayer()); else break; }
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                }},
                10,
                10,
                AgentsInTheCourtMissingRep,
                StartingSetup.DSStartingLocation("6_162"), // DS Audience Chamber first
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AgentsInTheCourtStatsAndKeywordsAreCorrect() {
        /**
         * Title: Agents In The Court / No Love For The Empire
         * Side: Light
         * Type: Objective
         * Destiny: 0
         * Set: Jabba's Palace Sealed Deck (Premium)
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("agents").getBlueprint();

        assertEquals(Title.Agents_In_The_Court, card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
        }});
    }

    @Test
    public void AgentsInTheCourtThatCannotBeCompletedRestoresConvertedLocation() {
        var scn = GetScenario();

        PhysicalCardImpl agents = scn.GetLSCard("agents");
        PhysicalCardImpl hutt = scn.GetLSCard("hutt");
        PhysicalCardImpl chamberLs = scn.GetLSCard("chamber_ls");
        PhysicalCardImpl chamberDs = scn.GetDSCard("starting-location");

        scn.StartGame();

        // Objective illegal -> out of play; locations put back to Reserve Deck
        assertEquals(Zone.OUT_OF_PLAY, agents.getZone());
        assertEquals(Zone.RESERVE_DECK, hutt.getZone());
        assertEquals(Zone.RESERVE_DECK, chamberLs.getZone());

        // Converted DS site must be promoted back to visible top of the location stack
        assertEquals(Zone.LOCATIONS, chamberDs.getZone());

        assertTrue(scn.gameState().getTopLocations().contains(chamberDs));
        assertTrue(scn.gameState().getLocationsInOrder().contains(chamberDs));
    }
}
