package com.wastemanagement;

import com.wastemanagement.tools.SampleChartExporter;
import com.wastemanagement.tools.ScreenRenderer;
import com.wastemanagement.ui.LoginFrame;
import com.wastemanagement.ui.UiTheme;

import javax.swing.SwingUtilities;
import java.nio.file.Path;

/**
 * Entry point for the Waste Management System.
 * Layers: Swing screens, service classes, and JDBC data-access classes.
 */
public final class WasteManagementApp {

    private WasteManagementApp() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && "--export-charts".equals(args[0])) {
            Path output = args.length > 1 ? Path.of(args[1]) : Path.of("docs", "charts");
            SampleChartExporter.export(output);
            return;
        }
        if (args.length > 0 && "--render-screens".equals(args[0])) {
            Path output = args.length > 1 ? Path.of(args[1]) : Path.of("docs", "screens");
            ScreenRenderer.render(output);
            return;
        }
        SwingUtilities.invokeLater(() -> {
            UiTheme.install();
            new LoginFrame().setVisible(true);
        });
    }
}
