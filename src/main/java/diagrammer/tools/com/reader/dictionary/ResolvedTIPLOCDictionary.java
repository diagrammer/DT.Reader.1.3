/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package diagrammer.tools.com.reader.dictionary;

import diagrammer.tools.com.timeline.dictionary.di.DictionaryDI;
import diagrammer.tools.com.timeline.dictionary.location.Location;
import diagrammer.tools.com.timeline.dictionary.location.LocationDictionary;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 * @author supershaun
 */
public class ResolvedTIPLOCDictionary implements DictionaryDI<LocationDictionary>{
    private final Map<String, String> aliasToTiplocMap;
    private final Set<String> aliases;

    public ResolvedTIPLOCDictionary(Set<String> aliases, Map<String, String> aliasToTiplocMap) {
        this.aliases = aliases;
        this.aliasToTiplocMap = aliasToTiplocMap;
    }

    @Override
    public LocationDictionary createDictionary() {
        Map<String, Location> dictionary = aliases.
                stream().
                collect(
                        Collectors.toMap(
                                (alias) -> alias, 
                                (alias) -> new Location(alias, aliasToTiplocMap.getOrDefault(alias, ""), "")
                        )
                );
        
       return new LocationDictionary(dictionary);
    }
}
