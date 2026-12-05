import java.util.*;

public class TVScheduler implements Scheduler {
    private Set<Slot> programSlots = new HashSet<>();

    @Override
    public void addSlot(Slot program){
        programSlots.add(program);
    }
    
    @Override
    public Set<List<Slot>> match(Set<String> programs){
        Set<String> programsToWatch = programs;
        Set<Slot> searchedPrograms = new HashSet<>(); 
    
        for(Slot slot : programSlots){
            if(programsToWatch.contains(slot.program())){
                searchedPrograms.add(slot);
            }
        }  

        List<Slot> searchedProgramsSorted = new ArrayList<>(searchedPrograms);
        searchedProgramsSorted.sort(Comparator.comparingInt(slot -> slot.atH() * 60 + slot.atM())); 


        Set<List<Slot>> searchedProgramsSet = new HashSet<>();
        List<Slot> emptySlots = new ArrayList<>();
        Set<String> chosenPrograms = new HashSet<>();
        backTrack(emptySlots, searchedProgramsSorted, searchedProgramsSet, 0, programs, chosenPrograms);

        return searchedProgramsSet; 
    }

    private void backTrack(List<Slot>currentSlots, List<Slot>remainingSlots, Set<List<Slot>>searchedProgramsSet, int index, Set<String>programs, Set<String> chosenPrograms){

    for (int i = index; i < remainingSlots.size(); i++){

        boolean overlaps = false;
        Slot splot = remainingSlots.get(i);
        int splotBeginning = splot.atH() * 60 + splot.atM();
        int splotEnd = splotBeginning + splot.duration();

        if (chosenPrograms.contains(splot.program())) continue;

        for(Slot splatoon : currentSlots){
               
            int splatoonBeginning = splatoon.atH() * 60 + splatoon.atM();
            int splatoonEnd = splatoonBeginning + splatoon.duration();

            if(splotBeginning <= splatoonEnd && splatoonBeginning <= splotEnd){
                overlaps = true;
                break;
            }           
        }
               
        if(!overlaps){

            currentSlots.add(splot);
            chosenPrograms.add(splot.program());
      
            backTrack(currentSlots, remainingSlots, searchedProgramsSet, i + 1, programs, chosenPrograms);
  
            currentSlots.remove(currentSlots.size() - 1);
            chosenPrograms.remove(splot.program());
        
        }
   
    }
    if (currentSlots.size() == programs.size()) {
        List<Slot> searchedProgramList = new ArrayList<>(currentSlots);
        searchedProgramsSet.add(searchedProgramList);
    }
    }
}

