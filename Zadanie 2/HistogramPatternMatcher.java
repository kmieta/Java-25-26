import java.util.*;

public class HistogramPatternMatcher extends AbstractHistogramPatternMatcher {

Map<Integer, Integer> valuesMap = new HashMap<>();

@Override
public void data(int value){

     valuesMap.put(value, valuesMap.getOrDefault(value, 0) + 1);

}

@Override
public Map<Integer, Integer> histogram(){
    TreeMap<Integer,Integer> sortedMap = new TreeMap<>(valuesMap);
    return sortedMap;
}

@Override
public Set<Integer> match(List<Integer> pattern){
    Map<Integer,Integer> sortedMap = this.histogram();
    Set<Integer> matchesSet = new HashSet<>();
    TreeMap<Integer,Integer> mapWithZeros = new TreeMap<>(sortedMap);

    if(sortedMap.size() == 0){
        return matchesSet;
    }
    
    int firstKey = mapWithZeros.firstKey();
    int lastKey = mapWithZeros.lastKey();

    for (int i = firstKey; i < lastKey; i++) {
        if (!mapWithZeros.containsKey(i)) {
            mapWithZeros.put(i, 0);
        }
    }

    
    List<Integer> keys = new ArrayList<>(mapWithZeros.keySet());

    for (int i = 0; i <= keys.size() - pattern.size(); i++) {
        boolean proportionMatches = true;
        double pivotValue = mapWithZeros.get(keys.get(i));

        for (int j = 0; j < pattern.size(); j++) {
            double expectedRatio = pattern.get(j);
            double currentValue = mapWithZeros.get(keys.get(i + j));
            double divisionValue;
           
            if (j == 0) {
                divisionValue = 1.0; 
            } else if (pivotValue == 0 && currentValue == 0) {
                divisionValue = 1.0;
            } else if (pivotValue == 0){
                divisionValue = Double.NaN;  
            } else {
                divisionValue = currentValue / pivotValue;
            }

            if (divisionValue != expectedRatio) {
                proportionMatches = false;
                break;
            }
        }

        if (proportionMatches) matchesSet.add(keys.get(i));
    }

    return matchesSet;
}






    public static void main(String[] args){

        HistogramPatternMatcher thing = new HistogramPatternMatcher();

        thing.data(5);
        thing.data(3);
        thing.data(4);
        thing.data(2);
        thing.data(5);
        thing.data(5);
        thing.data(4);
        thing.data(-1);
        thing.data(-2);
        thing.data(2);
        thing.data(3);
        thing.data(4);
        thing.data(6);
        thing.data(6);
        thing.data(6);
        thing.data(6);
        thing.data(6);
        thing.data(6);
        
 
            Set<Integer> MatchedPatternValues = thing.match(List.of(1, 1,0)); 

    System.out.println("Matches: " + MatchedPatternValues);


    }
    



}

