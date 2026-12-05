import java.lang.reflect.*;
import java.util.*;

public class AnnotationBasedHelper implements SQLiteHelper {


    public String toSQL(Object object, String tableName){
        Class c = object.getClass();
        String className = c.getName();
        Field[]  classFields = c.getFields();
        HashMap<String, String> fieldsInfo = new HashMap<String, String>();


        for(Field f : classFields){
            String fieldName =  f.getName();
            if(f.isAnnotationPresent(SQL.class)){
                if((f.getType() == int.class) || (f.getType() == long.class) || (f.getType() == Integer.class) || (f.getType() == Long.class)){
                    fieldsInfo.put(fieldName, "INTEGER");
                }
                if((f.getType() == float.class) || (f.getType() == double.class) || (f.getType() == Float.class) || (f.getType() == Double.class)){
                    fieldsInfo.put(fieldName, "REAL");
                }
                if(f.getType() == String.class){
                    fieldsInfo.put(fieldName, "TEXT");
                }
            }


        }

        ArrayList<String> fieldColumns = new ArrayList<>();
        for(Map.Entry<String, String> field : fieldsInfo.entrySet()){
            String fieldType = field.getValue();
            String fieldName = field.getKey();
            fieldColumns.add(fieldName + " " + fieldType);
        }

        String result = "CREATE TABLE " + tableName + " (" + String.join(", ",fieldColumns) + ");";

        return result;
    }

}
