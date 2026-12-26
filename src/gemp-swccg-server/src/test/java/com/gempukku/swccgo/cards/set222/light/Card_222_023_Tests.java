package com.gempukku.swccgo.cards.set222.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_222_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("irfa", "222_023");
                    put("mara", "217_040"); // Mara Jade: Anakin's Lightsaber may deploy on your Mara
                    put("jediSaber", "211_033"); // Jedi Lightsaber (V)
                    put("anakinsSaber", "3_071"); // Anakin's Lightsaber
                    put("lukesSaber", "9_090"); // Luke's Lightsaber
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
    public void ImReadyForAnythingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("irfa").getBlueprint();

        assertEquals("I'm Ready For Anything", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_22);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ImReadyForAnythingLostDeploysMaraWithJediLightsaber() {
        var scn = GetScenario();
        DeployMaraWithLightsaber(scn, scn.GetLSCard("jediSaber"));
    }

    @Test
    public void ImReadyForAnythingLostStillDeploysMaraWithAnakinsLightsaber() {
        var scn = GetScenario();
        DeployMaraWithLightsaber(scn, scn.GetLSCard("anakinsSaber"));
    }

    @Test
    public void ImReadyForAnythingLostDoesNotOfferALightsaberMaraCannotUse() {
        var scn = GetScenario();
        ChooseMara(scn);

        // Jedi Lightsaber (V) and Anakin's Lightsaber are selectable, but not Luke's Lightsaber
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("lukesSaber")));
        assertEquals(2, scn.LSGetSelectableCount());
    }

    private void DeployMaraWithLightsaber(VirtualTableScenario scn, PhysicalCardImpl lightsaber) {
        var mara = scn.GetLSCard("mara");
        var site = scn.GetLSStartingLocation();

        ChooseMara(scn);
        scn.LSChooseCard(lightsaber);
        scn.LSChooseCard(site);
        scn.PassAllResponses();

        assertAtLocation(site, mara);
        assertTrue(scn.IsAttachedTo(mara, lightsaber));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("irfa"));
    }

    /** Plays the Interrupt with Mara and the lightsabers in hand; ends with Light choosing the lightsaber. */
    private void ChooseMara(VirtualTableScenario scn) {
        var irfa = scn.GetLSCard("irfa");
        var mara = scn.GetLSCard("mara");

        scn.StartGame();
        scn.MoveCardsToLSHand(irfa, mara, scn.GetLSCard("jediSaber"), scn.GetLSCard("anakinsSaber"), scn.GetLSCard("lukesSaber"));
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayLostInterrupt(irfa);
        scn.PassCardPlayResponses();
        scn.LSChooseCard(mara);
    }
}
