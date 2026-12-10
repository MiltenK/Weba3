import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.itmo.web.AreaChecker;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestAreaChecker {

    @ParameterizedTest
    @CsvSource({
            "0.5, -0.5, 1, true",
            "1, -1, 2, true",
            "2, 2, 1, false",
            "1, 1, 1, true"
    })
    void testValid(double x, double y, double r, boolean expectedResult) {
        assertEquals(expectedResult, AreaChecker.isValid(x, y, r));
    }

    @ParameterizedTest
    @CsvSource({
            "0.5, -0.5, 1, true",
            "1, -1, 2, true"
    })
    void testHit(double x, double y, double r, boolean expectedResult) {
        assertEquals(expectedResult, AreaChecker.isHit(x, y, r));
    }
}//
