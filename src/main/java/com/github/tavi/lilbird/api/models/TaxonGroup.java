package com.github.tavi.lilbird.api.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import lombok.NoArgsConstructor;


/** A group of {@link TaxonCard}s that fit into a specific species range. */
@Data @NoArgsConstructor
public class TaxonGroup {

    /** Compares two taxons by their species count, in ascending order. */
    public static int compareBySpecies(TaxonCard a, TaxonCard b) {
        return Integer.compare(a.getSpeciesCount(), b.getSpeciesCount());
    }

    /**
     * Groups the given cards by their species count. <p>
     * Grouping by ranges of 10 (e.g. 1-9, 10-19, 20-29, ...)
     * is <b>prefered</b>. <p>
     * If the result contains only <b>one</b> group, 
     * regroups the cards by the exact number of species. <p>
     * If the result contains only <b>two</b> groups,
     * regroups <b>the first group</b> by the exact number of species.
     * Leaves the second group untouched.
     */
    public static List<TaxonGroup> createGroups(List<TaxonCard> fromCards) {
        List<TaxonGroup> result = new ArrayList<>();

        TaxonGroupsBuilder by10Builder = new TaxonGroupsBuilder();
        by10Builder.groupBy(fromCards, species -> species / 10 * 10);
        if (by10Builder.isEmpty())
            return Collections.emptyList();

        // Unwrap the first group, if needed
        if (by10Builder.size() <= 2) {
            List<TaxonCard> firstGroup = by10Builder.popFirst();
            TaxonGroupsBuilder byExactBuilder = new TaxonGroupsBuilder();
            byExactBuilder.groupBy(firstGroup, species -> species);
            result.addAll(byExactBuilder.build());
        }
        // Add remaining groups, if any
        if (!by10Builder.isEmpty()) {
            result.addAll(by10Builder.build());
        }

        return result;
    }


    /** 
     * A helper class that groups {@link TaxonCard}s into {@link TaxonGroup}s
     * by the common ranges of species in taxon.
     */
    private static class TaxonGroupsBuilder {

        TreeMap<Integer,List<TaxonCard>> groups = new TreeMap<>();

        /**
         * Groups the cards by some species range.
         * 
         * @param rangeSupplier Converts the {@link TaxonCard#getSpeciesCount()}
         *                      into corresponding range.
         */
        void groupBy(List<TaxonCard> cards, Function<Integer,Integer> rangeSupplier) {
            for (TaxonCard card : cards) {
                groups
                    .computeIfAbsent(
                        rangeSupplier.apply(card.getSpeciesCount()),
                        k -> new ArrayList<>()
                    )
                    .add(card);
            } 
        }

        int size() {
            return groups.size();
        }

        boolean isEmpty() {
            return groups.isEmpty();
        }

        /** Removes and returns the first group of cards. */
        List<TaxonCard> popFirst() {
            Map.Entry<Integer,List<TaxonCard>> firstEntry = groups.firstEntry();
            groups.remove(firstEntry.getKey());
            return firstEntry.getValue();
        }

        /** Builds a list of taxon groups; each group is assigned a specific species range. */
        List<TaxonGroup> build() {
            return groups.entrySet()
                .stream()
                .map(e -> new TaxonGroup(e.getValue()))
                .toList();
        }

    }
    


    List<TaxonCard> cardsInGroup;

    /** Calls {@link #setCardsInGroup(List)} on initialization. */
    private TaxonGroup(List<TaxonCard> fromCards) {
        setCardsInGroup(fromCards);
    }


    /** 
     * Sets the contained cards and sorts the list by species count.
     * <p>
     * <b>Note</b>: This method is only for the Jackson library.
     * Prefer using {@link TaxonGroup#createGroups(List)} instead.
     */
    @JsonProperty("cards_in_group")
    public void setCardsInGroup(List<TaxonCard> cards) {
        // May be immutable
        cardsInGroup = new ArrayList<>(cards);
        cardsInGroup.sort(TaxonGroup::compareBySpecies);
    }

    /** @return The minimum number of taxon species in this group. */
    @JsonProperty(
        value = "min_species",
        access = JsonProperty.Access.READ_ONLY
    )
    public int getMinSpecies() {
        TaxonCard first = cardsInGroup.get(0);
        return first.getSpeciesCount();
    }

    /** @return The maximum number of taxon species in this group. */
    @JsonProperty(
        value = "max_species",
        access = JsonProperty.Access.READ_ONLY
    )
    public int getMaxSpecies() {
        TaxonCard last = cardsInGroup.get(cardsInGroup.size() - 1);
        return last.getSpeciesCount();
    }

    /** @return {@code true} if all of the taxons in this group share the same species count. */
    @JsonIgnore
    public boolean isSharedSpeciesCount() {
        return getMinSpecies() == getMaxSpecies();
    }

}
