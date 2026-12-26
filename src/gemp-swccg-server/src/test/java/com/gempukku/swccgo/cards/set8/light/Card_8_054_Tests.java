package com.gempukku.swccgo.cards.set8.light;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.MayNotInitiateBattleAtLocationModifier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class Card_8_054_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hwga", "8_54");
                    put("luke", "1_19");
                    put("c3po", "1_5");
                    put("r2", "2_14");
                    put("trap", "5_55");
                    put("wolfman", "1_30");
                    put("blaster", "1_153");
                    put("farm", "1_132");
                }},
                new HashMap<>() {{
                    put("counterattack", "8_138");
                    put("vader", "1_168");
                    put("st", "1_194");
                    put("retwin", "5_93");
                    put("speederbike", "8_169");
                    put("bikerscout", "8_92");
                    put("sense", "1_267");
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

    private void SetupSiteBattle(VirtualTableScenario scn, PhysicalCardImpl... extra) {
        var site = scn.GetLSStartingLocation();
        var luke = scn.GetLSCard("luke");
        var st = scn.GetDSCard("st");
        scn.MoveCardsToLSHand(scn.GetLSCard("hwga"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, st);
        if (extra != null) {
            for (PhysicalCardImpl card : extra) {
                if (card != null) {
                    scn.MoveCardsToLocation(site, card);
                }
            }
        }
    }

    private void FinishBattlePayingDamage(VirtualTableScenario scn) {
        scn.SkipToDamageSegment(false);
        if (scn.AwaitingLSBattleDamagePayment()) {
            scn.LSPayRemainingBattleDamageFromReserveDeck();
        }
        if (scn.AwaitingDSBattleDamagePayment()) {
            scn.DSPayRemainingBattleDamageFromReserveDeck();
        }
        scn.PassDamageSegmentActions();
    }

    private void PlayHwgaAndStartRebattle(VirtualTableScenario scn) {
        var hwga = scn.GetLSCard("hwga");
        assertTrue(scn.LSCardPlayAvailable(hwga));
        scn.LSPlayCard(hwga);
        scn.PassAllResponses();
        scn.PassForceUseResponses();
        scn.PassBattleStartResponses();
    }

    @Test
    public void HereWeGoAgainStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hwga").getBlueprint();

        assertEquals("Here We Go Again", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void HereWeGoAgainPlayableWhenOpponentInitiatedBattleJustEnded() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var luke = scn.GetLSCard("luke");
        var st = scn.GetDSCard("st");
        SetupSiteBattle(scn);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        FinishBattlePayingDamage(scn);

        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("hwga")));
        PlayHwgaAndStartRebattle(scn);

        assertNotNull(scn.gameState().getBattleState());
        assertEquals(scn.LS, scn.gameState().getBattleState().getPlayerInitiatedBattle());
        assertTrue(scn.IsParticipatingInBattle(luke, st));
        assertTrue(scn.GetLSCard("hwga").getZone() == Zone.LOST_PILE || scn.GetLSCard("hwga").getZone() == Zone.VOID);
    }

    @Test
    public void HereWeGoAgainNotPlayableIfYouInitiatedTheBattleThatJustEnded() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        SetupSiteBattle(scn);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        FinishBattlePayingDamage(scn);

        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("hwga")));
    }

    @Test
    public void HereWeGoAgainNotPlayableIfOriginalBattleWasCanceled() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var trap = scn.GetLSCard("trap");
        SetupSiteBattle(scn);
        scn.MoveCardsToLSHand(trap);

        scn.SkipToDSTurn(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(site));
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(scn.LSCardPlayAvailable(trap, "Cancel battle"));
        scn.LSPlayCard(trap, "Cancel battle");
        scn.PassAllResponses();
        scn.PassForceUseResponses();

        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("hwga")));
    }

    @Test
    public void HereWeGoAgainInitiateBattleCostIsPaid() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        SetupSiteBattle(scn);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        FinishBattlePayingDamage(scn);

        int before = scn.GetLSForcePileCount();
        assertTrue(before >= 1);
        PlayHwgaAndStartRebattle(scn);
        assertEquals(before - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void HereWeGoAgainDroidPresentAddsOneBattleDestinyAutomatically() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var r2 = scn.GetLSCard("r2");
        SetupSiteBattle(scn, r2);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        FinishBattlePayingDamage(scn);
        PlayHwgaAndStartRebattle(scn);

        scn.SkipToPowerSegment();
        // Luke ability 4 = 1 destiny, HWGA droid = +1 automatic
        assertEquals(2, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void HereWeGoAgainC3POPresentAddsTwoBattleDestinyTotalNotThree() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var c3po = scn.GetLSCard("c3po");
        var r2 = scn.GetLSCard("r2");
        SetupSiteBattle(scn, c3po, r2);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        FinishBattlePayingDamage(scn);
        PlayHwgaAndStartRebattle(scn);

        scn.SkipToPowerSegment();
        // Luke ability 4 = 1, HWGA C-3PO = 2 total (not 1+2)
        assertEquals(3, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void HereWeGoAgainLoserIgnoresBattleDamageThisBattle() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        SetupSiteBattle(scn);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        FinishBattlePayingDamage(scn);
        PlayHwgaAndStartRebattle(scn);

        scn.SkipToDamageSegment(false);
        // Luke (3) vs Stormtrooper (1) => DS would take BD if not ignored
        assertEquals(0, scn.GetUnpaidDSBattleDamage());
        assertEquals(0, scn.GetUnpaidLSBattleDamage());
    }

    @Test
    public void HereWeGoAgainMayNotHideFromThisBattle() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var retwin = scn.GetDSCard("retwin");
        SetupSiteBattle(scn, retwin);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        FinishBattlePayingDamage(scn);
        PlayHwgaAndStartRebattle(scn);

        // LS initiated the re-battle, so LS weapons segment is first; pass it so DS Hide can be checked.
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(retwin, "Hide"));
    }

    @Test
    public void HereWeGoAgainMayNotInitiateStillBlocks() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        SetupSiteBattle(scn);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        FinishBattlePayingDamage(scn);

        scn.game().getModifiersEnvironment().addUntilEndOfTurnModifier(
                new MayNotInitiateBattleAtLocationModifier(site, site));

        assertFalse(com.gempukku.swccgo.cards.GameConditions.canInitiateBattleAtLocation(
                scn.LS, scn.game(), site, false, true, false, true));
    }

    @Test
    public void HereWeGoAgainThenCounterattackTripleChainBattlesSameTurn() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var luke = scn.GetLSCard("luke");
        var st = scn.GetDSCard("st");
        var counterattack = scn.GetDSCard("counterattack");
        SetupSiteBattle(scn);
        scn.MoveCardsToDSHand(counterattack);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        FinishBattlePayingDamage(scn);
        PlayHwgaAndStartRebattle(scn);
        assertTrue(scn.IsParticipatingInBattle(luke, st));

        FinishBattlePayingDamage(scn);
        scn.DSActivateForceCheat(2);
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(counterattack)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSPlayCard(counterattack);
        scn.PassAllResponses();
        scn.PassForceUseResponses();
        scn.PassBattleStartResponses();

        assertNotNull(scn.gameState().getBattleState());
        assertEquals(scn.DS, scn.gameState().getBattleState().getPlayerInitiatedBattle());
        assertTrue(scn.IsParticipatingInBattle(luke, st));
    }

    @Test
    public void HereWeGoAgainWithoutDroidAddsNoBattleDestiny() {
        var scn = GetScenario();
        SetupSiteBattle(scn);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        FinishBattlePayingDamage(scn);
        PlayHwgaAndStartRebattle(scn);

        scn.SkipToPowerSegment();
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void HereWeGoAgainNotPlayableWithoutForceToInitiateBattle() {
        var scn = GetScenario();
        SetupSiteBattle(scn);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.LSUseForceCheat(scn.GetLSForcePileCount());
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        FinishBattlePayingDamage(scn);

        assertTrue(scn.AwaitingLSBattlePhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("hwga")));
    }

    @Test
    public void HereWeGoAgainWeaponFiredInFirstBattleMayFireAgain() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var blaster = scn.GetLSCard("blaster");
        SetupSiteBattle(scn, scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), blaster);
        scn.LSActivateForceCheat(6);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.DSPass();
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(blaster, "Fire");
        scn.LSChooseCard(scn.GetDSCard("st"));
        scn.PassAllResponses();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(blaster, "Fire"));
        FinishBattlePayingDamage(scn);

        PlayHwgaAndStartRebattle(scn);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertTrue(scn.LSCardActionAvailable(blaster, "Fire"));
    }

    @Test
    public void HereWeGoAgainSensedDoesNotStartBattle() {
        var scn = GetScenario();
        var sense = scn.GetDSCard("sense");
        SetupSiteBattle(scn, scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(sense);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        FinishBattlePayingDamage(scn);
        scn.LSPlayCard(scn.GetLSCard("hwga"));
        scn.PrepareDSDestiny(0);
        scn.DSPlayCard(sense);
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, scn.GetLSCard("hwga"));
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void HereWeGoAgainLetsOnlyOpponentReactToNewBattle() {
        var scn = GetScenario();
        var marketplace = scn.GetDSStartingLocation();
        var farm = scn.GetLSCard("farm");
        var wolfman = scn.GetLSCard("wolfman");
        var speederbike = scn.GetDSCard("speederbike");
        var bikerscout = scn.GetDSCard("bikerscout");

        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("hwga"));
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("luke"), scn.GetDSCard("st"));
        scn.MoveCardsToLocation(farm, wolfman, speederbike);
        scn.BoardAsPilot(speederbike, bikerscout);
        scn.LSActivateForceCheat(3);
        scn.DSActivateForceCheat(3);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        // first battle: Light Side may 'react', Dark Side may not
        assertTrue(scn.LSCardActionAvailable(wolfman, "react"));
        scn.LSPass();
        FinishBattlePayingDamage(scn);

        scn.LSPlayCard(scn.GetLSCard("hwga"));
        scn.PassCardAndForceUseResponses();
        assertTrue(scn.DSCardActionAvailable(speederbike, "react"));
        scn.DSUseCardAction(speederbike, "react");
        scn.DSChooseCard(marketplace);
        scn.PassAllResponses();
        // no further movement (such as disembarking) after the 'react'
        scn.DSPass();
        scn.PassAllResponses();

        assertTrue(scn.IsParticipatingInBattle(speederbike, bikerscout));
        assertAtLocation(farm, wolfman);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }
}
