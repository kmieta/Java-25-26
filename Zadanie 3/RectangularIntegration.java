import java.util.*;

public class RectangularIntegration implements NumericalIntegration {

    private Function function;

    @Override
    public void setFunction(Function f) {
        this.function = f;
    }

    @Override
    public double integrate(Range range, int subintervals) {

        Set<Range> domainExclusions = function.domainExclusions();
        Comparator<Range> rangeComparator = Comparator.comparingDouble(Range::min).thenComparingDouble(Range::max);
        TreeSet<Range> sortedExclusions = new TreeSet<>(rangeComparator);
        sortedExclusions.addAll(domainExclusions);


        List<double[]> mergedExclusions = new ArrayList<>();
        Iterator<Range> iterator = sortedExclusions.iterator();
        if (iterator.hasNext()) {
            Range current = iterator.next();
            double currentMin = current.min();
            double currentMax = current.max();

            while (iterator.hasNext()) {
                Range next = iterator.next();
                if (next.min() <= currentMax) {
                    currentMax = Math.max(currentMax, next.max());
                } else {
                    mergedExclusions.add(new double[]{currentMin, currentMax});
                    currentMin = next.min();
                    currentMax = next.max();
                }
            }          
            mergedExclusions.add(new double[]{currentMin, currentMax});
        }

        double dx = (range.max() - range.min())/(double)subintervals;
        double integral = 0.0;

        for (double i = range.min(); i < range.max(); i+=dx) {
            
            boolean excluded = false;
            double x = i + dx/2.0;

            if (x > range.max()) break; 

            for (double[] interval : mergedExclusions) {
                double min = interval[0];
                double max = interval[1];
                if (x >= min && x <= max) {
                    excluded = true;
                    break;
                }
            }

            if (excluded) continue; 

            double y = function.apply(x);
            double rectangleArea = y * dx;
            integral += rectangleArea;
        }

        return integral;
    }
}
