package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_057_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("anakin", "216_021");
                }},
                new HashMap<>() {{
                    put("xizor", "10_045");
                    put("bounty", "206_012");
                }},
                10,
                10,
                StartingSetup.LSStartingLocation("200_057"),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CoruscantNightClubCountsAbilityOfCharacterThatMayNotBeExcludedFromBattle() {
        var scn = GetScenario();

        var anakin = scn.GetLSCard("anakin");
        var trooper = scn.GetLSFiller(1);
        var xizor = scn.GetDSCard("xizor");
        var bounty = scn.GetDSCard("bounty");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(site, anakin, trooper, xizor);
        scn.AttachCardsTo(anakin, bounty); //may not battle this turn

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertTrue(scn.IsParticipatingInBattle(anakin));
        scn.SkipToPowerSegment();
        scn.DSChooseNo(); //Xizor's battle destiny

        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        //Xizor requires ability of 6 or more, which only Anakin provides
        assertTrue(scn.LSDecisionAvailable("battle destiny?"));
    }

    @Test
    public void CoruscantNightClubDoesNotCountAbilityOfCharacterThatMayNotBattleAtOtherSite() {
        var scn = GetScenario();

        var anakin = scn.GetLSCard("anakin");
        var trooper = scn.GetLSFiller(1);
        var xizor = scn.GetDSCard("xizor");
        var bounty = scn.GetDSCard("bounty");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(site, anakin, trooper, xizor);
        scn.AttachCardsTo(anakin, bounty); //may not battle this turn

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(trooper));
        assertFalse(scn.IsParticipatingInBattle(anakin));
        scn.SkipToPowerSegment();
        scn.DSChooseNo(); //Xizor's battle destiny

        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        assertFalse(scn.LSDecisionAvailable("battle destiny?"));
    }
}
