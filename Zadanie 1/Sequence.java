import java.util.Arrays;

public class Sequence extends AbstractSequence {

    int deltaSegmentSize;
    int[] data; 
  
  
	@Override
	public int[] decode() {
        int[] data_local_decoded = new int[data.length];

            int sum_of_indexes = data[0];
            data_local_decoded[0] = data[0];
            for(int i = 1; i < data.length; i++){
                if((i  % (deltaSegmentSize + 1)) == 0) {
                    sum_of_indexes = data[i];
                    data_local_decoded[i] = sum_of_indexes;
                } else {
                    sum_of_indexes += data[i];
                    data_local_decoded[i] = sum_of_indexes;
                }
        
            }

        return data_local_decoded;

        
            
	}

    @Override
    public int[] encode(int deltaSegmentSize) {
             
    
        int[] data_local_encoded  = new int[data.length];
        int [] array_local_decoded = decode();

        for (int i = 0; i < data.length; i++) {
            if (i % (deltaSegmentSize+1) == 0) {
                data_local_encoded[i] = array_local_decoded[i];
            } else {
                data_local_encoded[i] = array_local_decoded[i] - array_local_decoded[i-1];
            }
        }

        return data_local_encoded;
    }

 
    @Override
	public boolean equals(int[] data, int deltaSegmentSize) {
            int[] equals_data = new int[data.length];

            int sum_of_indexes = data[0];
            for(int i = 0; i < data.length; i++){
                if((i  % (deltaSegmentSize + 1)) == 0) {
                    sum_of_indexes = data[i];
                    equals_data[i] = sum_of_indexes;
                } else {
                    sum_of_indexes += data[i];
                    equals_data[i] = sum_of_indexes;
                }
        
            }
        
        boolean result = Arrays.equals(equals_data, decode());
        return result;
	}

    @Override
	public void sequence(int[] data, int deltaSegmentSize) {
            this.deltaSegmentSize = deltaSegmentSize;
            this.data = new int[data.length];
            System.arraycopy(data, 0,this.data,0,data.length); 

        }

       
	}