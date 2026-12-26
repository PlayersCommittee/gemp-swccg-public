package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_043_Tests {
    private static final StartingSetup WellHandleThisObjective = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "13_046"); // We'll Handle This / Duel Of The Fates
                put("core", "13_032"); // Naboo: Theed Palace Generator Core
                put("generator", "13_031"); // Naboo: Theed Palace Generator
                put("strength", "13_024"); // Inner Strength
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            if (scn.LSDecisionAvailable("On which side")) {
                scn.LSChoose("Left");
            }
        }
    };

    protected VirtualTableScenario GetScenario() {
        return GetScenario(StartingSetup.DefaultLSGroundLocation);
    }

    protected VirtualTableScenario GetScenario(StartingSetup lightSideStart) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yoda", "4_002");
                    put("stick", "4_043");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("maul", "11_054");
                }},
                10,
                10,
                lightSideStart,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void DeployGimerStickOnYoda(VirtualTableScenario scn) {
        scn.LSPlayCard(scn.GetLSCard("stick"), "Deploy on Yoda");
        scn.LSChooseCard(scn.GetLSCard("yoda"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("yoda"), scn.GetLSCard("stick")));
    }

    @Test
    public void YodasGimerStickAllowsYouToInitiateBattleWhereDagobahYodaPresent() {
        var scn = GetScenario();

        var yoda = scn.GetLSCard("yoda");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLSHand(scn.GetLSCard("stick"));
        scn.MoveCardsToLocation(site, yoda, trooper);

        scn.SkipToLSTurn(Phase.DEPLOY);
        DeployGimerStickOnYoda(scn);

        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(site));
    }

    @Test
    public void YodasGimerStickDoesNotAllowOpponentToInitiateBattleWhereDagobahYodaPresent() {
        var scn = GetScenario();

        var yoda = scn.GetLSCard("yoda");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLSHand(scn.GetLSCard("stick"));
        scn.MoveCardsToLocation(site, yoda, trooper);

        scn.SkipToLSTurn(Phase.DEPLOY);
        DeployGimerStickOnYoda(scn);

        scn.SkipToDSTurn(Phase.BATTLE);
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertFalse(scn.DSCanInitiateBattle(site));
    }

    @Test
    public void YodasGimerStickDoesNotSupersedeDuelOfTheFates() {
        //test1: Duel Of The Fates is the only thing left that prevents the battle
        var scn = GetScenario(WellHandleThisObjective);

        var yoda = scn.GetLSCard("yoda");
        var generator = scn.GetLSCard("generator");
        var trooper = scn.GetDSCard("trooper");
        var maul = scn.GetDSCard("maul");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLSHand(scn.GetLSCard("stick"));
        scn.MoveCardsToLocation(site, yoda, trooper);
        scn.MoveCardsToLocation(generator, maul);

        scn.SkipToLSTurn(Phase.DEPLOY);
        DeployGimerStickOnYoda(scn);
        assertTrue(scn.GetLSCard("objective").isFlipped());

        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.AwaitingLSBattlePhaseActions());
        assertFalse(scn.LSCanInitiateBattle(site)); //test1
    }
}
