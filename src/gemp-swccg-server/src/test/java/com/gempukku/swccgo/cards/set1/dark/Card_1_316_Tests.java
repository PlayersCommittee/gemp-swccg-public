package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1_316_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alien", "1_15");
                    put("weapon", "1_152");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("seeker", "1_316");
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
    public void HanSeekerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("seeker").getBlueprint();
        assertEquals("Han Seeker", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        assertEquals(CardSubtype.AUTOMATED, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SEEKER);
        }});
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
    }

    @Test
    public void HanSeekerMakesPresentAlienLostWithItsWeapon() {
        var scn = GetScenario();

        var alien = scn.GetLSCard("alien");
        var weapon = scn.GetLSCard("weapon");
        var cantina = scn.GetLSCard("cantina");
        var seeker = scn.GetDSCard("seeker");
        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, alien);
        scn.AttachCardsTo(alien, weapon);
        scn.MoveCardsToLocation(marketplace, seeker);

        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(alien, marketplace);
        scn.PassAllResponses();
        assertTrue(scn.LSDecisionAvailable("Choose card to be lost"));
        scn.LSChooseCard(alien);
        scn.PassAllResponses();
        assertTrue(scn.LSDecisionAvailable("Choose card to put on Lost Pile"));
        scn.LSChooseCard(alien);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, alien);
        assertInZone(Zone.LOST_PILE, weapon);
        assertInZone(Zone.LOST_PILE, seeker);
    }
}
