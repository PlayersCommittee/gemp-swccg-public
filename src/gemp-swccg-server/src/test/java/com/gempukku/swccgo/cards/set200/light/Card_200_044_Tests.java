package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_200_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dockyards", "200_044");
                    put("warRoom", "9_058");
                    put("homeOne", "9_074");
                    put("liberty", "9_076");
                    put("profundity", "207_018");
                    put("dantooine", "1_122");
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                }},
                20,
                20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void MonCalamariDockyardsStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dockyards").getBlueprint();
        assertEquals("Mon Calamari Dockyards", card.getTitle());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void MonCalamariDockyardsReducesStarCruiserDeployCostBy2() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("dockyards"));

        assertEquals(8 - 2, ForceUsedToDeploy(scn, scn.GetLSCard("liberty"), scn.GetLSStartingLocation()));
    }

    @Test
    public void MonCalamariDockyardsLimitsReductionTo3WhenAddedToASmallerReduction() {
        var scn = GetScenario();
        var dantooine = scn.GetLSCard("dantooine");
        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("dockyards"));

        // Dantooine -2 and Dockyards -2, to a maximum of -3
        assertEquals(8 - 3, ForceUsedToDeploy(scn, scn.GetLSCard("liberty"), dantooine));
    }

    @Test
    public void MonCalamariDockyardsIsNotUsedWhenOtherReductionsAreMoreThan3() {
        var scn = GetScenario();
        var warRoom = scn.GetLSCard("warRoom");
        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToLocation(warRoom, scn.GetLSCard("rebel"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("dockyards"));

        // Home One: War Room -5 alone is better than Dockyards' maximum of -3
        assertEquals(12 - 5, ForceUsedToDeploy(scn, scn.GetLSCard("homeOne"), scn.GetLSStartingLocation()));
    }

    @Test
    public void MonCalamariDockyardsDoesNotReduceProfundityDeployCost() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("dockyards"));

        assertEquals(6, ForceUsedToDeploy(scn, scn.GetLSCard("profundity"), scn.GetLSStartingLocation()));
    }

    private int ForceUsedToDeploy(VirtualTableScenario scn, PhysicalCardImpl starship, PhysicalCardImpl system) {
        scn.MoveCardsToLSHand(starship);
        scn.LSActivateForceCheat(15);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int forcePile = scn.GetLSForcePileCount();
        scn.LSDeployCard(starship);
        scn.LSChooseCard(system);
        scn.PassAllResponses();
        assertAtLocation(system, starship);
        return forcePile - scn.GetLSForcePileCount();
    }
}
