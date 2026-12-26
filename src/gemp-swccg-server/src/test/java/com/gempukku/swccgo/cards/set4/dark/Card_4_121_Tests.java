package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_121_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("fieldPromotion", "4_121"); // Field Promotion
                    put("dsas", "7_303"); // Death Star Assault Squadron
                    put("vader", "1_168"); // Darth Vader
                    put("db", "1_291"); // Tatooine: Docking Bay 94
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
    public void FieldPromotionCannotDeployWhenVaderIsOnlyAPermanentPilot() {
        var scn = GetScenario();

        var fieldPromotion = scn.GetDSCard("fieldPromotion");
        var dsas = scn.GetDSCard("dsas");
        var stormtrooper = scn.GetDSFiller(1);
        var db = scn.GetDSCard("db");

        scn.StartGame();
        scn.MoveCardsToDSHand(fieldPromotion);
        scn.MoveLocationToTable(db);
        scn.MoveCardsToLocation(db, dsas, stormtrooper);

        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(fieldPromotion));
    }

    @Test
    public void FieldPromotionDeploysOnImperialPresentWithCharacterVader() {
        var scn = GetScenario();

        var fieldPromotion = scn.GetDSCard("fieldPromotion");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSFiller(1);
        var db = scn.GetDSCard("db");

        scn.StartGame();
        scn.MoveCardsToDSHand(fieldPromotion);
        scn.MoveLocationToTable(db);
        scn.MoveCardsToLocation(db, vader, stormtrooper);

        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(fieldPromotion));
        scn.DSDeployCard(fieldPromotion);
        assertTrue(scn.DSHasCardChoiceAvailable(stormtrooper));
        scn.DSChooseCard(stormtrooper);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(stormtrooper, fieldPromotion));
    }
}
