package com.wastemanagement.tools;

import com.wastemanagement.model.CollectionArea;
import com.wastemanagement.model.DashboardSummary;
import com.wastemanagement.model.NamedTotal;
import com.wastemanagement.model.User;
import com.wastemanagement.model.WasteCategory;
import com.wastemanagement.model.WasteCollection;
import com.wastemanagement.ui.LoginFrame;
import com.wastemanagement.ui.MainFrame;
import com.wastemanagement.ui.UiTheme;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.RepaintManager;
import javax.swing.SwingUtilities;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Renders the real Swing screens from the sample CSV files.
 * These images are screen captures of the application classes, not hand-drawn mockups.
 * They do not require MySQL. The running application still reads MySQL.
 */
public final class ScreenRenderer {

    private static final DateTimeFormatter MONTH =
            DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private ScreenRenderer() {
    }

    public static void render(Path output) throws Exception {
        Files.createDirectories(output);
        List<WasteCategory> categories = readCategories(Path.of("database", "sample_categories.csv"));
        List<CollectionArea> areas = readAreas(Path.of("database", "sample_areas.csv"));
        List<WasteCollection> collections = readCollections(Path.of("database", "sample_collections.csv"));
        DashboardSummary summary = summary(collections, areas.size());
        List<NamedTotal> byCategory = group(collections, true);
        List<NamedTotal> byArea = group(collections, false);
        List<NamedTotal> byMonth = months(collections);
        User admin = new User(1, "admin", "System Administrator", "Admin", "Active");
        SwingUtilities.invokeAndWait(() -> {
            try {
                UiTheme.install();
                LoginFrame login = new LoginFrame();
                login.setLocation(40, 40);
                capture(login, output.resolve("01_login.png"));
                login.dispose();

                MainFrame frame = MainFrame.preview(admin);
                frame.setLocation(20, 20);
                frame.getDashboardFrame().display(summary, byCategory, byMonth);
                frame.showPreview("dashboard");
                capture(frame, output.resolve("02_dashboard.png"));

                frame.getCategoryFrame().display(categories);
                frame.getCategoryFrame().selectFirstRow();
                frame.showPreview("categories");
                capture(frame, output.resolve("03_categories.png"));

                frame.getAreaFrame().display(areas);
                frame.getAreaFrame().selectFirstRow();
                frame.showPreview("areas");
                capture(frame, output.resolve("04_areas.png"));

                frame.getCollectionFrame().display(collections, categories, areas);
                frame.getCollectionFrame().selectFirstRow();
                frame.showPreview("collections");
                capture(frame, output.resolve("05_collections.png"));

                frame.getReportsFrame().display(collections, byCategory, byArea, byMonth, categories, areas);
                frame.showPreview("reports");
                capture(frame, output.resolve("06_reports.png"));
                frame.getReportsFrame().showChartsTab();
                frame.setSize(1200, 1240);
                frame.validate();
                capture(frame, output.resolve("07_report_charts.png"));
                frame.dispose();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });
        System.out.println("Screens written to " + output.toAbsolutePath());
    }

    private static void capture(JFrame frame, Path file) throws IOException {
        frame.setVisible(true);
        frame.validate();
        BufferedImage image = new BufferedImage(frame.getWidth(), frame.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        RepaintManager manager = RepaintManager.currentManager(frame);
        boolean buffered = manager.isDoubleBufferingEnabled();
        manager.setDoubleBufferingEnabled(false);
        frame.printAll(graphics);
        manager.setDoubleBufferingEnabled(buffered);
        graphics.dispose();
        ImageIO.write(image, "png", file.toFile());
    }

    private static DashboardSummary summary(List<WasteCollection> rows, int areas) {
        DashboardSummary summary = new DashboardSummary();
        summary.setAreaCount(areas);
        summary.setRecordCount(rows.size());
        BigDecimal kilograms = BigDecimal.ZERO;
        int pending = 0;
        int completed = 0;
        for (WasteCollection row : rows) {
            if ("Pending".equals(row.getCollectionStatus())) {
                pending++;
            } else {
                completed++;
                kilograms = kilograms.add(row.getQuantityKg());
            }
        }
        summary.setPendingCount(pending);
        summary.setCompletedCount(completed);
        summary.setCollectedKg(kilograms.setScale(2, RoundingMode.HALF_UP));
        return summary;
    }

    private static List<NamedTotal> group(List<WasteCollection> rows, boolean category) {
        Map<String, BigDecimal> kilograms = new LinkedHashMap<String, BigDecimal>();
        Map<String, Integer> counts = new LinkedHashMap<String, Integer>();
        for (WasteCollection row : rows) {
            if ("Pending".equals(row.getCollectionStatus())) {
                continue;
            }
            String name = category ? row.getCategoryName() : row.getAreaName();
            BigDecimal current = kilograms.containsKey(name) ? kilograms.get(name) : BigDecimal.ZERO;
            kilograms.put(name, current.add(row.getQuantityKg()));
            counts.put(name, Integer.valueOf((counts.containsKey(name) ? counts.get(name).intValue() : 0) + 1));
        }
        List<NamedTotal> totals = new ArrayList<NamedTotal>();
        for (String name : kilograms.keySet()) {
            totals.add(new NamedTotal(name, kilograms.get(name).setScale(2, RoundingMode.HALF_UP), counts.get(name).intValue()));
        }
        Collections.sort(totals, new Comparator<NamedTotal>() {
            @Override
            public int compare(NamedTotal left, NamedTotal right) {
                return right.getKilograms().compareTo(left.getKilograms());
            }
        });
        return totals;
    }

    private static List<NamedTotal> months(List<WasteCollection> rows) {
        Map<String, BigDecimal> kilograms = new LinkedHashMap<String, BigDecimal>();
        Map<String, Integer> counts = new LinkedHashMap<String, Integer>();
        for (WasteCollection row : rows) {
            if ("Pending".equals(row.getCollectionStatus())) {
                continue;
            }
            String key = YearMonth.from(row.getCollectionDate()).toString();
            BigDecimal current = kilograms.containsKey(key) ? kilograms.get(key) : BigDecimal.ZERO;
            kilograms.put(key, current.add(row.getQuantityKg()));
            counts.put(key, Integer.valueOf((counts.containsKey(key) ? counts.get(key).intValue() : 0) + 1));
        }
        List<String> keys = new ArrayList<String>(kilograms.keySet());
        Collections.sort(keys);
        List<NamedTotal> totals = new ArrayList<NamedTotal>();
        for (String key : keys) {
            totals.add(new NamedTotal(
                    YearMonth.parse(key).format(MONTH),
                    kilograms.get(key).setScale(2, RoundingMode.HALF_UP),
                    counts.get(key).intValue()));
        }
        return totals;
    }

    private static List<WasteCategory> readCategories(Path path) throws IOException {
        List<WasteCategory> rows = new ArrayList<WasteCategory>();
        for (List<String> cells : readCsv(path)) {
            WasteCategory category = new WasteCategory();
            category.setCategoryId(Integer.parseInt(cells.get(0)));
            category.setCategoryName(cells.get(1));
            category.setDescription(cells.get(2));
            category.setWasteType(cells.get(3));
            category.setRecyclingStatus(cells.get(4));
            rows.add(category);
        }
        return rows;
    }

    private static List<CollectionArea> readAreas(Path path) throws IOException {
        List<CollectionArea> rows = new ArrayList<CollectionArea>();
        for (List<String> cells : readCsv(path)) {
            CollectionArea area = new CollectionArea();
            area.setAreaId(Integer.parseInt(cells.get(0)));
            area.setAreaName(cells.get(1));
            area.setLocation(cells.get(2));
            area.setWardNumber(cells.get(3));
            area.setResponsiblePerson(cells.get(4));
            area.setContactNumber(cells.get(5));
            area.setStatus(cells.get(6));
            rows.add(area);
        }
        return rows;
    }

    private static List<WasteCollection> readCollections(Path path) throws IOException {
        List<WasteCollection> rows = new ArrayList<WasteCollection>();
        for (List<String> cells : readCsv(path)) {
            WasteCollection item = new WasteCollection();
            item.setCollectionId(Integer.parseInt(cells.get(0)));
            item.setCollectionDate(LocalDate.parse(cells.get(1)));
            item.setAreaName(cells.get(2));
            item.setCategoryName(cells.get(3));
            item.setQuantityKg(new BigDecimal(cells.get(4)).setScale(2, RoundingMode.HALF_UP));
            item.setCollectorName(cells.get(5));
            item.setCollectionStatus(cells.get(6));
            item.setRemarks(cells.get(7));
            item.setAreaId(Integer.parseInt(cells.get(8)));
            item.setCategoryId(Integer.parseInt(cells.get(9)));
            rows.add(item);
        }
        return rows;
    }

    private static List<List<String>> readCsv(Path path) throws IOException {
        String text = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        if (text.startsWith("\uFEFF")) {
            text = text.substring(1);
        }
        List<List<String>> rows = new ArrayList<List<String>>();
        List<String> row = new ArrayList<String>();
        StringBuilder cell = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (quoted) {
                if (ch == '"') {
                    if (i + 1 < text.length() && text.charAt(i + 1) == '"') {
                        cell.append('"');
                        i++;
                    } else {
                        quoted = false;
                    }
                } else {
                    cell.append(ch);
                }
            } else if (ch == '"') {
                quoted = true;
            } else if (ch == ',') {
                row.add(cell.toString());
                cell.setLength(0);
            } else if (ch == '\n') {
                row.add(cell.toString());
                cell.setLength(0);
                if (!(row.size() == 1 && row.get(0).isEmpty())) {
                    rows.add(row);
                }
                row = new ArrayList<String>();
            } else if (ch != '\r') {
                cell.append(ch);
            }
        }
        if (cell.length() > 0 || !row.isEmpty()) {
            row.add(cell.toString());
            rows.add(row);
        }
        if (!rows.isEmpty()) {
            rows.remove(0);
        }
        return rows;
    }
}
