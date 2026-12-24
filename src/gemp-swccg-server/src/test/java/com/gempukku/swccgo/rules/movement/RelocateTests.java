package com.gempukku.swccgo.rules.movement;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RelocateTests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("eisley", "1_133"); // Tatooine: Mos Eisley
                    put("dockingBay", "1_129"); // Tatooine: Docking Bay 94
                    put("kilian", "217_026"); // Admiral Kilian
                    put("luke", "1_019");
                    put("liberty", "9_076");
                    put("alternatives", "2_044"); // Alternatives To Fighting
                    put("falcon", "1_143");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("bast", "1_165"); // Chief Bast
                    put("tie", "1_304");
                    put("devastator", "1_301");
                    put("executor", "4_167");
                    put("tractorBeam", "2_115");
                }},
                20,
                20,
                StartingSetup.LSStartingLocation("1_127"), // Tatooine
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void RelocateDoesNotDisembarkACharacterFromAStarship() {
        var scn = GetScenario();
        var tatooine = scn.GetLSStartingLocation();
        var eisley = scn.GetLSCard("eisley");
        var vader = scn.GetDSCard("vader");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(tatooine, tie);
        scn.BoardAsPilot(tie, vader);

        assertFalse(Filters.canBeRelocatedToLocation(eisley, 0).accepts(scn.game(), vader));
        assertFalse(Filters.locationCanBeRelocatedTo(vader, 0).accepts(scn.game(), eisley));
    }

    @Test
    public void RelocateStillMovesACharacterFromASite() {
        var scn = GetScenario();
        var eisley = scn.GetLSCard("eisley");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);

        assertTrue(Filters.canBeRelocatedToLocation(eisley, 0).accepts(scn.game(), vader));
        assertTrue(Filters.locationCanBeRelocatedTo(vader, 0).accepts(scn.game(), eisley));
    }

    @Test
    public void ChiefBastStillEvacuatesWithACharacterFromAboardAStarship() {
        var scn = GetScenario();
        var tatooine = scn.GetLSStartingLocation();
        var eisley = scn.GetLSCard("eisley");
        var bast = scn.GetDSCard("bast");
        var vader = scn.GetDSCard("vader");
        var devastator = scn.GetDSCard("devastator");

        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(tatooine, devastator, scn.GetLSCard("liberty"));
        scn.BoardAsPilot(devastator, bast, vader);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(tatooine, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();

        assertTrue(scn.DSCardActionAvailable(bast, "'Evacuate' to related site"));
        scn.DSUseCardAction(bast, "'Evacuate' to related site");
        scn.DSChooseCard(eisley);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();

        assertAtLocation(eisley, bast, vader);
    }

    @Test
    public void AdmiralKilianStillRelocatesCharactersFromAboardAStarshipAboutToBeLost() {
        var scn = GetScenario();
        var tatooine = scn.GetLSStartingLocation();
        var eisley = scn.GetLSCard("eisley");
        var kilian = scn.GetLSCard("kilian");
        var luke = scn.GetLSCard("luke");
        var liberty = scn.GetLSCard("liberty");

        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(tatooine, liberty, scn.GetDSCard("devastator"), scn.GetDSCard("executor"));
        scn.BoardAsPilot(liberty, kilian, luke);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(tatooine);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(liberty);
        scn.LSChooseYes(); // forfeit Liberty before the cards aboard
        scn.DSPass();

        assertTrue(scn.LSCardActionAvailable(kilian, "Relocate characters"));
        scn.LSUseCardAction(kilian, "Relocate characters");
        scn.LSChooseCard(eisley);
        scn.PassAllResponses();

        assertAtLocation(eisley, kilian, luke);
        assertInZone(Zone.LOST_PILE, liberty);
    }

    @Test
    public void AlternativesToFightingStillReleasesCharactersFromACapturedStarship() {
        var scn = GetScenario();
        var tatooine = scn.GetLSStartingLocation();
        var dockingBay = scn.GetLSCard("dockingBay");
        var alternatives = scn.GetLSCard("alternatives");
        var falcon = scn.GetLSCard("falcon");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(dockingBay);
        scn.MoveCardsToLSHand(alternatives);
        scn.MoveCardsToLocation(tatooine, falcon, scn.GetDSCard("devastator"));
        scn.BoardAsPilot(falcon, luke);
        scn.AttachCardsTo(scn.GetDSCard("devastator"), scn.GetDSCard("tractorBeam"));
        scn.gameState().captureStarship(scn.game(), falcon, scn.GetDSCard("devastator"));
        scn.SkipToLSTurn(Phase.CONTROL);

        assertTrue(scn.LSCardPlayAvailable(alternatives, "Relocate characters to docking bay"));
        scn.LSPlayCard(alternatives, "Relocate characters to docking bay");
        scn.LSChooseCard(falcon);
        scn.LSChooseCard(dockingBay);
        scn.PassAllResponses();

        assertAtLocation(dockingBay, luke);
        assertEquals(scn.GetDSCard("devastator"), falcon.getAttachedTo());
    }
}
