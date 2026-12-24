package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("imi", "200_053");
                }},
                new HashMap<>() {{
                    put("freeze", "204_049");
                }},
                15,
                15,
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
    public void ForceFreezeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("freeze").getBlueprint();
        assertEquals("Force Freeze", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_4);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_VII);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ForceFreezePlayedAfterImpressiveMostImpressiveTakesFirstTwoWeaponsActions() {
        var scn = GetScenario();
        var freeze = scn.GetDSCard("freeze");
        var imi = scn.GetLSCard("imi");
        initiateBattle(scn, true);

        playAndPassResponses(scn, imi);
        playAndPassResponses(scn, freeze);
        scn.PassAllResponses();

        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        scn.DSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void ForceFreezePlayedBeforeImpressiveMostImpressiveLosesTheFirstWeaponsActions() {
        var scn = GetScenario();
        var freeze = scn.GetDSCard("freeze");
        var imi = scn.GetLSCard("imi");
        initiateBattle(scn, true);

        scn.LSPass();
        playAndPassResponses(scn, freeze);
        playAndPassResponses(scn, imi);
        scn.PassAllResponses();

        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        scn.DSPass();
        assertFalse(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void ForceFreezeAloneTakesFirstTwoWeaponsActionsIfYouInitiated() {
        var scn = GetScenario();
        initiateBattle(scn, true);

        scn.LSPass();
        playAndPassResponses(scn, scn.GetDSCard("freeze"));
        scn.PassAllResponses();

        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        scn.DSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void ForceFreezeAloneTakesOnlyTheFirstWeaponsActionIfOpponentInitiated() {
        var scn = GetScenario();
        initiateBattle(scn, false);

        playAndPassResponses(scn, scn.GetDSCard("freeze"));
        scn.PassAllResponses();

        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void ImpressiveMostImpressiveAloneTakesFirstWeaponsAction() {
        var scn = GetScenario();
        initiateBattle(scn, true);

        playAndPassResponses(scn, scn.GetLSCard("imi"));
        scn.PassAllResponses();

        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    private void initiateBattle(VirtualTableScenario scn, boolean dsInitiates) {
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetDSFiller(1));
        scn.MoveCardsToLSHand(scn.GetLSCard("imi"));
        scn.MoveCardsToDSHand(scn.GetDSCard("freeze"));
        if (dsInitiates) {
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSUseCardAction(site, "Initiate battle");
        }
        else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSUseCardAction(site, "Initiate battle");
        }
        scn.PassForceUseResponses();
    }

    private void playAndPassResponses(VirtualTableScenario scn, PhysicalCardImpl interrupt) {
        if (interrupt.getOwner().equals(VirtualTableScenario.LS)) {
            scn.LSPlayCard(interrupt);
        }
        else {
            scn.DSPlayCard(interrupt);
        }
        scn.PassCardPlayResponses();
        scn.PassResponses("PUT_IN_CARD_PILE_FROM_OFF_TABLE");
    }
}
