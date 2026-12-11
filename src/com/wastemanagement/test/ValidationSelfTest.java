package com.wastemanagement.test;

import com.wastemanagement.exception.ValidationException;
import com.wastemanagement.model.WasteCollection;
import com.wastemanagement.util.CsvExporter;
import com.wastemanagement.util.PasswordUtil;
import com.wastemanagement.util.ValidationUtil;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Checks validation, password hashing and CSV writing without MySQL.
 * Run: java -cp out com.wastemanagement.test.ValidationSelfTest
 */
public final class ValidationSelfTest {

    private static int passed;

    private ValidationSelfTest() {
    }

    public static void main(String[] args) throws Exception {
        expectFail(() -> ValidationUtil.requireQuantity(""), "quantity required");
        expectFail(() -> ValidationUtil.requireQuantity("0"), "zero quantity");
        expectFail(() -> ValidationUtil.requireQuantity("-4"), "negative quantity");
        expectFail(() -> ValidationUtil.requireQuantity("12.345"), "three decimals");
        expectFail(() -> ValidationUtil.requireQuantity("abc"), "non numeric");
        BigDecimal quantity = ValidationUtil.requireQuantity("12.50");
        check(quantity.compareTo(new BigDecimal("12.50")) == 0, "quantity 12.50");
        expectFail(() -> ValidationUtil.requireCollectionDate("02-11-2026"), "bad date format");
        expectFail(() -> ValidationUtil.requireCollectionDate(LocalDate.now().plusDays(1).toString()), "future date");
        LocalDate yesterday = ValidationUtil.requireCollectionDate(LocalDate.now().minusDays(1).toString());
        check(yesterday.equals(LocalDate.now().minusDays(1)), "yesterday accepted");
        check(ValidationUtil.optionalDate("  ", "From date") == null, "blank optional date");
        check("9876500101".equals(ValidationUtil.requirePhone("9876500101")), "valid phone");
        expectFail(() -> ValidationUtil.requirePhone("12345"), "short phone");
        expectFail(() -> ValidationUtil.requirePhone("5876500101"), "phone starting digit");
        String admin = PasswordUtil.hashPassword("Admin@123");
        String staff = PasswordUtil.hashPassword("Staff@123");
        check(admin.length() == 64, "hash length");
        check(admin.equals(PasswordUtil.hashPassword("Admin@123")), "hash stable");
        check(!admin.equals(staff), "different passwords");
        check("de828849b9a47f5461b1f1a9a4ac4ad5f738867833a4d911a8974f0a198ec786".equals(admin),
                "admin hash matches the SQL script");
        check("f95d2bdf9a5b84c576e05eaddb1b5f40d8394b6b2aae4a5c1d0e54b7697056bc".equals(staff),
                "staff hash matches the SQL script");
        check(PasswordUtil.matches(admin, admin), "hash compare");
        check(!PasswordUtil.matches(admin, staff), "hash mismatch");

        WasteCollection row = new WasteCollection();
        row.setCollectionId(7);
        row.setCollectionDate(LocalDate.of(2026, 5, 4));
        row.setAreaName("Ward 1");
        row.setCategoryName("Organic Waste");
        row.setQuantityKg(new BigDecimal("220.00"));
        row.setCollectorName("Imran Sheikh");
        row.setCollectionStatus("Processed");
        row.setRemarks("Said \"extra\", then weighed");
        Path csv = Files.createTempFile("wms-self-test", ".csv");
        CsvExporter.writeCollections(java.util.Collections.singletonList(row), csv);
        String text = new String(Files.readAllBytes(csv), StandardCharsets.UTF_8);
        check(text.contains("\"Said \"\"extra\"\", then weighed\""), "csv quotes commas and quotes");
        check(text.startsWith("\uFEFFCollection ID"), "csv header");
        Files.deleteIfExists(csv);
        System.out.println("Self-test passed: " + passed + " checks.");
    }

    private static void expectFail(Action action, String name) {
        try {
            action.run();
            throw new AssertionError("Expected a validation error: " + name);
        } catch (ValidationException ex) {
            passed++;
        }
    }

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError(name);
        }
        passed++;
    }

    private interface Action {
        void run() throws ValidationException;
    }
}
