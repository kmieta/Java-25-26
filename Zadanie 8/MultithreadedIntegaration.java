import java.util.function.Function;
import java.util.function.DoubleUnaryOperator;
import java.util.concurrent.atomic.AtomicInteger;

public class MultithreadedIntegaration implements ParallelIntegaration {

    private volatile Function<Double, Double> f;
    private int threadNumber;
    private double result;
    private double dx;
    private double min;
    private int subintervals;
    private DoubleUnaryOperator unaryF;
    private AtomicInteger nextIndex;

    @Override
    public void setFunction(Function<Double, Double> function){
        f = function;
        unaryF = function::apply;
    }

    @Override
    public void setThreadsNumber(int threads){ threadNumber = threads; }

    @Override
    public void calc(Range range, int subintervals){

        Thread[] threads = new Thread[threadNumber];
        this.result = 0.0;
        this.dx = (range.max() - range.min())/subintervals;
        this.min = range.min();
        this.subintervals = subintervals;
        this.nextIndex = new AtomicInteger(0);

        for(int i = 0; i < threadNumber; i++){
            IntegrationThread iThread = new IntegrationThread();
            threads[i] = new Thread(iThread);
            threads[i].start();
        }

        for (Thread t : threads){
            try {
                t.join();
            } catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
        }

    }

    class IntegrationThread implements Runnable {

        public void run(){

            double localDx = dx;
            double localMin = min;
            double integral = 0.0;
            DoubleUnaryOperator f = unaryF;
            int localSubintervals = subintervals;

            while(true){
                int start = MultithreadedIntegaration.this.nextIndex.getAndAdd(10);
                if (start >= localSubintervals) break;
                int end = Math.min(start + 10, localSubintervals);
                
                for (int i = start; i < end; i++){
                    double x = localMin + i * localDx;
                    integral += f.applyAsDouble(x) * localDx;
                }
            }
            synchronized(MultithreadedIntegaration.this){ result += integral; }
        }
    }

    @Override
    public synchronized double getResult(){ return result; }

}


