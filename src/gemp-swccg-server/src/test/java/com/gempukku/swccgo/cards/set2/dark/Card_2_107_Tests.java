package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetingReason;
import java.util.Collections;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_107_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("qam", "210_024"); // Quite A Mercenary (V)
                    put("luke", "1_019");
                    put("caller", "1_034");
                }},
                new HashMap<>()
                {{
                    put("u3po", "2_107"); // U-3PO (Yoo-Threepio)
                    put("ohSwitchOff", "3_130"); // Oh, Switch Off
                    put("eg6", "1_175"); // EG-6 (Eegee-Six)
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

    private void BreakU3POCover(VirtualTableScenario scn) {
        var qam = scn.GetLSCard("qam");
        var u3po = scn.GetDSCard("u3po");
        var ohSwitchOff = scn.GetDSCard("ohSwitchOff");
        var site = scn.GetLSStartingLocation();

        scn.MoveCardsToLSHand(qam);
        scn.MoveCardsToDSHand(u3po, ohSwitchOff);

        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(u3po);
        scn.DSChooseCard(site);
        scn.PassAllResponses();

        assertTrue(u3po.isUndercover());
        assertEquals(scn.DS, u3po.getOwner());

        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSCardPlayAvailable(qam, "Break a spy's cover"));
        scn.LSPlayCard(qam, "Break a spy's cover");
        assertTrue(scn.LSHasCardChoiceAvailable(u3po));
        scn.LSChooseCard(u3po);
        scn.PassAllResponses();

        assertFalse(u3po.isUndercover());
    }

    @Test
    public void U3POStealTargetingUsesActingPlayerRatherThanSourceOwner() {
        var scn = GetScenario();
        var source = scn.GetDSCard("u3po");
        var target = scn.GetDSCard("eg6");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), source, target);
        var reasons = Collections.singleton(TargetingReason.TO_BE_STOLEN);
        assertTrue(scn.game().getModifiersQuerying().canBeTargetedBy(scn.gameState(), target, source, null, reasons, scn.LS));
        assertFalse(scn.game().getModifiersQuerying().canBeTargetedBy(scn.gameState(), target, source, null, reasons, scn.DS));
        assertTrue(scn.game().getModifiersQuerying().canBeTargetedBy(scn.gameState(), source, source, null, reasons, scn.LS));
        assertFalse(scn.game().getModifiersQuerying().canBeTargetedBy(scn.gameState(), source, source, null, reasons, scn.DS));
    }

    @Test
    public void U3POStealingHelpersRejectOwnDeviceBeforeOfferingAction() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var caller = scn.GetLSCard("caller");
        var u3po = scn.GetDSCard("u3po");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, u3po);
        scn.AttachCardsTo(luke, caller);
        assertFalse(Filters.canStealAndCarry(caller).accepts(scn.game(), luke));
        assertTrue(Filters.canStealAndCarry(caller).accepts(scn.game(), u3po));
        assertFalse(Filters.canBeStolenBy(luke, Filters.sameCardId(luke)).accepts(scn.game(), caller));
        assertTrue(Filters.canBeStolenBy(u3po, Filters.sameCardId(u3po)).accepts(scn.game(), caller));
    }

    @Test
    public void U3POStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("u3po").getBlueprint();

        assertEquals("U-3PO (Yoo-Threepio)", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.DROID);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.PROTOCOL);
        }});
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
    }

    @Test
    public void U3POStealMayBeCanceledByOhSwitchOffAfterCoverBroken() {
        var scn = GetScenario();
        var u3po = scn.GetDSCard("u3po");
        var ohSwitchOff = scn.GetDSCard("ohSwitchOff");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        BreakU3POCover(scn);

        assertTrue(scn.LSDecisionAvailable("steal"));
        scn.LSChooseYes();

        assertTrue(scn.DSDecisionAvailable("Optional responses"));
        assertTrue(scn.DSCardPlayAvailable(ohSwitchOff));
        scn.DSPlayCard(ohSwitchOff);
        scn.PassAllResponses();

        assertEquals(scn.DS, u3po.getOwner());
        assertTrue(scn.CardsAtLocation(site, u3po));
    }

    @Test
    public void U3POIsStolenAfterCoverBrokenWhenOhSwitchOffNotPlayed() {
        var scn = GetScenario();
        var u3po = scn.GetDSCard("u3po");
        var ohSwitchOff = scn.GetDSCard("ohSwitchOff");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        BreakU3POCover(scn);

        assertTrue(scn.LSDecisionAvailable("steal"));
        scn.LSChooseYes();

        assertTrue(scn.DSCardPlayAvailable(ohSwitchOff));
        scn.PassAllResponses();

        assertEquals(scn.LS, u3po.getOwner());
        assertTrue(scn.CardsAtLocation(site, u3po));
    }

    @Test
    public void U3PORemainsWithOwnerWhenOpponentDeclinesToStealAfterCoverBroken() {
        var scn = GetScenario();

        var u3po = scn.GetDSCard("u3po");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        BreakU3POCover(scn);
        assertTrue(scn.LSDecisionAvailable("steal"));
        scn.LSChooseNo();
        scn.PassAllResponses();

        assertEquals(scn.DS, u3po.getOwner());
        assertTrue(scn.CardsAtLocation(site, u3po));
    }
}
