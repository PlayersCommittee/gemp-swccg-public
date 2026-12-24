package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lorSanTekka", "204_007");
                    put("poe", "204_008");
                    put("bay94", "1_129");
                    put("echoBay", "3_059");
                    put("corridor", "5_084"); //Cloud City: Upper Plaza Corridor
                    put("plaza", "7_113"); //Cloud City: Downtown Plaza
                }},
                new HashMap<>() {{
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
    public void LorSanTekkaMayHaveCharacterMakeRegularMoveUsingDockingBayTransit() {
        var scn = GetScenario();

        var lorSanTekka = scn.GetLSCard("lorSanTekka");
        var poe = scn.GetLSCard("poe");
        var bay94 = scn.GetLSCard("bay94");
        var echoBay = scn.GetLSCard("echoBay");

        scn.StartGame();

        scn.MoveLocationToTable(bay94);
        scn.MoveLocationToTable(echoBay);
        scn.MoveCardsToLocation(bay94, lorSanTekka, poe);

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(lorSanTekka, "Have a character make a regular move");
        scn.LSChooseCard(poe);
        scn.LSChoose("Docking bay transit");
        scn.PassAllResponses();

        assertAtLocation(echoBay, poe);
        assertAtLocation(bay94, lorSanTekka);
    }

    @Test
    public void LorSanTekkaMayHaveCharacterMakeRegularMoveUsingLocationText() {
        var scn = GetScenario();

        var lorSanTekka = scn.GetLSCard("lorSanTekka");
        var poe = scn.GetLSCard("poe");
        var corridor = scn.GetLSCard("corridor");
        var plaza = scn.GetLSCard("plaza");

        scn.StartGame();

        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(corridor, lorSanTekka, poe);

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(lorSanTekka, "Have a character make a regular move");
        scn.LSChooseCard(poe);
        scn.LSChoose("Move from here to other Cloud City site");
        scn.LSChooseCard(plaza);
        scn.PassAllResponses();

        assertAtLocation(plaza, poe);
        assertAtLocation(corridor, lorSanTekka);
    }

    @Test
    public void LorSanTekkaDoesNotAllowOtherActionsUsingLocationTextDuringControlPhase() {
        var scn = GetScenario();

        var poe = scn.GetLSCard("poe");
        var corridor = scn.GetLSCard("corridor");
        var plaza = scn.GetLSCard("plaza");

        scn.StartGame();

        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(corridor, scn.GetLSCard("lorSanTekka"), poe);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(corridor, "Move"));
    }
}
