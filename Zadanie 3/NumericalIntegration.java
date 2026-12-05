/**
 * Interfejs całkowania numerycznego funkcji jednej zmiennej.
 */
public interface NumericalIntegration {

    /**
     * Ustawienie funkcji do scałkowania numerycznego.
     *
     * @param f funkcja
     */
    void setFunction(Function f);

    /**
     * Obliczenie całki w zadanym zakresie liczb (range). Zakres należy podzielić na
     * wskazaną liczbę przedziałów (subintervals).
     *
     * @param range        zakres liczb, dla których wyznaczana jest całka
     * @param subintervals liczba podprzedziałów
     * @return wynik całkowania numerycznego
     */
    double integrate(Range range, int subintervals);
}
