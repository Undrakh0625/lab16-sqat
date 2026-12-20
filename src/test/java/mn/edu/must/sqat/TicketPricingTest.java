package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * ЭХЛЭЛИЙН тестүүд — ангиудын ДУНДААС авсан "аюулгүй" утгууд.
 *
 * <p>Эдгээр бүгд ногоон. Гэхдээ Лаб 9, 11-ийн сургамжийг сана:
 * хамралт өндөр, тест ногоон байлаа гээд код зөв гэсэн үг БИШ.
 * Таны ажил: спецификациас ЗААГ утгын тестүүд нэмж зөрүүг илрүүлэх.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        // Лаб 11-ийн 'сул assert'-ын жишээ: чиглэлийг л шалгаж байна, ХЭМЖЭЭГ биш.
        // Спецификаци яг хэд гэж хэлж байгааг тестээр шалгах нь ТАНЫ даалгавар.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    @ParameterizedTest(name = "basePrice({0}) == {1}")
    @CsvSource({"0, 0", "5, 0", "6, 5000", "17, 5000", "18, 10000", "64, 10000", "65, 4000", "120, 4000"})
    @DisplayName("basePrice: бүх ангийн зааг утгууд (T2-T5)")
    void basePriceAtBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age));
    }

    @ParameterizedTest(name = "basePrice({0}) throws")
    @ValueSource(ints = {-1, 121})
    @DisplayName("basePrice: мужаас гадуур нас (T1)")
    void basePriceOutOfRangeThrows(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) == {3}")
    @CsvSource({"30, true, 1, 12000", "12, true, 1, 6000", "70, true, 1, 4800", "3, true, 1, 0",
        "30, false, 1, 10000", "30, false, 9, 10000", "30, false, 10, 8500", "30, true, 10, 10200"})
    @DisplayName("finalPrice: нэмэгдэл ба бүлгийн хөнгөлөлт (T6-T10)")
    void finalPriceMatchesSpec(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize));
    }

    @ParameterizedTest(name = "groupSize {0} throws")
    @ValueSource(ints = {0, -1})
    @DisplayName("finalPrice: groupSize < 1 (T10)")
    void finalPriceInvalidGroupThrows(int groupSize) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, groupSize));
    }

    @Test
    @DisplayName("mutation: хүүхэд, амралтын өдөр, 10 хүн = 5100")
    void childWeekendGroupExact() {
        // 5000 -> +20% = 6000 -> -15% = 5100. price / 5 болон * 85 / 100 мөрийн
        // арифметик мутантуудыг (/ -> *, + -> -) нэг дор барина.
        assertEquals(5100, tp.finalPrice(12, true, 10));
    }

    @Test
    @DisplayName("mutation: 65 настай ахмад, амралтын өдөр, 10 хүн = 4080")
    void seniorBoundaryWeekendGroupExact() {
        // age >= 65 нөхцөлийн зааг мутант (>= -> >) 65 настайг 10000 руу оруулбал
        // 10200 гарч тест унана. 4000 -> 4800 -> 4080.
        assertEquals(4080, tp.finalPrice(65, true, 10));
    }
}
