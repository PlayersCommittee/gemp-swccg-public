package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_086_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "8_2");
                    put("wookiee", "7_050");
                    put("bowcaster", "8_86");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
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
    public void ChewbaccasBowcasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bowcaster").getBlueprint();

        assertEquals(Title.Chewbaccas_Bowcaster, card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOWCASTER);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void ChewbaccasBowcasterFiresForFreeOnChewie() {
        var scn = GetScenario();

        var chewie = scn.GetLSCard("chewie");
        var bowcaster = scn.GetLSCard("bowcaster");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(site, chewie, trooper);
        scn.AttachCardsTo(chewie, bowcaster);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseForceCheat(scn.GetLSForcePileCount() - 1); //1 Force to initiate battle
        scn.LSInitiateBattle(site);
        assertEquals(0, scn.GetLSForcePileCount());
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertTrue(scn.LSCardActionAvailable(bowcaster, "Fire"));
    }

    @Test
    public void ChewbaccasBowcasterMayNotBeFiredByOtherWookieeWithLessThanThreeForce() {
        var scn = GetScenario();

        var wookiee = scn.GetLSCard("wookiee");
        var bowcaster = scn.GetLSCard("bowcaster");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(site, wookiee, trooper);
        scn.AttachCardsTo(wookiee, bowcaster);
        scn.LSActivateForceCheat(4);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseForceCheat(scn.GetLSForcePileCount() - 3); //1 Force to initiate battle
        scn.LSInitiateBattle(site);
        assertEquals(2, scn.GetLSForcePileCount());
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(bowcaster, "Fire"));
    }

    @Test
    public void ChewbaccasBowcasterUsesThreeForceWhenFiredByOtherWookiee() {
        var scn = GetScenario();

        var wookiee = scn.GetLSCard("wookiee");
        var bowcaster = scn.GetLSCard("bowcaster");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(site, wookiee, trooper);
        scn.AttachCardsTo(wookiee, bowcaster);
        scn.LSActivateForceCheat(4);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseForceCheat(scn.GetLSForcePileCount() - 4); //1 Force to initiate battle
        scn.LSInitiateBattle(site);
        assertEquals(3, scn.GetLSForcePileCount());
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertTrue(scn.LSCardActionAvailable(bowcaster, "Fire"));
        scn.LSUseCardAction(bowcaster, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassForceUseResponses();
        assertEquals(0, scn.GetLSForcePileCount());
    }
}
