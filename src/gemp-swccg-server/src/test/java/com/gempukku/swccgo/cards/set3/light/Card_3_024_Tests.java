package com.gempukku.swccgo.cards.set3.light;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("techie", "3_024"); //WED-1016 'Techie' Droid
                    put("landspeeder", "1_149"); //Luke's X-34 Landspeeder
                }},
                new HashMap<>() {{
                    put("rifle", "1_312"); //Blaster Rifle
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
    public void WED1016TechieDroidStatsAndKeywordsAreCorrect() {
        /**
         * Title: WED-1016 'Techie' Droid
         * Uniqueness: Unique
         * Side: Light
         * Type: Character
         * Subtype: Droid
         * Destiny: 3
         * Deploy: 2
         * Power: 0
         * Forfeit: 3
         * Icons: Hoth
         * Game Text: While at an exterior planet site or docking bay, once per turn may lose 1 Force to place a 'hit'
         *         starship or vehicle at same site, adjacent site, related system or related cloud sector in Used Pile
         *         instead of Lost Pile.
         * Lore: Cybot Galactica starship maintenance droid. Repairs over 5,000 different onboard systems. Used by Rebel
         *         Alliance salvage teams.
         * Set: Hoth
         * Rarity: C1
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("techie").getBlueprint();

        assertEquals("WED-1016 'Techie' Droid", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.C1, card.getRarity());
    }

    private void ForfeitLandspeeder(VirtualTableScenario scn, boolean hitLandspeeder) {
        var techie = scn.GetLSCard("techie");
        var landspeeder = scn.GetLSCard("landspeeder");
        var driver = scn.GetLSFiller(1);
        var rifle = scn.GetDSCard("rifle");
        var trooper = scn.GetDSFiller(1);
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, techie, landspeeder, driver, trooper, scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4));
        scn.MoveCardsToLocation(site, scn.GetDSFiller(5), scn.GetDSFiller(6));
        scn.AttachCardsTo(trooper, rifle);
        scn.DSActivateMaxForceAndPass();
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(7);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();

        if (hitLandspeeder) {
            scn.DSUseCardAction(rifle, "Fire");
            scn.DSChooseCard(landspeeder);
            scn.PassAllResponses();
        }
        assertEquals(hitLandspeeder, landspeeder.isHit());

        scn.SkipToDamageSegment(false);
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        scn.LSChooseCard(landspeeder);
    }

    @Test
    public void WED1016TechieDroidMayLoseForceToPlaceHitVehicleInUsedPile() {
        var scn = GetScenario();
        var techie = scn.GetLSCard("techie");
        var landspeeder = scn.GetLSCard("landspeeder");

        ForfeitLandspeeder(scn, true);
        assertTrue(scn.LSCardActionAvailable(techie, "Used Pile"));
        scn.LSUseCardAction(techie, "Used Pile");
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();

        assertEquals(1, scn.GetLSLostPileCount());
        assertEquals(Zone.TOP_OF_USED_PILE, landspeeder.getZone());
    }

    @Test
    public void WED1016TechieDroidMayDeclineToSaveHitVehicle() {
        var scn = GetScenario();
        var techie = scn.GetLSCard("techie");
        var landspeeder = scn.GetLSCard("landspeeder");

        ForfeitLandspeeder(scn, true);
        assertTrue(scn.LSCardActionAvailable(techie, "Used Pile"));
        scn.PassAllResponses();

        assertEquals(1, scn.GetLSLostPileCount());
        assertEquals(Zone.TOP_OF_LOST_PILE, landspeeder.getZone());
    }

    @Test
    public void WED1016TechieDroidCannotSaveVehicleThatIsNotHit() {
        var scn = GetScenario();
        var techie = scn.GetLSCard("techie");
        var landspeeder = scn.GetLSCard("landspeeder");

        ForfeitLandspeeder(scn, false);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(techie, "Used Pile"));
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_LOST_PILE, landspeeder.getZone());
    }
}
