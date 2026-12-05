import java.util.*;
import java.io.*;


class JavaGradesHelper implements GradesHelper {

    private HashMap<Integer, String> studentMap = new HashMap<>();
    private HashMap<String, ArrayList<Double>> gradeMap = new HashMap<>();


    @Override
    public void loadStudents(String file) {

        try(Scanner studentLoader = new Scanner(new File(file))){

        studentLoader.useDelimiter("[;\n]+");

        while(studentLoader.hasNextLine()){
            String line = studentLoader.nextLine().trim();

            if(line.isEmpty()) continue;

            String[] lineSplit = line.split(";");
        
            if(lineSplit.length != 3) continue;
            
            int studentID = Integer.parseInt(lineSplit[0].trim());
            String fullName = lineSplit[1].trim() + ";" + lineSplit[2].trim();
            studentMap.put(studentID, fullName);

        }
        } catch(FileNotFoundException e){
            System.out.println("File not found");
        }
}

    @Override
    public void loadScoring(String file)
            throws GradesHelper.RangeConflictException, GradesHelper.MarkConflictException {
            
            try(Scanner gradeLoader = new Scanner(new File(file))){
                
            gradeLoader.useDelimiter("[;\n]+");

            while(gradeLoader.hasNext()){
                ArrayList<Double> gradeRange = new ArrayList<>();
                String gradeName = gradeLoader.next().trim();

                if(gradeName.isEmpty()) continue;

                while(gradeRange.size() < 2 && gradeLoader.hasNextDouble()) gradeRange.add(gradeLoader.nextDouble());
                
                if(gradeRange.size() != 2) throw new GradesHelper.MarkConflictException(gradeName); 
                
                double rangeMin = gradeRange.get(0);
                double rangeMax = gradeRange.get(1);

                if(gradeMap.containsKey(gradeName)){
                    ArrayList<Double> existingRange = gradeMap.get(gradeName);
                    if(!existingRange.equals(gradeRange)) throw new GradesHelper.MarkConflictException(gradeName);
                } else {
                    
                    for(Map.Entry<String, ArrayList<Double>> entry : gradeMap.entrySet()){
                        ArrayList<Double> existingRange = entry.getValue();
                        double min = existingRange.get(0);
                        double max = existingRange.get(1);
                        if(rangeMin <= max && min <= rangeMax) throw new GradesHelper.RangeConflictException();
                    }
                    gradeMap.put(gradeName, gradeRange);
                }
        }

        } catch(FileNotFoundException e){
            System.out.println("File not found");
        }
    }
    

    @Override
    public Map<Integer, String> generateGrades(String data) throws GradesHelper.AssessmentImpossible {

        HashMap<String, ArrayList<Double>> assessmentMap = new HashMap<>();
        try(Scanner studentAssessmentLoader = new Scanner(new File(data))){

            studentAssessmentLoader.useDelimiter("[;\n]+");
            while(studentAssessmentLoader.hasNextLine()){
                String line = studentAssessmentLoader.nextLine().trim();

                if(line.isEmpty()) continue;

                String[] splitInfo = line.split(";");
                if(splitInfo.length < 3) continue; 

                String firstName = splitInfo[0].trim();
                String lastName = splitInfo[1].trim();

                ArrayList<Double> studentGrades = new ArrayList<>();
                for(int i = 2; i < splitInfo.length; i++) studentGrades.add(Double.parseDouble(splitInfo[i].trim()));

    
                String fullName = firstName + ";" + lastName;
                assessmentMap.put(fullName, studentGrades);
            }
            } catch(FileNotFoundException e){
                System.out.println("File not found");
            }

        Map<Integer, String> outputMap = new HashMap<>();
        for(Map.Entry<String, ArrayList<Double>> assessmentMapEntry : assessmentMap.entrySet()){
            ArrayList<Double> gradesList = assessmentMapEntry.getValue();
            String gradesHolder = assessmentMapEntry.getKey();

            Integer gradesHolderID = null; 
            for(Map.Entry<Integer, String> studentMapEntry : studentMap.entrySet()){
                if(gradesHolder.trim().equals(studentMapEntry.getValue().trim())){
                    gradesHolderID = studentMapEntry.getKey();
                    break;
                }
            }
        
            if(gradesHolderID == null){
                String[] name = gradesHolder.split(";", 2);
                String firstName = name[0].trim();
                String lastName = name[1].trim();
                throw new GradesHelper.AssessmentImpossible(firstName, lastName);
            }


        Double sumOfGrades = 0.0;
        for(Double g : gradesList) sumOfGrades += g;

        Double gradeAverage = sumOfGrades/gradesList.size();

        String outputGrade = null;
        for(Map.Entry<String, ArrayList<Double>> gradeMapEntry : gradeMap.entrySet()){
            String gradeName = gradeMapEntry.getKey();
            ArrayList<Double> range = gradeMapEntry.getValue();

            double rangeMin = range.get(0);
            double rangeMax = range.get(1);
            if(gradeAverage >= rangeMin && gradeAverage <= rangeMax){
                outputGrade = gradeName;
                break;
            }

        }
        if(outputGrade == null){ 
            String[] name = gradesHolder.split(";", 2);
            String firstName = name[0].trim();
            String lastName = name[1].trim();
            throw new GradesHelper.AssessmentImpossible(firstName, lastName);
        }

        outputMap.put(gradesHolderID, outputGrade);
    
    }
    return outputMap;
}
}

