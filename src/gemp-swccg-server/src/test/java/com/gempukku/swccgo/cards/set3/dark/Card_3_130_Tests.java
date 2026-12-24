package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetingReason;
import java.util.Collections;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_130_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("luke", "1_019");
                    put("caller", "1_034");
                    put("bolt", "1_038");
                }},
                new HashMap<>()
                {{
                    put("ohSwitchOff", "3_130"); // Oh, Switch Off
                    put("eg6", "1_175"); // EG-6 (Eegee-Six)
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
    public void OhSwitchOffStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ohSwitchOff").getBlueprint();

        assertEquals("Oh, Switch Off", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
    }

    @Test
    public void OhSwitchOffCancelsStealOfYourDroidByCaller() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var caller = scn.GetLSCard("caller");
        var bolt = scn.GetLSCard("bolt");
        var eg6 = scn.GetDSCard("eg6");
        var ohSwitchOff = scn.GetDSCard("ohSwitchOff");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, eg6);
        scn.AttachCardsTo(luke, caller);
        scn.AttachCardsTo(eg6, bolt);
        scn.MoveCardsToDSHand(ohSwitchOff);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(caller, "Steal"));
        scn.LSUseCardAction(caller, "Steal");
        scn.LSChooseCard(eg6);
        scn.LSPass(); //DBG
        assertTrue(scn.DSCardPlayAvailable(ohSwitchOff));
        scn.DSPlayCard(ohSwitchOff);
        scn.PassAllResponses();

        assertEquals(scn.DS, eg6.getOwner());
        assertTrue(scn.CardsAtLocation(site, eg6));
    }
}
