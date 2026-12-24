package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_156_Tests {

    protected VirtualTableScenario GetMayNotDeployScenario() throws DecisionResultInvalidException {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yavin_v", "211_32");
                    put("war_room", "1_139");
                }},
                new HashMap<>() {{
                    put("surprise", "5_156");
                    put("presence", "1_227");
                    put("cantina", "1_290");
                    put("marketplace", "12_176");
                }},
                10,
                10,
                StartingSetup.LSStartingLocation("211_32"),
                StartingSetup.DSStartingLocation("1_290"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    protected VirtualTableScenario GetRevolutionImmunityScenario() throws DecisionResultInvalidException {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("boss_nass", "14_49");
                    put("war_room", "1_139");
                    put("revolution", "1_62");
                }},
                new HashMap<>() {{
                    put("surprise", "5_156");
                    put("cantina", "1_290");
                }},
                10,
                10,
                StartingSetup.LSStartingLocation("14_49"),
                StartingSetup.DSStartingLocation("1_290"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    protected VirtualTableScenario GetExpandTheEmpireImmunityScenario() throws DecisionResultInvalidException {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scarif", "209_23");
                    put("turbolift", "209_27");
                }},
                new HashMap<>() {{
                    put("surprise", "5_156");
                    put("expand", "1_215");
                    put("marketplace", "12_176");
                    put("desert", "6_169");
                }},
                10,
                10,
                StartingSetup.LSStartingLocation("209_27"),
                StartingSetup.DSStartingLocation("12_176"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void prepareSurpriseRelocate(VirtualTableScenario scn, PhysicalCardImpl host, PhysicalCardImpl effect,
                                         PhysicalCardImpl surprise, PhysicalCardImpl... extraLocations) throws DecisionResultInvalidException {
        scn.StartGame();
        for (PhysicalCardImpl loc : extraLocations) {
            scn.MoveLocationToTable(loc);
        }
        scn.AttachCardsTo(host, effect);
        scn.MoveCardsToHand(surprise);
        assertEquals(Zone.ATTACHED, effect.getZone());
        assertEquals(host, effect.getAttachedTo());

        scn.DSActivateForceCheat(6);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(surprise));
        scn.DSPlayCard(surprise);
        scn.DSChooseCard(effect);
    }

    @Test
    public void SurpriseCannotRelocateEffectToSiteItMayNotDeployTo() throws DecisionResultInvalidException {
        var scn = GetMayNotDeployScenario();
        var warRoom = scn.GetLSCard("war_room");
        var cantina = scn.GetDSCard("cantina");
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
    public void SurpriseCannotRelocateOpponentsEffectToSiteImmuneToIt() throws DecisionResultInvalidException {
        var scn = GetRevolutionImmunityScenario();
        var bossNass = scn.GetLSCard("boss_nass");
        var revolution = scn.GetLSCard("revolution");
        var cantina = scn.GetDSCard("cantina");
        var surprise = scn.GetDSCard("surprise");
        var warRoom = scn.GetLSCard("war_room");

        prepareSurpriseRelocate(scn, cantina, revolution, surprise, warRoom);

        assertFalse(scn.DSHasCardChoiceAvailable(bossNass));
        assertTrue(scn.DSHasCardChoiceAvailable(warRoom));
    }

    @Test
    public void SurpriseCannotRelocateYourEffectToSiteImmuneToIt() throws DecisionResultInvalidException {
        var scn = GetExpandTheEmpireImmunityScenario();
        var scarif = scn.GetLSCard("scarif");
        var turbolift = scn.GetLSCard("turbolift");
        var marketplace = scn.GetDSCard("marketplace");
        var desert = scn.GetDSCard("desert");
        var expand = scn.GetDSCard("expand");
        var surprise = scn.GetDSCard("surprise");

        prepareSurpriseRelocate(scn, marketplace, expand, surprise, scarif, desert);

        assertFalse(scn.DSHasCardChoiceAvailable(turbolift));
        assertTrue(scn.DSHasCardChoiceAvailable(desert));
    }
}
