package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_14_116_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("madakor", "12_1");
                    put("radiant", "12_92");
                }},
                new HashMap<>() {{
                    put("dfs1015", "14_116");
                    put("dfs1308", "14_117");
                    put("tie", "1_304"); //TIE Fighter
                    put("vader", "1_168");
                }},
                10,
                10,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DFS1015StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("dfs1015").getBlueprint();

        assertEquals("DFS-1015", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertTrue(card.isCardType(CardType.STARSHIP));
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.DROID_STARFIGHTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DFS_SQUADRON);
            add(Keyword.NO_HYPERDRIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.TRADE_FEDERATION);
            add(Icon.PILOT);
            add(Icon.PRESENCE);
        }});
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    /**
     * Dark Side is limited to one battle destiny by Captain Madakor piloting Radiant VII, and will draw a 2 and then a 6.
     * @return the card with destiny 6
     */
    private PhysicalCardImpl StartToDrawBattleDestiny(VirtualTableScenario scn) {
        var madakor = scn.GetLSCard("madakor");
        var radiant = scn.GetLSCard("radiant");
        var dfs1015 = scn.GetDSCard("dfs1015");
        var dfs1308 = scn.GetDSCard("dfs1308");
        var tie = scn.GetDSCard("tie");
        var vader = scn.GetDSCard("vader");
        var system = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, dfs1015, dfs1308, tie, radiant);
        scn.BoardAsPilot(radiant, madakor);
        scn.BoardAsPilot(tie, vader);

        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(6);
        var destinySix = scn.GetTopOfDSReserveDeck();
        scn.PrepareDSDestiny(2);
        scn.DSInitiateBattle(system);
        scn.SkipToPowerSegment();
        assertEquals(1, scn.GetDSBattleDestinyLimit());
        assertTrue(scn.DSDecisionAvailable("Do you want to draw 1 battle destiny?"));
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.LSPass(); //ABOUT_TO_DRAW_DESTINY_CARD - Optional responses
        return destinySix;
    }

    @Test
    public void DFS1015MayDrawTwoAndChooseOneWhenLimitedToOneBattleDestiny() {
        //test1: offered even though only one battle destiny may be drawn
        //test2: both cards are drawn and either may be chosen
        //test3: only the chosen destiny counts
        var scn = GetScenario();
        var dfs1015 = scn.GetDSCard("dfs1015");

        var destinySix = StartToDrawBattleDestiny(scn);
        assertTrue(scn.DSCardActionAvailable(dfs1015, "Draw two and choose one")); //test1
        scn.DSUseCardAction(dfs1015, "Draw two and choose one");
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable("Choose 1 destiny")); //test2
        scn.DSChooseCard(destinySix);
        scn.PassAllResponses();

        assertEquals(7, scn.GetDSTotalDestiny()); //test3: 6 + 1 from Vader
    }

    @Test
    public void DFS1015MayDeclineToDrawTwoAndChooseOne() {
        var scn = GetScenario();
        var dfs1015 = scn.GetDSCard("dfs1015");

        StartToDrawBattleDestiny(scn);
        assertTrue(scn.DSCardActionAvailable(dfs1015, "Draw two and choose one"));
        scn.PassAllResponses();

        assertEquals(3, scn.GetDSTotalDestiny()); //2 + 1 from Vader
    }
}
