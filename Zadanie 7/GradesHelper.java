import java.util.Map;

/**
 * Interfejs pomocnika oceniania
 */
public interface GradesHelper {

    /**
     * Wyjątek zgłaszany, gdy przedziały dla dwóch ocen na siebie zachodzą.
     */
    class RangeConflictException extends Exception {
        private static final long serialVersionUID = -8152212610934429384L;
    }

    /**
     * Wyjątek zgłaszany, gdy w pliku z zasadami oceny ta sama ocena występuje
     * więcej niż jeden raz i jednocześnie dane przedziałów są różne.
     */
    class MarkConflictException extends Exception {
        private static final long serialVersionUID = 6771406201150967367L;

        private final String mark;

        /**
         * Konstruktor ustawiający pole mark.
         *
         * @param mark ocena, dla której wykryto konflikt
         */
        public MarkConflictException(String mark) {
            this.mark = mark;
        }

        public String getMark() {
            return mark;
        }
    }

    /**
     * Ocena studenta o podanych danych nie była możliwa.
     */
    class AssessmentImpossible extends Exception {
        private static final long serialVersionUID = 1174503033731861293L;

        private final String firstName;
        private final String lastName;

        /**
         * Konstruktor ustawiający dane studenta, którego nie udało się ocenić.
         *
         * @param firstName imię studenta
         * @param lastName  nazwisko studenta
         */
        public AssessmentImpossible(String firstName, String lastName) {
            this.firstName = firstName;
            this.lastName = lastName;
        }

        public String getFirstName() {
            return firstName;
        }

        public String getLastName() {
            return lastName;
        }
    }

    /**
     * Metoda powoduje wczytanie z pliku listy studentów.
     * Plik zawiera 3 kolumny rozdzielone średnikiem.
     * Format: IDStudenta;ImięStudenta;NazwiskoStudenta;
     *
     * @param file nazwa pliku do wczytania
     */
    void loadStudents(String file);

    /**
     * Metoda wczytuje zasady oceniania. Format:
     * ocena;min;max;
     *
     * @param file nazwa pliku z danymi
     * @throws RangeConflictException kolizja przedziałów
     * @throws MarkConflictException  ta sama ocena z różnym zakresem
     */
    void loadScoring(String file) throws RangeConflictException, MarkConflictException;

    /**
     * Metoda ocenia pracę studenta na podstawie pliku zawierającego:
     * Imię;Nazwisko;nota1;nota2;...;notaN;
     *
     * @param data plik z danymi
     * @return mapa: klucz — ID studenta, wartość — ocena
     * @throws AssessmentImpossible gdy nie można wyznaczyć oceny
     */
    Map<Integer, String> generateGrades(String data) throws AssessmentImpossible;
}
