package com.gempukku.swccgo.rules.persona;

import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PersonaTests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tamtel", "6_042");
                    put("leia", "1_17");
                    put("boushh", "110_001");
                    put("luke", "1_019");
                    put("lukeJediKnight", "9_024");
                    put("hanChewieFalcon", "13_021");
                    put("goldSquadron1", "9_068");
                    put("tibrin", "6_087");
                    put("wedge", "2_023"); //Wedge Antilles
                }},
                new HashMap<>() {{
                    put("dsLando", "5_099");
                }},
                40,
                40,
                StartingSetup.LSStartingLocation("6_082"),
                StartingSetup.DSStartingLocation("5_166"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void DeployInDeployPhase(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl location) {
        assertTrue(scn.LSDeployAvailable(card));
        scn.LSDeployCard(card);
        scn.LSChooseCard(location);
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    @Test
    public void OpponentMayNotDeploySamePersonaDifferentTitleSameTurn() {
        var scn = GetScenario();
        var tamtel = scn.GetLSCard("tamtel");
        var dsLando = scn.GetDSCard("dsLando");

        scn.MoveCardsToLSHand(tamtel);
        scn.MoveCardsToDSHand(dsLando);
        scn.StartGame();
        scn.LSActivateForceCheat(10);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.game().getModifiersQuerying().isPlayingCardTitleTurnLimitReached(scn.gameState(), dsLando));

        DeployInDeployPhase(scn, tamtel, scn.GetLSStartingLocation());
        assertTrue(scn.game().getModifiersQuerying().isPlayingCardTitleTurnLimitReached(scn.gameState(), dsLando));
    }

    @Test
    public void PersonaPlayedThisTurnMayNotDeployAgainUnderOtherTitleUntilNextTurn() {
        //test1: both versions may deploy before either is played
        //test2: after one version has left the table, neither version may deploy that turn
        //test3: other version may deploy on next turn
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var boushh = scn.GetLSCard("boushh");

        scn.MoveCardsToLSHand(leia, boushh);
        scn.StartGame();
        scn.LSActivateForceCheat(10);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(leia)); //test1
        assertTrue(scn.LSDeployAvailable(boushh)); //test1

        DeployInDeployPhase(scn, leia, scn.GetLSStartingLocation());
        scn.MoveCardsToLSHand(leia);
        scn.LSPass();
        scn.DSPass();
        assertTrue(scn.AwaitingLSBattlePhaseActions());

        assertTrue(scn.game().getModifiersQuerying().isPlayingCardTitleTurnLimitReached(scn.gameState(), leia)); //test2
        assertTrue(scn.game().getModifiersQuerying().isPlayingCardTitleTurnLimitReached(scn.gameState(), boushh)); //test2

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(boushh)); //test3
    }

    @Test
    public void PersonaOfStarshipMayNotDeployAgainUnderOtherTitleSameTurn() {
        //Han, Chewie, And The Falcon and Gold Squadron 1 are both Millennium Falcon
        var scn = GetScenario();
        var hanChewieFalcon = scn.GetLSCard("hanChewieFalcon");
        var goldSquadron1 = scn.GetLSCard("goldSquadron1");
        var tibrin = scn.GetLSCard("tibrin");

        scn.MoveCardsToLSHand(hanChewieFalcon, goldSquadron1, scn.GetLSCard("wedge"));
        scn.StartGame();
        scn.MoveLocationToTable(tibrin);
        scn.LSActivateForceCheat(18);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(goldSquadron1));

        DeployInDeployPhase(scn, hanChewieFalcon, tibrin);
        assertFalse(scn.LSDeployAvailable(goldSquadron1));
    }

    @Test
    public void PersonaReplacementStillAllowedTheTurnThatPersonaIsDeployed() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var lukeJediKnight = scn.GetLSCard("lukeJediKnight");

        scn.MoveCardsToLSHand(luke, lukeJediKnight);
        scn.StartGame();
        scn.LSActivateForceCheat(10);
        scn.SkipToLSTurn(Phase.DEPLOY);

        DeployInDeployPhase(scn, luke, scn.GetLSStartingLocation());
        assertFalse(scn.LSDeployAvailable(lukeJediKnight));
        assertTrue(scn.LSCardActionAvailable(lukeJediKnight, "Persona replace"));
    }
}
