package com.gempukku.swccgo.cards.set2.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_080_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("seeker", "2_080");
                    put("farm", "1_132");
                }},
                new HashMap<>()
                {{
                    put("pilot", "1_180");
                    put("pilot2", "1_180");
                    put("trooper", "1_194");
                    put("vader", "1_168");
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
    public void MottiSeekerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("seeker").getBlueprint();

        assertEquals("Motti Seeker", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        assertEquals(CardSubtype.AUTOMATED, card.getCardSubtype());
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SEEKER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.A_NEW_HOPE);
        }});
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
    }

    @Test
    public void MottiSeekerDeploysForOneForceToUnoccupiedSiteOnly() {
        var scn = GetScenario();

        var seeker = scn.GetLSCard("seeker");
        var trooper = scn.GetDSCard("trooper");
        var farm = scn.GetLSCard("farm");
        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(marketplace, trooper);
        scn.MoveCardsToLSHand(seeker);
        scn.SkipToLSTurn(Phase.DEPLOY);

        int forcePile = scn.GetLSForcePileCount();
        scn.LSDeployCard(seeker);
        assertTrue(scn.LSHasCardChoiceAvailable(farm));
        assertTrue(scn.LSHasCardChoiceNotAvailable(marketplace));
        scn.LSChooseCard(farm);
        scn.PassAllResponses();
        assertAtLocation(farm, seeker);
        assertEquals(forcePile - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void MottiSeekerMovesInOpponentsMovePhaseForOneForce() {
        var scn = GetScenario();

        var seeker = scn.GetLSCard("seeker");
        var farm = scn.GetLSCard("farm");
        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(marketplace, seeker);
        scn.MoveCardsToOpponentLocation(marketplace, seeker);

        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(seeker, "Move"));

        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSPass();
        int forcePile = scn.GetLSForcePileCount();
        scn.LSMoveCard(seeker, farm);
        scn.PassAllResponses();
        assertAtLocation(farm, seeker);
        assertEquals(forcePile - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void MottiSeekerMakesOnlyOneCharacterLost() {
        var scn = GetScenario();

        var seeker = scn.GetLSCard("seeker");
        var pilot = scn.GetDSCard("pilot");
        var pilot2 = scn.GetDSCard("pilot2");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var farm = scn.GetLSCard("farm");
        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(marketplace, seeker);
        scn.MoveCardsToOpponentLocation(marketplace, seeker);
        scn.MoveCardsToLocation(farm, pilot, pilot2, trooper, vader);
        scn.LSActivateForceCheat(1);

        scn.SkipToPhase(Phase.MOVE);
        scn.DSPass();
        scn.LSMoveCard(seeker, farm);
        scn.PassAllResponses();

        // no choice to ignore: a pilot of ability < 3 is taken at once
        assertTrue(scn.LSDecisionAvailable("Choose character to make lost"));
        assertTrue(scn.LSHasCardChoicesAvailable(pilot, pilot2));
        assertTrue(scn.LSHasCardChoicesNotAvailable(trooper, vader));
        scn.LSChooseCard(pilot);

        // the player whose turn it is orders the two cards going to the Lost Piles
        scn.DSChooseCard(pilot);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, pilot, seeker);
        assertAtLocation(farm, pilot2, trooper, vader);
        assertTrue(scn.AwaitingDSMovePhaseActions());
    }
}
