package report.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Encapsula el rango de fechas recibido via query params ?from=&to=
 */
public class DateRangeParams {

    public final String from;
    public final String to;

    private DateRangeParams(String from, String to) {
        this.from = from;
        this.to = to;
    }

    public static DateRangeParams parse(String fromParam, String toParam) {
        String from, to;
        try {
            from = (fromParam != null && !fromParam.isBlank())
                    ? LocalDate.parse(fromParam).toString()
                    : LocalDate.now().minusMonths(1).toString();
            to = (toParam != null && !toParam.isBlank())
                    ? LocalDate.parse(toParam).toString()
                    : LocalDate.now().toString();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Formato de fecha inválido. Use YYYY-MM-DD");
        }
        if (LocalDate.parse(from).isAfter(LocalDate.parse(to))) {
            throw new IllegalArgumentException("'from' no puede ser posterior a 'to'");
        }
        return new DateRangeParams(from, to);
    }
}
