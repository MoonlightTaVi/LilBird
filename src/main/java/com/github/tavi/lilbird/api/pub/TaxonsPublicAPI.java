package com.github.tavi.lilbird.api.pub;

import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.github.tavi.lilbird.api.models.TaxonCard;
import com.github.tavi.lilbird.api.models.TaxonGroup;
import com.github.tavi.lilbird.services.TaxonService;
import com.github.tavi.lilbird.util.enums.TaxonType;


/**
 * @see com.github.tavi.lilbird.models.entities.Taxon
 * @see TaxonomyService
 */
@RestController
@RequestMapping("api/v1/taxons")
public class TaxonsPublicAPI {

    @Autowired
    TaxonService service;


    /**
     * Filters the taxons by the taxon type/name and the species length.
     */
    @GetMapping("/filter/{taxonType}")
    public ResponseEntity<List<TaxonCard>> getBySpecies(
            @PathVariable(
                "taxonType"
            ) TaxonType taxonType,
            @RequestParam(
                name = "species"
            ) int species,
            @RequestParam(
                name = "range", 
                required = false, 
                defaultValue = "0"
            ) int range,
            @RequestParam(
                name = "locale",
                required = false,
                defaultValue = "en"
            ) Locale locale
        ) 
    {
        return ResponseEntity.ok(
            service.filterBySpeciesRange(
                taxonType, 
                species, 
                range,
                locale
            )
        );
    }

    /** Filters taxons and groups them by species ranges. */
    @GetMapping("/filter/{taxonType}/group")
    public ResponseEntity<List<TaxonGroup>> groupBySpecies(
            @PathVariable(
                "taxonType"
            ) TaxonType taxonType,
            @RequestParam(
                name = "species"
            ) int species,
            @RequestParam(
                name = "range", 
                required = false, 
                defaultValue = "0"
            ) int range,
            @RequestParam(
                name = "locale",
                required = false,
                defaultValue = "en"
            ) Locale locale
        ) 
    {
        List<TaxonCard> cards = service.filterBySpeciesRange(
            taxonType, 
            species, 
            range, 
            locale
        );
        return ResponseEntity.ok(TaxonGroup.createGroups(cards));
    }

}
