package com.gempukku.swccgo.game.layout;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardCounts;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.SnapshotData;
import com.gempukku.swccgo.logic.timing.Snapshotable;

import java.util.Collection;
import java.util.Collections;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

/**
 * This class contains the layout information for the locations in the game.
 */
public class LocationsLayout implements Snapshotable<LocationsLayout> {
    private LocationLayout _holositeLayout;
    private List<LocationLayout> _locationLayouts = new LinkedList<LocationLayout>();

    /**
     * Needed to generate snapshot.
     */
    public LocationsLayout() {
    }

    @Override
    public void generateSnapshot(LocationsLayout selfSnapshot, SnapshotData snapshotData) {
        LocationsLayout snapshot = selfSnapshot;

        // Set each field
        snapshot._holositeLayout = snapshotData.getDataForSnapshot(_holositeLayout);
        for (LocationLayout locationLayout : _locationLayouts) {
            snapshot._locationLayouts.add(snapshotData.getDataForSnapshot(locationLayout));
        }
    }

    /**
     * Creates the layout information using the specified card blueprint library.
     * @param library the library
     */
    public LocationsLayout(SwccgCardBlueprintLibrary library) {
        List<SwccgCardBlueprint> systems = new LinkedList<SwccgCardBlueprint>();
        List<Persona> starshipsAndVehicles = new LinkedList<Persona>();

        // Find the systems, starships, and vehicles for layout
        findSystemsAndStarshipsAndVehiclesForLayout(library, CardCounts.FULL_SETS_CARD_COUNTS, 1, systems, starshipsAndVehicles);
        findSystemsAndStarshipsAndVehiclesForLayout(library, CardCounts.PREMIUM_SETS_CARD_COUNTS, 101, systems, starshipsAndVehicles);
        findSystemsAndStarshipsAndVehiclesForLayout(library, CardCounts.VIRTUAL_SETS_CARD_COUNTS, 200, systems, starshipsAndVehicles);
        findSystemsAndStarshipsAndVehiclesForLayout(library, CardCounts.VIRTUAL_PREMIUM_SETS_CARD_COUNTS, 301, systems, starshipsAndVehicles);
        findSystemsAndStarshipsAndVehiclesForLayout(library, CardCounts.DREAM_CARD_SETS_CARD_COUNTS, 401, systems, starshipsAndVehicles);
        findSystemsAndStarshipsAndVehiclesForLayout(library, CardCounts.PLAYTESTING_SETS_CARD_COUNTS, 501, systems, starshipsAndVehicles);
        findSystemsAndStarshipsAndVehiclesForLayout(library, CardCounts.LEGACY_SETS_CARD_COUNTS, 601, systems, starshipsAndVehicles);


        // Add a layout for holosites
        _holositeLayout = new DefaultHolositeLayout();

        // Add starship/vehicle sites layouts
        for (Persona starshipOrVehicle : starshipsAndVehicles) {
            if (starshipOrVehicle.equals(Persona.INVISIBLE_HAND)) {
                addToLayouts(new InvisibleHandLayout(Persona.INVISIBLE_HAND));
            } else {
                addToLayouts(new DefaultStarshipOrVehicleSitesLayout(starshipOrVehicle));
            }
        }

        // Add a system layout for each system
        for (SwccgCardBlueprint system : systems) {
            AbstractSystemLayout systemLayout = null;
            if (system.getTitle().equals(Title.Bespin)) {
                systemLayout = new BespinLayout(system.getTitle(), system.getParsec());
            }
            else if (system.getTitle().equals(Title.Coruscant)) {
                systemLayout = new CoruscantLayout(system.getTitle(), system.getParsec());
            }
            else if (system.getTitle().equals(Title.Dagobah)) {
                systemLayout = new DagobahLayout(system.getTitle(), system.getParsec());
            }
            else if (system.getTitle().equals(Title.Death_Star)) {
                systemLayout = new DeathStarLayout(system.getTitle(), system.getParsec());
            }
            else if (system.getTitle().equals(Title.Death_Star_II)) {
                systemLayout = new DeathStarIILayout(system.getTitle(), system.getParsec());
            }
            else if (system.getTitle().equals(Title.Endor)) {
                systemLayout = new EndorLayout(system.getTitle(), system.getParsec());
            }
            else if (system.getTitle().equals(Title.Hoth)) {
                systemLayout = new HothLayout(system.getTitle(), system.getParsec());
            }
            else if (system.getTitle().equals(Title.Jakku)) {
                systemLayout = new JakkuLayout(system.getTitle(), system.getParsec());
            }
            else if (system.getTitle().equals(Title.Lothal)) {
                systemLayout = new LothalLayout(system.getTitle(), system.getParsec());
            }
            else if (system.getTitle().equals(Title.Mapuzo)) {
                systemLayout = new MapuzoLayout(system.getTitle(), 6);
            }
            else if (system.getTitle().equals(Title.Naboo)) {
                systemLayout = new NabooLayout(system.getTitle(), system.getParsec());
            }
            else if (system.getTitle().equals(Title.Tatooine)) {
                systemLayout = new TatooineLayout(system.getTitle(), system.getParsec());
            }
            else if (system.getTitle().equals(Title.Takodana)) {
                systemLayout = new TakodanaLayout(system.getTitle(), system.getParsec());
            }
            else if (system.getTitle().equals(Title.Yavin_4)) {
                systemLayout = new Yavin4Layout(system.getTitle(), system.getParsec());
            }
            else if (system.hasIcon(Icon.PLANET)) {
                systemLayout = new DefaultPlanetLayout(system.getTitle(), system.getParsec());
            }
            else if (system.hasIcon(Icon.SPACE)) {
                systemLayout = new DefaultSpaceLayout(system.getTitle(), system.getParsec());
            }

            if (systemLayout != null) {
                addToLayouts(systemLayout);
            }
        }
        //Add layouts for planets that have sites, but no system location in the game yet
        addToLayouts(new DefaultPlanetLayout(Title.Ajan_Kloss, 9));
        addToLayouts(new DefaultPlanetLayout(Title.Dathomir, 4));
        addToLayouts(new DefaultPlanetLayout(Title.Exegol, 10));
        addToLayouts(new DefaultPlanetLayout(Title.Jabiim, 6));
        addToLayouts(new DefaultPlanetLayout(Title.Kef_Bir, 8));
        addToLayouts(new MapuzoLayout(Title.Mapuzo, 6));
    }

    /**
     * Looks through the cards in the library to determine all the systems and starships that need to have layout information.
     * @param library the card blueprint library
     * @param cardSetCounts the counts of cards in each set
     * @param setIndexOffset the set number of the first array item in cardSetCounts
     * @param systems the list of systems
     * @param starshipsAndVehicles the list of starships and vehicles with a site
     */
    private void findSystemsAndStarshipsAndVehiclesForLayout(SwccgCardBlueprintLibrary library, int[] cardSetCounts, int setIndexOffset,
                                                             List<SwccgCardBlueprint> systems, List<Persona> starshipsAndVehicles) {
        for (int i = 0; i < cardSetCounts.length; i++) {
            int setNum = setIndexOffset + i;
            for (int j = 1; j <= cardSetCounts[i]; j++) {
                String blueprintId = setNum + "_" + j;
                try {
                    if (library.getBaseBlueprintId(blueprintId).equals(blueprintId)) {
                        SwccgCardBlueprint cardBlueprint = library.getSwccgoCardBlueprint(blueprintId);
                        if (cardBlueprint != null) {
                            CardCategory cardCategory = cardBlueprint.getCardCategory();
                            if (cardCategory == CardCategory.LOCATION) {
                                if (cardBlueprint.getCardSubtype() == CardSubtype.SYSTEM) {
                                    systems.add(cardBlueprint);
                                } else if (cardBlueprint.getUniqueness() == Uniqueness.UNIQUE
                                        && (cardBlueprint.hasIcon(Icon.STARSHIP_SITE) || cardBlueprint.hasIcon(Icon.VEHICLE_SITE))) {
                                    Persona persona = cardBlueprint.getRelatedStarshipOrVehiclePersona();
                                    if (persona != null) {
                                        starshipsAndVehicles.add(persona);
                                    }
                                }
                            }
                        }
                    }
                } catch (IllegalArgumentException exp) {
                }
            }
        }
    }

    /**
     * Avoid duplicates and keep systems in parsec order.
     * @param layout the layout
     */
    private void addToLayouts(AbstractLocationLayout layout) {
        for (int i=0; i<_locationLayouts.size(); i++) {
            LocationLayout curLayout = _locationLayouts.get(i);
            // Do not add duplicates
            if (curLayout.getParentSystemTitle()!=null && layout.getParentSystemTitle()!=null
                    && curLayout.getParentSystemTitle().equals(layout.getParentSystemTitle()))
                return;
            if (curLayout.getParentStarshipOrVehiclePersona()!=null && layout.getParentStarshipOrVehiclePersona()!=null
                    && curLayout.getParentStarshipOrVehiclePersona()==layout.getParentStarshipOrVehiclePersona())
                return;
            if (curLayout.getParentStarshipOrVehicleCard()!=null && layout.getParentStarshipOrVehicleCard()!=null
                    && curLayout.getParentStarshipOrVehicleCard()==layout.getParentStarshipOrVehicleCard())
                return;

            // Add here if lower parsec number
            if (curLayout.getOrderIndex() > layout.getOrderIndex()) {
                _locationLayouts.add(i, layout);
                return;
            }
        }
        // Add to end
        _locationLayouts.add(layout);
    }

    /**
     * Gets the places in the location layout where the location can be deployed. Optionally, a specific system to deploy
     * to can be specified.
     * @param game the game
     * @param modifiersQuerying the modifiers querying
     * @param cardToDeploy the location
     * @param targetSystem the target system, or null
     * @param specialLocationConditions a filter for special conditions that deployed location must satisfy, or null
     * @return the places in the location layout where the location can be deployed
     */
    public List<LocationPlacement> getPlacesToDeployLocation(SwccgGame game, ModifiersQuerying modifiersQuerying, PhysicalCard cardToDeploy, String targetSystem, Filter specialLocationConditions) {
        GameState gameState = game.getGameState();

        // If a specific system was specified, verify that this location is a location can deploy there at all.
        if (targetSystem != null) {
            if (cardToDeploy.getPartOfSystem() == null) {
                if (!cardToDeploy.getBlueprint().getUniqueness().isPerSystem())
                    return Collections.emptyList();
                else if (cardToDeploy.getBlueprint().mayNotBePartOfSystem(game, targetSystem))
                    return Collections.emptyList();
            }
            else if (!cardToDeploy.getPartOfSystem().equals(targetSystem)) {
                return Collections.emptyList();
            }
        }

        List<LocationPlacement> placesToDeploy = new LinkedList<LocationPlacement>();

        // Find where location can be deployed based on location type
        //
        // Holosite locations
        if (Filters.holosite.accepts(gameState, modifiersQuerying, cardToDeploy)) {
            placesToDeploy.addAll(_holositeLayout.getPlacesToDeployLocation(game, modifiersQuerying, cardToDeploy, specialLocationConditions, false));
        }
        // Generic locations
        else if (cardToDeploy.getBlueprint().getUniqueness().isPerSystem()) {

            Filter partOfSystemFilter = targetSystem != null ? Filters.partOfSystem(targetSystem) : Filters.any;
            Filter isOrbitingFilter = targetSystem != null ? Filters.isOrbiting(targetSystem) : Filters.any;

            // For each planet system represented on the table, get the possible places in the
            // location layout where the location could be deployed as part of that planet system.
            Filter filter = Filters.and(Filters.planet_system, partOfSystemFilter);
            // Special case for asteroid cave (only related to Big One)
            if (Filters.Big_One_Asteroid_Cave_Or_Space_Slug_Belly.accepts(game, cardToDeploy)) {
                filter = Filters.and(Filters.Big_One, isOrbitingFilter);
            }
            else if (Filters.site.accepts(game, cardToDeploy)) {
                filter = Filters.or(filter, Filters.and(Filters.planet_site, Filters.not(Filters.perSystemUniqueness), partOfSystemFilter));
            }
            else if (Filters.asteroid_sector.accepts(game, cardToDeploy)) {
                filter = Filters.or(filter, Filters.and(Filters.asteroid_sector, isOrbitingFilter));
            }
            else if (Filters.cloud_sector.accepts(game, cardToDeploy)) {
                filter = Filters.or(filter, Filters.and(Filters.cloud_sector, partOfSystemFilter));
            }

            Collection<PhysicalCard> locationsRelatedToPlanets = Filters.filterAllOnTable(game, filter);
            Set<String> systemNames = new HashSet<String>();
            for (PhysicalCard relatedLocation : locationsRelatedToPlanets) {
                if (relatedLocation.getPartOfSystem() != null)
                    systemNames.add(relatedLocation.getPartOfSystem());
                else
                    systemNames.add(relatedLocation.getSystemOrbited());
            }

            // Try to find places to deploy using each system to be a part of
            for (String systemName : systemNames) {
                // Check if location is not allowed to be part of system
                if (!cardToDeploy.getBlueprint().mayNotBePartOfSystem(game, systemName)) {
                    // Set "part of system" or "is orbiting system" while looking for valid places to deploy, then set it back to null
                    if (Filters.or(Filters.asteroid_sector, Filters.Big_One_Asteroid_Cave_Or_Space_Slug_Belly).accepts(game, cardToDeploy))
                        cardToDeploy.setSystemOrbited(systemName);
                    else
                        cardToDeploy.setPartOfSystem(systemName);

                    for (LocationLayout locationLayout : _locationLayouts) {
                        // Since there must already be locations on the table that are part of the system to deploy a generic
                        // location, only look at the layout if the system name matches.
                        if (systemName.equals(locationLayout.getParentSystemTitle())) {
                            placesToDeploy.addAll(locationLayout.getPlacesToDeployLocation(game, modifiersQuerying, cardToDeploy, specialLocationConditions, false));
                            break;
                        }
                    }
                    cardToDeploy.setSystemOrbited(null);
                    cardToDeploy.setPartOfSystem(null);
                }
            }
        }
        // Non-unique starship or vehicle sites
        else if (Filters.and(Filters.non_unique, Filters.or(Filters.starship_site, Filters.vehicle_site)).accepts(game, cardToDeploy)) {

            // Determine each starship or vehicle on table that the site could be related to.
            Filter filter = Filters.and(Filters.owner(cardToDeploy.getOwner()), cardToDeploy.getBlueprint().getRelatedStarshipOrVehicleFilter());
            Collection<PhysicalCard> starshipsAndVehicles = Filters.filterAllOnTable(game, filter);

            // Try to find places to deploy using each starship or vehicle to be a part of
            for (PhysicalCard starshipOrVehicle : starshipsAndVehicles) {

                // Make sure there is a location layout for this vehicle or starship (since they are added/removed as needed)
                addLocationLayoutForStarshipOrVehicle(starshipOrVehicle);

                // Set "related starship or vehicle" while looking for valid places to deploy, then set it back to null
                cardToDeploy.setRelatedStarshipOrVehicle(starshipOrVehicle);

                for (LocationLayout locationLayout : _locationLayouts) {
                    placesToDeploy.addAll(locationLayout.getPlacesToDeployLocation(game, modifiersQuerying, cardToDeploy, specialLocationConditions, false));
                }
                cardToDeploy.setRelatedStarshipOrVehicle(null);
            }
        }
        // All other locations
        else {
            for (LocationLayout locationLayout : _locationLayouts) {
                placesToDeploy.addAll(locationLayout.getPlacesToDeployLocation(game, modifiersQuerying, cardToDeploy, specialLocationConditions, false));
            }
        }

        return placesToDeploy;
    }

    /**
     * Deploy location based on LocationPlacement
     * @param game the game
     * @param modifiersQuerying the modifiers querying
     * @param cardToDeploy the location
     * @param placement the LocationPlacement
     * @param forCheckingOnly true if only temporarily placing location on table to check conditions, otherwise false
     */
    public void deployLocationToLayout(SwccgGame game, ModifiersQuerying modifiersQuerying, PhysicalCard cardToDeploy, LocationPlacement placement, boolean forCheckingOnly) {
        // Holosite
        if (Filters.holosite.accepts(game.getGameState(), modifiersQuerying, cardToDeploy)) {
            _holositeLayout.deployToLayout(game, modifiersQuerying, cardToDeploy, placement, forCheckingOnly);
            return;
        }

        // Other sites
        for (LocationLayout layout : _locationLayouts) {
            // Check if this is the layout to deploy to
            if ((layout.getParentSystemTitle() != null && placement.getParentSystem() != null && layout.getParentSystemTitle().equals(placement.getParentSystem()))
                    || (layout.getParentStarshipOrVehiclePersona() != null
                        && ((placement.getParentStarshipOrVehiclePersona() != null && layout.getParentStarshipOrVehiclePersona() == placement.getParentStarshipOrVehiclePersona())
                            || (placement.getParentStarshipOrVehicleCard() != null && placement.getParentStarshipOrVehicleCard().getBlueprint().hasPersona(layout.getParentStarshipOrVehiclePersona()))))
                    || (layout.getParentStarshipOrVehicleCard() != null && placement.getParentStarshipOrVehicleCard() != null && layout.getParentStarshipOrVehicleCard() == placement.getParentStarshipOrVehicleCard())) {
                layout.deployToLayout(game, modifiersQuerying, cardToDeploy, placement, forCheckingOnly);
                return;
            }
        }

        throw new UnsupportedOperationException("Could not find a layout to deploy " + GameUtils.getFullName(cardToDeploy) + " to.");
    }

    /**
     * Remove location from layout.
     * @param game the game
     * @param modifiersQuerying modifiers querying
     * @param location the location
     * @param forCheckingOnly true if only removing temporarily placed location on table to check conditions, otherwise false
     */
    public void removeLocationFromLayout(SwccgGame game, ModifiersQuerying modifiersQuerying, PhysicalCard location, boolean forCheckingOnly) {
        // Holosite
        if (Filters.holosite.accepts(game.getGameState(), modifiersQuerying, location)) {
            _holositeLayout.removeLocation(location, forCheckingOnly);
            return;
        }

        // Other locations
        for (LocationLayout layout : _locationLayouts) {
            // Find and remove the location
            if (layout.removeLocation(location, forCheckingOnly))
                return;
        }
    }

    /**
     * Add a location layout for the specified starship or vehicle (if not there is not already one for this starship)
     * @param starshipOrVehicle starship or vehicle
     */
    public void addLocationLayoutForStarshipOrVehicle(PhysicalCard starshipOrVehicle) {
        // Check if there is already a location layout for this starship or vehicle
        for (LocationLayout layout : _locationLayouts) {
            if (layout.getParentStarshipOrVehicleCard() == starshipOrVehicle)
                return;

            if (layout.getParentStarshipOrVehiclePersona() != null
                    && starshipOrVehicle.getBlueprint().hasPersona(layout.getParentStarshipOrVehiclePersona()))
                return;
        }

        // Got this far. So need to add a layout for this starship or vehicle.
        addToLayouts(new DefaultOtherStarshipOrVehicleSitesLayout(starshipOrVehicle));
    }

    /**
     * Gets the top locations in order (left to right).
     * @return the top locations
     */
    public List<PhysicalCard> getTopLocationsInOrder() {
        List<PhysicalCard> locationsInOrder = new LinkedList<PhysicalCard>();
        locationsInOrder.addAll(_holositeLayout.getTopLocationsInOrder());

        for (LocationLayout layout : _locationLayouts) {
            locationsInOrder.addAll(layout.getTopLocationsInOrder());
        }

        return locationsInOrder;
    }

    /**
     * Gets the top location for the specified converted location.
     * @return the top location
     */
    public PhysicalCard getTopLocationOfConvertedLocation(PhysicalCard covertedLocation) {
        int index = covertedLocation.getLocationZoneIndex();

        for (PhysicalCard topLocation : getTopLocationsInOrder()) {
            if (topLocation.getLocationZoneIndex()==index)
                return topLocation;
        }
        return null;
    }

    /**
     * Gets the converted locations under the specified top location.
     * @return the converted locations
     */
    public List<PhysicalCard> getConvertedLocationsOfTopLocation(PhysicalCard topLocation) {
        int index = topLocation.getLocationZoneIndex();

        for (List<PhysicalCard> locations : getConvertedLocationsInOrder()) {
            if (!locations.isEmpty() && locations.get(0).getLocationZoneIndex()==index)
                return locations;
        }
        return Collections.emptyList();
    }

    /**
     * Gets all the locations (including converted locations) in order (left to right).
     * @return the top locations
     */
    public List<List<PhysicalCard>> getLocationsInOrder() {
        List<List<PhysicalCard>> locationsInOrder = new LinkedList<List<PhysicalCard>>();
        locationsInOrder.addAll(_holositeLayout.getLocationsInOrder());

        for (LocationLayout layout : _locationLayouts) {
            locationsInOrder.addAll(layout.getLocationsInOrder());
        }

        return locationsInOrder;
    }

    /**
     * Gets the converted locations in order (left to right).
     * @return the converted locations
     */
    public List<List<PhysicalCard>> getConvertedLocationsInOrder() {
        List<List<PhysicalCard>> convertedLocationsInOrder = new LinkedList<List<PhysicalCard>>();
        convertedLocationsInOrder.addAll(_holositeLayout.getConvertedLocationsInOrder());

        for (LocationLayout layout : _locationLayouts) {
            convertedLocationsInOrder.addAll(layout.getConvertedLocationsInOrder());
        }

        return convertedLocationsInOrder;
    }

    /**
     * Updates the location index of each location and between-sites card. This is
     * needed whenever a location or between-sites card is added or removed, since
     * the index is the UI column. Site adjacency uses the tops list, not this index.
     */
    public void refreshLocationIndexes() {
        List<List<PhysicalCard>> columns = getVisualColumnsInOrder();
        for (int i = 0; i < columns.size(); i++) {
            for (PhysicalCard card : columns.get(i)) {
                card.setLocationZoneIndex(i);
            }
        }
    }

    /**
     * Visual columns left to right: each location stack, then each between-sites
     * card in the gap to its right as its own column.
     */
    public List<List<PhysicalCard>> getVisualColumnsInOrder() {
        List<List<PhysicalCard>> columns = new LinkedList<List<PhysicalCard>>();
        if (_holositeLayout instanceof AbstractLocationLayout) {
            for (LocationGroup group : ((AbstractLocationLayout) _holositeLayout).getExistingGroupsInOrder()) {
                columns.addAll(group.getVisualColumns());
            }
        }
        else {
            columns.addAll(_holositeLayout.getLocationsInOrder());
        }
        for (LocationLayout layout : _locationLayouts) {
            if (layout instanceof AbstractLocationLayout) {
                for (LocationGroup group : ((AbstractLocationLayout) layout).getExistingGroupsInOrder()) {
                    columns.addAll(group.getVisualColumns());
                }
            }
            else {
                columns.addAll(layout.getLocationsInOrder());
            }
        }
        return columns;
    }

    public List<PhysicalCard> getVisualRowCardsInOrder() {
        List<PhysicalCard> row = new LinkedList<PhysicalCard>();
        for (List<PhysicalCard> column : getVisualColumnsInOrder()) {
            if (!column.isEmpty()) {
                row.add(column.get(0));
            }
        }
        return row;
    }

    public boolean removeBetweenSiteCard(PhysicalCard card) {
        LocationGroup group = findGroupContaining(card);
        if (group == null) {
            return false;
        }
        return group.removeBetweenSiteCard(card);
    }

    public List<PhysicalCard> collectBetweenSiteCardsNotInGaps() {
        Set<Integer> inGaps = new HashSet<Integer>();
        collectGapIds(_holositeLayout, inGaps);
        for (LocationLayout layout : _locationLayouts) {
            collectGapIds(layout, inGaps);
        }
        List<PhysicalCard> orphans = new LinkedList<PhysicalCard>();
        for (PhysicalCard card : getVisualRowCardsInOrder()) {
            if (card.getZone() == Zone.BETWEEN_SITES
                    && !inGaps.contains(card.getCardId())) {
                orphans.add(card);
            }
        }
        return orphans;
    }

    private void collectGapIds(LocationLayout layout, Set<Integer> inGaps) {
        if (!(layout instanceof AbstractLocationLayout)) {
            return;
        }
        for (LocationGroup group : ((AbstractLocationLayout) layout).getExistingGroupsInOrder()) {
            for (PhysicalCard card : group.getAllBetweenSiteCards()) {
                inGaps.add(card.getCardId());
            }
        }
    }

    /**
     * Finds the LocationGroup that currently contains the given location (top or converted).
     * @param card a location on the table
     * @return the group, or null if not found
     */
    public LocationGroup findGroupContaining(PhysicalCard card) {
        if (card == null) {
            return null;
        }
        if (_holositeLayout instanceof AbstractLocationLayout) {
            LocationGroup group = ((AbstractLocationLayout) _holositeLayout).findGroupContaining(card);
            if (group != null) {
                return group;
            }
        }
        for (LocationLayout layout : _locationLayouts) {
            if (layout instanceof AbstractLocationLayout) {
                LocationGroup group = ((AbstractLocationLayout) layout).findGroupContaining(card);
                if (group != null) {
                    return group;
                }
            }
        }
        return null;
    }

    /**
     * Finds the on-table LocationGroup for a system whose current top sites all match siteFilter.
     * Used so Death Star and Bespin can share the same interior-row rearrange helper.
     * @param game the game
     * @param systemName the system title
     * @param siteFilter filter for the row, typically interior-only sites of that system
     * @return the matching group, or null if none is on the table
     */
    public LocationGroup findGroupForSystemMatching(SwccgGame game, String systemName, Filter siteFilter) {
        if (game == null || systemName == null || siteFilter == null) {
            return null;
        }
        for (LocationLayout layout : _locationLayouts) {
            if (systemName.equals(layout.getParentSystemTitle()) && layout instanceof AbstractLocationLayout) {
                for (LocationGroup group : ((AbstractLocationLayout) layout).getExistingGroupsInOrder()) {
                    List<PhysicalCard> tops = group.getTopCardsInGroup();
                    if (tops.isEmpty()) {
                        continue;
                    }
                    boolean allMatch = true;
                    for (PhysicalCard top : tops) {
                        if (!siteFilter.accepts(game, top)) {
                            allMatch = false;
                            break;
                        }
                    }
                    if (allMatch) {
                        return group;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Reorders top locations that already sit in the same LocationGroup so they
     * appear left-to-right in newTopOrder. Converted cards stay in the same
     * stack under the same top. An empty order does nothing.
     * @param game the game, or null if filter checks are not needed
     * @param filter location filter for the cards being rearranged, or null
     * @param newTopOrder requested left-to-right order of top location cards
     * @return true if applied or already matched; false if invalid
     */
    public boolean reorderTopLocationsInGroup(SwccgGame game, Filter filter, List<? extends PhysicalCard> newTopOrder) {
        if (newTopOrder == null || newTopOrder.isEmpty()) {
            return true;
        }
        LocationGroup group = findGroupContaining(newTopOrder.get(0));
        if (group == null) {
            return false;
        }
        boolean sameGroup = true;
        for (PhysicalCard card : newTopOrder) {
            if (findGroupContaining(card) != group) {
                sameGroup = false;
            }
            if (filter != null && game != null && !filter.accepts(game, card)) {
                return false;
            }
        }
        if (sameGroup) {
            return group.reorderTopLocations(newTopOrder);
        }
        // Sites in different groups can only be rearranged as a whole row chosen by a
        // filter (for example all sites of one starship), never by the unfiltered helper.
        if (filter == null || game == null) {
            return false;
        }
        return reorderTopLocationsAcrossGroups(newTopOrder);
    }

    /**
     * Rearranges sites that span several adjacent groups of one layout (for example a
     * starship's interior sites and its docking bay). newTopOrder must contain every top
     * location of each group involved, and those groups must be next to each other.
     * The stacks are merged into the leftmost involved group in the new order and the
     * other involved groups become empty. Converted cards stay under their tops.
     * @param newTopOrder requested left-to-right order of top location cards
     * @return true if applied; false if the cards are not a complete run of whole groups in one layout
     */
    private boolean reorderTopLocationsAcrossGroups(List<? extends PhysicalCard> newTopOrder) {
        AbstractLocationLayout layout = null;
        List<LocationLayout> layouts = new ArrayList<LocationLayout>();
        layouts.add(_holositeLayout);
        layouts.addAll(_locationLayouts);
        for (LocationLayout candidate : layouts) {
            if (candidate instanceof AbstractLocationLayout
                    && ((AbstractLocationLayout) candidate).findGroupContaining(newTopOrder.get(0)) != null) {
                layout = (AbstractLocationLayout) candidate;
                break;
            }
        }
        if (layout == null) {
            return false;
        }
        Set<Integer> requested = new HashSet<Integer>();
        for (PhysicalCard card : newTopOrder) {
            if (!requested.add(card.getCardId()) || layout.findGroupContaining(card) == null) {
                return false;
            }
        }
        List<LocationGroup> groupsInOrder = layout.getExistingGroupsInOrder();
        List<LocationGroup> involved = new ArrayList<LocationGroup>();
        int firstIndex = -1;
        for (int i = 0; i < groupsInOrder.size(); i++) {
            LocationGroup candidate = groupsInOrder.get(i);
            boolean any = false;
            for (PhysicalCard top : candidate.getTopCardsInGroup()) {
                if (requested.contains(top.getCardId())) {
                    any = true;
                }
            }
            if (any) {
                if (firstIndex >= 0 && firstIndex + involved.size() != i) {
                    return false; // involved groups are not adjacent
                }
                if (firstIndex < 0) {
                    firstIndex = i;
                }
                involved.add(candidate);
            }
        }
        Map<Integer, List<PhysicalCard>> stackByTop = new HashMap<Integer, List<PhysicalCard>>();
        List<PhysicalCard> oldTops = new ArrayList<PhysicalCard>();
        List<List<PhysicalCard>> oldGaps = new ArrayList<List<PhysicalCard>>();
        for (LocationGroup candidate : involved) {
            if (!oldTops.isEmpty()) {
                oldGaps.add(new LinkedList<PhysicalCard>()); // no gap list between two groups
            }
            List<List<PhysicalCard>> stacks = candidate.getCardsInGroup();
            for (int s = 0; s < stacks.size(); s++) {
                List<PhysicalCard> stack = stacks.get(s);
                if (stack.isEmpty()) {
                    continue;
                }
                stackByTop.put(stack.get(0).getCardId(), stack);
                oldTops.add(stack.get(0));
            }
            for (List<PhysicalCard> gap : candidate.getBetweenGaps()) {
                oldGaps.add(new LinkedList<PhysicalCard>(gap));
            }
        }
        if (stackByTop.size() != newTopOrder.size()) {
            return false; // must rearrange every site of each involved group
        }
        List<List<PhysicalCard>> newStacks = new ArrayList<List<PhysicalCard>>();
        for (PhysicalCard card : newTopOrder) {
            List<PhysicalCard> stack = stackByTop.get(card.getCardId());
            if (stack == null) {
                return false; // not a top location
            }
            newStacks.add(stack);
        }
        // The surviving group now accepts every site any merged group accepted, and the emptied groups accept
        // nothing, so later deployments (placement, conversion, uniqueness) look at the merged row.
        Filter[] mergedFilters = new Filter[involved.size()];
        for (int i = 0; i < involved.size(); i++) {
            mergedFilters[i] = involved.get(i).getFilters();
        }
        for (int i = 1; i < involved.size(); i++) {
            involved.get(i).clearLocations();
            involved.get(i).setFilters(Filters.none);
        }
        involved.get(0).replaceStacks(newStacks, oldTops, oldGaps);
        involved.get(0).setFilters(Filters.or(mergedFilters));
        involved.get(0).setMerged();
        return true;
    }

    /**
     * Reorders top locations inside the given group. newTopOrder cards must already be tops in that group.
     * @param game the game, or null if extra checks are not needed
     * @param group the group to reorder
     * @param newTopOrder requested left-to-right order of top location cards
     * @return true if applied or already matched; false if invalid
     */
    public boolean reorderTopLocationsInGroup(SwccgGame game, LocationGroup group, List<? extends PhysicalCard> newTopOrder) {
        if (newTopOrder == null || newTopOrder.isEmpty()) {
            return true;
        }
        if (group == null) {
            return false;
        }
        for (PhysicalCard card : newTopOrder) {
            if (findGroupContaining(card) != group) {
                return false;
            }
        }
        return group.reorderTopLocations(newTopOrder);
    }

    /**
     * Reorders every stack in the group by a permutation of 0..size-1.
     * An empty permutation does nothing. Same order is allowed.
     * @param group the group to reorder
     * @param permutation new left-to-right stack indexes
     * @return true if applied or already matched; false if invalid
     */
    public boolean reorderStacksInGroup(LocationGroup group, List<Integer> permutation) {
        if (permutation == null || permutation.isEmpty()) {
            return true;
        }
        if (group == null) {
            return false;
        }
        return group.reorderStacks(permutation);
    }

    /**
     * Remove any empty starship or vehicle location layouts that are related to a persona.
     */
    public void removeEmptyStarshipOrVehicleLayouts() {
        for (Iterator<LocationLayout> iterator = _locationLayouts.iterator(); iterator.hasNext(); ) {
            LocationLayout layout = iterator.next();
            if (layout.getParentStarshipOrVehicleCard() != null) {
                if (layout.getLocationsInOrder().isEmpty()) {
                    // Remove the current element from the iterator and the list.
                    iterator.remove();
                }
            }
        }
    }
}
