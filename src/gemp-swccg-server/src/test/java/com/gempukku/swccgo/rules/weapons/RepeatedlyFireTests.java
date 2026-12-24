package com.gempukku.swccgo.rules.weapons;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RepeatedlyFireTests {
    protected VirtualTableScenario GetGeneratorCoreScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                    put("luke", "108_003");
                    put("blasterDeflection", "6_61");
                    put("generatorCore", "13_32");
                }},
                new HashMap<>() {{
                    put("evazan", "1_172");
                    put("sawedOff", "7_320");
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
    public void DrEvazanSawedOffBlasterMayFireRepeatedlyAfterGeneratorCoreUsedPileDivert() {
        var scn = GetGeneratorCoreScenario();

        var trooper1 = scn.GetLSCard("trooper1");
        var trooper2 = scn.GetLSCard("trooper2");
        var generatorCore = scn.GetLSCard("generatorCore");

        var evazan = scn.GetDSCard("evazan");
        var sawedOff = scn.GetDSCard("sawedOff");

        scn.StartGame();
        scn.MoveLocationToTable(generatorCore);
        scn.MoveCardsToLocation(generatorCore, evazan, trooper1, trooper2);
        scn.AttachCardsTo(evazan, sawedOff);

        scn.DSActivateForceCheat(10);
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(7);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(generatorCore);
        scn.PassAllResponses();

        assertTrue(scn.DSCardActionAvailable(sawedOff, "Fire"));
        scn.DSUseCardAction(sawedOff, "Fire");
        scn.DSChooseCard(trooper1);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_USED_PILE, trooper1.getZone());
        assertTrue(scn.DSDecisionAvailable("repeatedly fire"));
        scn.DSChooseYes();

        scn.DSChooseCard(trooper2);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_USED_PILE, trooper2.getZone());
    }

    @Test
    public void DrEvazanSawedOffBlasterMayFireRepeatedlyAfterMissWhenForceRemains() {
        var scn = GetGeneratorCoreScenario();

        var trooper1 = scn.GetLSCard("trooper1");
        var trooper2 = scn.GetLSCard("trooper2");
        var generatorCore = scn.GetLSCard("generatorCore");

        var evazan = scn.GetDSCard("evazan");
        var sawedOff = scn.GetDSCard("sawedOff");

        scn.StartGame();
        scn.MoveLocationToTable(generatorCore);
        scn.MoveCardsToLocation(generatorCore, evazan, trooper1, trooper2);
        scn.AttachCardsTo(evazan, sawedOff);

        scn.DSActivateForceCheat(10);
        scn.PrepareDSDestiny(0);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(generatorCore);
        scn.PassAllResponses();

        scn.DSUseCardAction(sawedOff, "Fire");
        scn.DSChooseCard(trooper1);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();

        assertFalse(trooper1.isHit());
        assertEquals(Zone.AT_LOCATION, trooper1.getZone());
        assertTrue(scn.DSDecisionAvailable("repeatedly fire"));
        scn.PrepareDSDestiny(7);
        scn.DSChooseYes();

        scn.DSChooseCard(trooper1);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_USED_PILE, trooper1.getZone());
    }

    @Test
    public void BlasterDeflectionCancelDoesNotOfferRepeatedlyFire() {
        var scn = GetGeneratorCoreScenario();

        var luke = scn.GetLSCard("luke");
        var trooper2 = scn.GetLSCard("trooper2");
        var blasterDeflection = scn.GetLSCard("blasterDeflection");
        var site = scn.GetLSStartingLocation();

        var evazan = scn.GetDSCard("evazan");
        var sawedOff = scn.GetDSCard("sawedOff");

        scn.StartGame();
        scn.MoveCardsToLocation(site, evazan, luke, trooper2);
        scn.AttachCardsTo(evazan, sawedOff);
        scn.MoveCardsToHand(blasterDeflection);

        scn.DSActivateForceCheat(8);
        scn.PrepareDSDestiny(7);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();

        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertTrue(scn.DSCardActionAvailable(sawedOff, "Fire"));
        scn.DSUseCardAction(sawedOff, "Fire");
        scn.DSChooseCard(luke);
        scn.LSPass(); // Use Force - Optional responses
        scn.DSPass();
        assertTrue(scn.LSPlayUsedInterruptAvailable(blasterDeflection));
        scn.LSPlayUsedInterrupt(blasterDeflection);
        scn.PassAllResponses();

        assertFalse(scn.DSDecisionAvailable("repeatedly fire"));
    }
}
