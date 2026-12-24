package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_156_Tests {

    protected VirtualTableScenario GetMayNotDeployScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("war_room", "1_139");
                }},
                new HashMap<>() {{
                    put("surprise", "5_156");
                    put("presence", "1_227");
                    put("marketplace", "12_176");
                }},
                10,
                10,
                StartingSetup.LSStartingLocation("211_32"), //Yavin 4 (V)
                StartingSetup.DSStartingLocation("1_290"), //Tatooine: Cantina
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    protected VirtualTableScenario GetRevolutionImmunityScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("war_room", "1_139");
                    put("revolution", "1_62");
                }},
                new HashMap<>() {{
                    put("surprise", "5_156");
                }},
                10,
                10,
                StartingSetup.LSStartingLocation("14_49"), //Naboo: Boss Nass' Chambers
                StartingSetup.DSStartingLocation("1_290"), //Tatooine: Cantina
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    protected VirtualTableScenario GetExpandTheEmpireImmunityScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scarif", "209_23");
                }},
                new HashMap<>() {{
                    put("surprise", "5_156");
                    put("expand", "1_215");
                    put("desert", "6_169");
                }},
                10,
                10,
                StartingSetup.LSStartingLocation("209_27"), //Scarif: Turbolift Complex
                StartingSetup.DSStartingLocation("12_176"), //Tatooine: Marketplace
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void prepareSurpriseRelocate(VirtualTableScenario scn, PhysicalCardImpl host, PhysicalCardImpl effect,
                                         PhysicalCardImpl surprise, PhysicalCardImpl... extraLocations) {
        scn.StartGame();
        for (PhysicalCardImpl loc : extraLocations) {
            scn.MoveLocationToTable(loc);
        }
        scn.AttachCardsTo(host, effect);
        scn.MoveCardsToHand(surprise);

        scn.DSActivateForceCheat(6);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(surprise));
        scn.DSPlayCard(surprise);
        scn.DSChooseCard(effect);
    }

    @Test
    public void SurpriseCannotRelocateEffectToSiteItMayNotDeployTo() {
        var scn = GetMayNotDeployScenario();
        var warRoom = scn.GetLSCard("war_room");
        var cantina = scn.GetDSStartingLocation();
        var presence = scn.GetDSCard("presence");
        var surprise = scn.GetDSCard("surprise");
        var marketplace = scn.GetDSCard("marketplace");

        prepareSurpriseRelocate(scn, cantina, presence, surprise, warRoom, marketplace);

        assertFalse(scn.DSHasCardChoiceAvailable(warRoom));
        assertTrue(scn.DSHasCardChoiceAvailable(marketplace));

        scn.DSChooseCard(marketplace);
        scn.PassAllResponses();
        assertEquals(marketplace, presence.getAttachedTo());
    }

    @Test
    public void SurpriseCannotRelocateOpponentsEffectToSiteImmuneToIt() {
        var scn = GetRevolutionImmunityScenario();
        var bossNass = scn.GetLSStartingLocation();
        var revolution = scn.GetLSCard("revolution");
        var cantina = scn.GetDSStartingLocation();
        var surprise = scn.GetDSCard("surprise");
        var warRoom = scn.GetLSCard("war_room");

        prepareSurpriseRelocate(scn, cantina, revolution, surprise, warRoom);

        assertFalse(scn.DSHasCardChoiceAvailable(bossNass));
        assertTrue(scn.DSHasCardChoiceAvailable(warRoom));
    }

    @Test
    public void SurpriseCannotRelocateYourEffectToSiteImmuneToIt() {
        var scn = GetExpandTheEmpireImmunityScenario();
        var scarif = scn.GetLSCard("scarif");
        var turbolift = scn.GetLSStartingLocation();
        var marketplace = scn.GetDSStartingLocation();
        var desert = scn.GetDSCard("desert");
        var expand = scn.GetDSCard("expand");
        var surprise = scn.GetDSCard("surprise");

        prepareSurpriseRelocate(scn, marketplace, expand, surprise, scarif, desert);

        assertFalse(scn.DSHasCardChoiceAvailable(turbolift));
        assertTrue(scn.DSHasCardChoiceAvailable(desert));
    }
}
