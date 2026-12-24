package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

public class Card_201_033_Tests {
    protected VirtualTableScenario GetScenario(String lsStartingLocation) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("atho", "12_037");
                }},
                new HashMap<>() {{
                    put("adtftr1", "201_033");
                    put("adtftr2", "201_033");
                }},
                20,
                20,
                StartingSetup.LSStartingLocation(lsStartingLocation),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ADarkTimeForTheRebellionVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario("1_138");
        var card = scn.GetDSCard("adtftr1").getBlueprint();

        assertEquals("A Dark Time For The Rebellion", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_1);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ADarkTimeForTheRebellionVLosesOneForceWhenPlayedIfMassassiThroneRoomWasStartingLocation() {
        var scn = GetScenario("1_138");
        var adtftr = scn.GetDSCard("adtftr1");

        scn.StartGame();
        scn.MoveCardsToDSHand(adtftr);
        scn.SkipToDSTurn(Phase.CONTROL);
        int lostPile = scn.GetLSLostPileCount();
        scn.DSPlayCard(adtftr, "Activate");
        PassResponsesAndPayForceLoss(scn);

        assertEquals(lostPile + 1, scn.GetLSLostPileCount());
        assertInZone(Zone.USED_PILE, adtftr);
    }

    @Test
    public void ADarkTimeForTheRebellionVLosesNoForceIfStartingLocationWasNotMassassiThroneRoom() {
        var scn = GetScenario("1_128");
        var adtftr = scn.GetDSCard("adtftr1");

        scn.StartGame();
        scn.MoveCardsToDSHand(adtftr);
        scn.SkipToDSTurn(Phase.CONTROL);
        int lostPile = scn.GetLSLostPileCount();
        scn.DSPlayCard(adtftr, "Activate");
        PassResponsesAndPayForceLoss(scn);

        assertEquals(lostPile, scn.GetLSLostPileCount());
        assertInZone(Zone.USED_PILE, adtftr);
    }

    @Test
    public void ADarkTimeForTheRebellionVLosesOnlyOneForceWhenGrabbedAfterTheForceLoss() {
        var scn = GetScenario("1_138");
        PlaySecondCopyWithFirstCopyGrabbed(scn);

        int lostPile = scn.GetLSLostPileCount();
        assertTrue(scn.DSActionAvailable("lose 1 Force"));
        scn.DSChooseAction("lose 1 Force");
        PassResponsesAndPayForceLoss(scn);

        assertTrue(scn.IsStackedOn(scn.GetLSCard("atho"), scn.GetDSCard("adtftr2")));
        assertEquals(lostPile + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void ADarkTimeForTheRebellionVStillLosesOneForceWhenGrabbedBeforeTheForceLoss() {
        var scn = GetScenario("1_138");
        PlaySecondCopyWithFirstCopyGrabbed(scn);

        int lostPile = scn.GetLSLostPileCount();
        assertTrue(scn.DSActionAvailable("'Grab'"));
        scn.DSChooseAction("'Grab'");
        PassResponsesAndPayForceLoss(scn);

        assertTrue(scn.IsStackedOn(scn.GetLSCard("atho"), scn.GetDSCard("adtftr2")));
        assertEquals(lostPile + 1, scn.GetLSLostPileCount());
    }

    /** Dark plays a second copy while A Tragedy Has Occurred must 'grab' it; ends with Dark ordering the two required responses. */
    private void PlaySecondCopyWithFirstCopyGrabbed(VirtualTableScenario scn) {
        var atho = scn.GetLSCard("atho");
        var adtftr2 = scn.GetDSCard("adtftr2");

        scn.StartGame();
        scn.MoveCardsToDSHand(adtftr2);
        scn.MoveCardsToLSSideOfTable(atho);
        scn.StackCardsOn(atho, scn.GetDSCard("adtftr1"));
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(adtftr2, "Activate");
        scn.PassForceUseResponses();
    }

    private void PassResponsesAndPayForceLoss(VirtualTableScenario scn) {
        while (!scn.AwaitingLSControlPhaseActions()) {
            if (scn.AwaitingLSForceLossPayment()) {
                scn.LSPayForceLossFromReserveDeck();
            }
            else {
                scn.PassResponses();
            }
        }
    }
}
