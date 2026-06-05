package com.femzyk;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.scene.text.FontPosture;
import javafx.stage.*;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.*;

/**
 * EmployeeApp — Main JavaFX Application
 *
 * Features:
 *  - Full CRUD: Add, Edit, Delete employees
 *  - SQLite persistence via DatabaseManager (survives restarts)
 *  - Function interface + Stream API demonstrations
 *  - Age filter with GT / LT / EQ toggle
 *  - Stream output console
 *
 * Author: Olufemi Keripe (femzyk)
 * CS 1102 Unit 8 — University of the People
 */
public class EmployeeApp extends Application {

    // ── Observable collection bound to TableView ──
    private final ObservableList<Employee> masterList = FXCollections.observableArrayList();

    // ── DB layer ──
    private final DatabaseManager db = DatabaseManager.getInstance();

    // ── Function Interface: Employee -> "Name -- Department" ──
    private final Function<Employee, String> nameAndDeptFunction =
            emp -> emp.getName() + "  --  " + emp.getDepartment();

    // ── Age filter state ──
    // filterMode: 0 = Greater Than (>), 1 = Less Than (<), 2 = Equal To (=)
    private int filterMode = 0;
    private Predicate<Employee> ageFilter = emp -> emp.getAge() > 30;

    // ── UI references ──
    private TableView<Employee> tableView;
    private TextArea            outputArea;
    private Slider              ageSlider;
    private Label               sliderLabel;
    private Label               avgSalaryLabel;
    private Label               countLabel;
    private Label               statusLabel;
    private Button              filterModeBtn; // toggles >, <, =

    // ══════════════════════════════════════════════════════
    // START
    // ══════════════════════════════════════════════════════
    @Override
    public void start(Stage primaryStage) {
        masterList.addAll(db.getAllEmployees());

        primaryStage.setTitle("femzyk | Employee Management System  -  CS 1102 Unit 8");
        primaryStage.setOnCloseRequest(e -> {
            db.close();
            Platform.exit();
        });

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #1a1a2e;");
        root.setTop(buildHeader());
        root.setCenter(buildCenter());
        root.setBottom(buildStatusBar());

        Scene scene = new Scene(root, 1150, 740);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();

        updateStats(masterList);
    }

    // ══════════════════════════════════════════════════════
    // HEADER
    // ══════════════════════════════════════════════════════
    private Node buildHeader() {
        VBox header = new VBox(4);
        header.setPadding(new Insets(16, 28, 12, 28));
        header.setStyle("-fx-background-color: linear-gradient(to right, #0d47a1, #1565c0, #1976d2);");

        Label title = new Label("Employee Management System");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.setTextFill(Color.WHITE);

        Label sub = new Label(
            "CS 1102 Unit 8  |  Function Interface & Stream API  |  Author: Olufemi Keripe (femzyk)  |  SQLite Persistence");
        sub.setFont(Font.font("Arial", 12));
        sub.setTextFill(Color.rgb(200, 220, 255));

        header.getChildren().addAll(title, sub);
        return header;
    }

    // ══════════════════════════════════════════════════════
    // CENTER
    // ══════════════════════════════════════════════════════
    private Node buildCenter() {
        HBox center = new HBox(12);
        center.setPadding(new Insets(12));
        center.setStyle("-fx-background-color: #16213e;");

        VBox leftPane = new VBox(10);
        HBox.setHgrow(leftPane, Priority.ALWAYS);
        leftPane.getChildren().add(buildTableSection());

        VBox rightPane = new VBox(10);
        rightPane.setPrefWidth(440);
        rightPane.setMinWidth(380);
        rightPane.getChildren().addAll(buildControlPanel(), buildOutputPanel());

        center.getChildren().addAll(leftPane, rightPane);
        return center;
    }

    // ══════════════════════════════════════════════════════
    // TABLE SECTION
    // ══════════════════════════════════════════════════════
    private Node buildTableSection() {
        VBox box = new VBox(8);
        VBox.setVgrow(box, Priority.ALWAYS);

        Label tableTitle = new Label("  Employee Dataset  (SQLite: " + DatabaseManager.getDbPath() + ")");
        tableTitle.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        tableTitle.setTextFill(Color.rgb(130, 180, 255));

        Button btnAdd    = makeCrudButton("+ Add",    "#2e7d32");
        Button btnEdit   = makeCrudButton("Edit",     "#1565c0");
        Button btnDelete = makeCrudButton("Delete",   "#c62828");

        btnAdd.setOnAction(e    -> showAddDialog());
        btnEdit.setOnAction(e   -> showEditDialog());
        btnDelete.setOnAction(e -> deleteSelected());

        HBox toolbar = new HBox(8, tableTitle, new Pane(), btnAdd, btnEdit, btnDelete);
        HBox.setHgrow(toolbar.getChildren().get(1), Priority.ALWAYS);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(4, 4, 4, 4));

        tableView = new TableView<>();
        tableView.setStyle(
            "-fx-background-color: #0f0f1a;" +
            "-fx-table-cell-border-color: #2a2a4a;" +
            "-fx-control-inner-background: #1a1a2e;" +
            "-fx-control-inner-background-alt: #16213e;"
        );
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tableView.setPlaceholder(new Label("No employees found."));
        VBox.setVgrow(tableView, Priority.ALWAYS);

        tableView.setRowFactory(tv -> {
            TableRow<Employee> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) showEditDialog();
            });
            return row;
        });

        TableColumn<Employee, Integer> colId = new TableColumn<>("#");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setMaxWidth(45);
        colId.setMinWidth(35);
        styleCol(colId, "#89b4fa");

        TableColumn<Employee, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        styleCol(colName, "#cdd6f4");

        TableColumn<Employee, Integer> colAge = new TableColumn<>("Age");
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colAge.setMaxWidth(55);
        styleCol(colAge, "#cdd6f4");

        TableColumn<Employee, String> colDept = new TableColumn<>("Department");
        colDept.setCellValueFactory(new PropertyValueFactory<>("department"));
        styleCol(colDept, "#cdd6f4");

        TableColumn<Employee, Double> colSalary = new TableColumn<>("Salary ($)");
        colSalary.setCellValueFactory(new PropertyValueFactory<>("salary"));
        colSalary.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) { setText(null); return; }
                setText(String.format("%,.2f", val));
                setStyle("-fx-text-fill: #a6e3a1; -fx-alignment: CENTER-RIGHT; -fx-font-weight: bold;");
            }
        });

        tableView.getColumns().addAll(colId, colName, colAge, colDept, colSalary);
        tableView.setItems(masterList);

        HBox stats = new HBox(24);
        stats.setPadding(new Insets(6, 12, 6, 12));
        stats.setStyle("-fx-background-color: #0d1b3e; -fx-background-radius: 6;");

        countLabel = new Label("Count: " + masterList.size());
        countLabel.setTextFill(Color.rgb(137, 180, 250));
        countLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        avgSalaryLabel = new Label("Avg Salary: --");
        avgSalaryLabel.setTextFill(Color.rgb(166, 227, 161));
        avgSalaryLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        Label tip = new Label("Double-click a row to edit");
        tip.setTextFill(Color.rgb(108, 112, 134));
        tip.setFont(Font.font("Arial", FontPosture.ITALIC, 11));

        Pane spacer = new Pane();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        stats.getChildren().addAll(countLabel, avgSalaryLabel, spacer, tip);

        box.getChildren().addAll(toolbar, tableView, stats);
        return box;
    }

    // ══════════════════════════════════════════════════════
    // CONTROL PANEL
    // ══════════════════════════════════════════════════════
    private Node buildControlPanel() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #0f0f1a; -fx-background-radius: 8;");

        Label title = new Label("Stream API Operations");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        title.setTextFill(Color.rgb(130, 180, 255));

        // ── Age Filter Row ──
        Label ageTitle = new Label("Age Filter:");
        ageTitle.setTextFill(Color.LIGHTGRAY);
        ageTitle.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        // Toggle button cycles through >, <, =
        filterModeBtn = new Button(">");
        filterModeBtn.setPrefWidth(36);
        filterModeBtn.setStyle(
            "-fx-background-color: #e65100; -fx-text-fill: white;" +
            "-fx-font-size: 14px; -fx-font-weight: bold;" +
            "-fx-background-radius: 5; -fx-cursor: hand;");
        filterModeBtn.setOnAction(e -> cycleFilterMode());

        ageSlider = new Slider(16, 65, 30);
        ageSlider.setShowTickLabels(true);
        ageSlider.setShowTickMarks(true);
        ageSlider.setMajorTickUnit(10);
        ageSlider.setBlockIncrement(1);
        ageSlider.setSnapToTicks(false);
        HBox.setHgrow(ageSlider, Priority.ALWAYS);

        sliderLabel = new Label("Age > 30");
        sliderLabel.setTextFill(Color.rgb(250, 179, 135));
        sliderLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        sliderLabel.setMinWidth(70);

        // Update label and predicate live as slider moves
        ageSlider.valueProperty().addListener((obs, o, n) -> updateAgeFilterLabel());

        HBox sliderRow = new HBox(6, filterModeBtn, ageSlider, sliderLabel);
        sliderRow.setAlignment(Pos.CENTER_LEFT);

        // Helper label explaining the toggle
        Label hint = new Label("Click  >  to toggle between  >  <  =");
        hint.setTextFill(Color.rgb(108, 112, 134));
        hint.setFont(Font.font("Arial", FontPosture.ITALIC, 11));

        // Stream buttons
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);

        Button b1 = makeStreamButton("Show All",             "#1565c0");
        Button b2 = makeStreamButton("Apply Age Filter",     "#2e7d32");
        Button b3 = makeStreamButton("Name + Dept Function", "#6a1b9a");
        Button b4 = makeStreamButton("Avg Salary",           "#e65100");
        Button b5 = makeStreamButton("Salary Statistics",    "#00695c");
        Button b6 = makeStreamButton("Group by Dept",        "#1565c0");
        Button b7 = makeStreamButton("Top Earner",           "#c62828");
        Button b8 = makeStreamButton("andThen() Chain",      "#4527a0");
        Button b9 = makeStreamButton("Reset View",           "#37474f");

        b1.setOnAction(e -> showAll());
        b2.setOnAction(e -> applyAgeFilter());
        b3.setOnAction(e -> showNameAndDept());
        b4.setOnAction(e -> showAvgSalary());
        b5.setOnAction(e -> showSalaryStats());
        b6.setOnAction(e -> showGroupedByDept());
        b7.setOnAction(e -> showTopEarner());
        b8.setOnAction(e -> showAndThen());
        b9.setOnAction(e -> resetView());

        grid.add(b1, 0, 0); grid.add(b2, 1, 0);
        grid.add(b3, 0, 1); grid.add(b4, 1, 1);
        grid.add(b5, 0, 2); grid.add(b6, 1, 2);
        grid.add(b7, 0, 3); grid.add(b8, 1, 3);
        grid.add(b9, 0, 4);

        for (int i = 0; i < 2; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setHgrow(Priority.ALWAYS);
            cc.setFillWidth(true);
            grid.getColumnConstraints().add(cc);
        }

        box.getChildren().addAll(title, ageTitle, sliderRow, hint, new Separator(), grid);
        return box;
    }

    // ── Cycle through >, <, = filter modes ──
    private void cycleFilterMode() {
        filterMode = (filterMode + 1) % 3;
        String[] symbols = {">", "<", "="};
        String[] colors  = {"#e65100", "#1565c0", "#2e7d32"};
        filterModeBtn.setText(symbols[filterMode]);
        filterModeBtn.setStyle(
            "-fx-background-color: " + colors[filterMode] + "; -fx-text-fill: white;" +
            "-fx-font-size: 14px; -fx-font-weight: bold;" +
            "-fx-background-radius: 5; -fx-cursor: hand;");
        updateAgeFilterLabel();
    }

    // ── Rebuild predicate and label based on current mode + slider value ──
    private void updateAgeFilterLabel() {
        int t = (int) ageSlider.getValue();
        String[] symbols = {">", "<", "="};
        String sym = symbols[filterMode];
        sliderLabel.setText("Age " + sym + " " + t);

        switch (filterMode) {
            case 0: ageFilter = emp -> emp.getAge() >  t; break; // Greater than
            case 1: ageFilter = emp -> emp.getAge() <  t; break; // Less than
            case 2: ageFilter = emp -> emp.getAge() == t; break; // Equal to
        }
    }

    // ══════════════════════════════════════════════════════
    // OUTPUT CONSOLE
    // ══════════════════════════════════════════════════════
    private Node buildOutputPanel() {
        VBox box = new VBox(6);
        VBox.setVgrow(box, Priority.ALWAYS);

        Label lbl = new Label("Stream Output Console");
        lbl.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        lbl.setTextFill(Color.rgb(130, 180, 255));

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setWrapText(false);
        VBox.setVgrow(outputArea, Priority.ALWAYS);
        outputArea.setStyle(
            "-fx-control-inner-background: #0f0f1a;" +
            "-fx-text-fill: #a6e3a1;" +
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 12px;" +
            "-fx-border-color: #1565c0;" +
            "-fx-border-radius: 4;"
        );

        box.getChildren().addAll(lbl, outputArea);
        return box;
    }

    // ══════════════════════════════════════════════════════
    // STATUS BAR
    // ══════════════════════════════════════════════════════
    private Node buildStatusBar() {
        HBox bar = new HBox(16);
        bar.setPadding(new Insets(5, 16, 5, 16));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color: #0d47a1;");

        statusLabel = new Label("Ready");
        statusLabel.setTextFill(Color.rgb(180, 210, 255));
        statusLabel.setFont(Font.font("Arial", 11));

        Label right = new Label(
            "CS 1102-01  |  AY2026-T4  |  University of the People  |  femzyk v1.0.0");
        right.setTextFill(Color.rgb(140, 170, 220));
        right.setFont(Font.font("Arial", 11));

        Pane spacer = new Pane();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        bar.getChildren().addAll(statusLabel, spacer, right);
        return bar;
    }

    // ══════════════════════════════════════════════════════
    // CRUD — ADD
    // ══════════════════════════════════════════════════════
    private void showAddDialog() {
        Stage dialog = buildDialog("Add New Employee");
        VBox form = buildForm(null);

        Button btnSave   = makeDialogButton("Save",   "#2e7d32");
        Button btnCancel = makeDialogButton("Cancel", "#37474f");

        btnCancel.setOnAction(e -> dialog.close());
        btnSave.setOnAction(e -> {
            Employee emp = extractFromForm(form);
            if (emp == null) return;
            int newId = db.insertEmployee(emp);
            emp.setId(newId);
            masterList.add(emp);
            updateStats(masterList);
            tableView.scrollTo(emp);
            tableView.getSelectionModel().select(emp);
            setStatus("Employee '" + emp.getName() + "' added successfully.");
            dialog.close();
        });

        HBox btnRow = new HBox(10, btnSave, btnCancel);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        VBox root = new VBox(14, form, btnRow);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #1a1a2e;");

        dialog.setScene(new Scene(root, 380, 320));
        dialog.showAndWait();
    }

    // ══════════════════════════════════════════════════════
    // CRUD — EDIT
    // ══════════════════════════════════════════════════════
    private void showEditDialog() {
        Employee selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select an employee to edit.");
            return;
        }

        Stage dialog = buildDialog("Edit Employee - " + selected.getName());
        VBox form = buildForm(selected);

        Button btnSave   = makeDialogButton("Update", "#1565c0");
        Button btnCancel = makeDialogButton("Cancel", "#37474f");

        btnCancel.setOnAction(e -> dialog.close());
        btnSave.setOnAction(e -> {
            Employee updated = extractFromForm(form);
            if (updated == null) return;
            updated.setId(selected.getId());
            if (db.updateEmployee(updated)) {
                selected.setName(updated.getName());
                selected.setAge(updated.getAge());
                selected.setDepartment(updated.getDepartment());
                selected.setSalary(updated.getSalary());
                tableView.refresh();
                updateStats(masterList);
                setStatus("Employee '" + selected.getName() + "' updated.");
            } else {
                showAlert("Update Failed", "Could not update employee in database.");
            }
            dialog.close();
        });

        HBox btnRow = new HBox(10, btnSave, btnCancel);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        VBox root = new VBox(14, form, btnRow);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #1a1a2e;");

        dialog.setScene(new Scene(root, 380, 320));
        dialog.showAndWait();
    }

    // ══════════════════════════════════════════════════════
    // CRUD — DELETE
    // ══════════════════════════════════════════════════════
    private void deleteSelected() {
        Employee selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select an employee to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete " + selected.getName() + "?");
        confirm.setContentText("This action cannot be undone.");
        styleAlert(confirm);

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (db.deleteEmployee(selected.getId())) {
                    masterList.remove(selected);
                    updateStats(masterList);
                    setStatus("Employee '" + selected.getName() + "' deleted.");
                } else {
                    showAlert("Delete Failed", "Could not delete employee from database.");
                }
            }
        });
    }

    // ══════════════════════════════════════════════════════
    // FORM (shared by Add & Edit)
    // ══════════════════════════════════════════════════════
    private VBox buildForm(Employee existing) {
        VBox form = new VBox(10);

        TextField tfName   = styledField("Full Name",  existing != null ? existing.getName() : "");
        TextField tfAge    = styledField("Age",        existing != null ? String.valueOf(existing.getAge()) : "");
        TextField tfDept   = styledField("Department", existing != null ? existing.getDepartment() : "");
        TextField tfSalary = styledField("Salary ($)", existing != null ? String.valueOf(existing.getSalary()) : "");

        tfName.setId("name");
        tfAge.setId("age");
        tfDept.setId("dept");
        tfSalary.setId("salary");

        form.getChildren().addAll(
            formRow("Full Name:",  tfName),
            formRow("Age:",        tfAge),
            formRow("Department:", tfDept),
            formRow("Salary ($):", tfSalary)
        );
        return form;
    }

    private Employee extractFromForm(VBox form) {
        try {
            TextField tfName   = (TextField) form.lookup("#name");
            TextField tfAge    = (TextField) form.lookup("#age");
            TextField tfDept   = (TextField) form.lookup("#dept");
            TextField tfSalary = (TextField) form.lookup("#salary");

            String name   = tfName.getText().trim();
            int    age    = Integer.parseInt(tfAge.getText().trim());
            String dept   = tfDept.getText().trim();
            double salary = Double.parseDouble(tfSalary.getText().trim());

            if (name.isEmpty() || dept.isEmpty()) {
                showAlert("Validation", "Name and Department cannot be empty.");
                return null;
            }
            if (age < 16 || age > 100) {
                showAlert("Validation", "Age must be between 16 and 100.");
                return null;
            }
            if (salary < 0) {
                showAlert("Validation", "Salary cannot be negative.");
                return null;
            }
            return new Employee(name, age, dept, salary);

        } catch (NumberFormatException ex) {
            showAlert("Validation Error", "Age must be a whole number and Salary a valid number.");
            return null;
        }
    }

    // ══════════════════════════════════════════════════════
    // STREAM OPERATIONS
    // ══════════════════════════════════════════════════════

    private void showAll() {
        tableView.setItems(masterList);
        updateStats(masterList);
        printConsole("SHOW ALL EMPLOYEES  (" + masterList.size() + " total)",
            masterList.stream()
                .map(e -> String.format("%-18s | Age: %2d | %-14s | $%,.2f",
                    e.getName(), e.getAge(), e.getDepartment(), e.getSalary()))
                .collect(Collectors.joining("\n")));
        setStatus("Showing all " + masterList.size() + " employees.");
    }

    private void applyAgeFilter() {
        int threshold = (int) ageSlider.getValue();
        String[] symbols = {">", "<", "="};
        String sym = symbols[filterMode];

        List<Employee> filtered = masterList.stream()
                .filter(ageFilter)
                .collect(Collectors.toList());

        ObservableList<Employee> obs = FXCollections.observableArrayList(filtered);
        tableView.setItems(obs);
        updateStats(obs);

        printConsole(
            "AGE FILTER  stream().filter(age " + sym + " " + threshold + ")  [" + filtered.size() + " results]",
            filtered.isEmpty() ? "  No employees match this filter." :
            filtered.stream()
                .map(e -> String.format("%-18s | Age: %2d | %-14s | $%,.2f",
                    e.getName(), e.getAge(), e.getDepartment(), e.getSalary()))
                .collect(Collectors.joining("\n")));
        setStatus("Filter: age " + sym + " " + threshold + " — " + filtered.size() + " result(s).");
    }

    private void showNameAndDept() {
        List<String> result = masterList.stream()
                .map(nameAndDeptFunction)
                .collect(Collectors.toList());
        printConsole("FUNCTION INTERFACE  -  Function<Employee, String>",
            "nameAndDeptFunction = emp -> emp.getName() + \"  --  \" + emp.getDepartment()\n" +
            "Applied via stream().map(nameAndDeptFunction).collect(Collectors.toList())\n\n" +
            String.join("\n", result));
        setStatus("Function interface applied to " + result.size() + " employees.");
    }

    private void showAvgSalary() {
        int threshold = (int) ageSlider.getValue();
        String[] symbols = {">", "<", "="};
        String sym = symbols[filterMode];

        double avgAll = masterList.stream()
                .collect(Collectors.averagingDouble(Employee::getSalary));
        long filteredCount = masterList.stream().filter(ageFilter).count();
        double avgFiltered = filteredCount > 0
            ? masterList.stream().filter(ageFilter)
                .collect(Collectors.averagingDouble(Employee::getSalary))
            : 0.0;

        printConsole("AVERAGE SALARY  -  Collectors.averagingDouble()",
            String.format("  All Employees (%d)          : $%,.2f%n" +
                          "  Age %s %d (%d employees) : $%,.2f",
                masterList.size(), avgAll,
                sym, threshold, filteredCount,
                avgFiltered));
        setStatus(String.format("Avg salary (all): $%,.2f", avgAll));
    }

    private void showSalaryStats() {
        DoubleSummaryStatistics stats = masterList.stream()
                .mapToDouble(Employee::getSalary)
                .summaryStatistics();
        printConsole("SALARY STATISTICS  -  mapToDouble().summaryStatistics()",
            String.format(
                "  Count   : %d%n  Min     : $%,.2f%n  Max     : $%,.2f%n" +
                "  Average : $%,.2f%n  Total   : $%,.2f",
                stats.getCount(), stats.getMin(), stats.getMax(),
                stats.getAverage(), stats.getSum()));
        setStatus("Salary statistics computed for " + stats.getCount() + " employees.");
    }

    private void showGroupedByDept() {
        Map<String, List<Employee>> grouped = masterList.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment));

        StringBuilder sb = new StringBuilder();
        grouped.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    sb.append("  [").append(entry.getKey()).append("]  (")
                      .append(entry.getValue().size()).append(" employees)\n");
                    entry.getValue().forEach(e ->
                        sb.append("    -> ").append(e.getName())
                          .append("  |  Age: ").append(e.getAge())
                          .append("  |  $").append(String.format("%,.2f", e.getSalary()))
                          .append("\n"));
                    sb.append("\n");
                });
        printConsole("GROUP BY DEPARTMENT  -  Collectors.groupingBy(Employee::getDepartment)",
            sb.toString().trim());
        setStatus("Employees grouped into " + grouped.size() + " departments.");
    }

    private void showTopEarner() {
        masterList.stream()
            .max(Comparator.comparingDouble(Employee::getSalary))
            .ifPresent(emp -> {
                printConsole("TOP EARNER  -  Stream.max() + Optional.ifPresent()",
                    String.format("  Name       : %s%n  Age        : %d%n" +
                        "  Department : %s%n  Salary     : $%,.2f",
                        emp.getName(), emp.getAge(),
                        emp.getDepartment(), emp.getSalary()));
                setStatus("Top earner: " + emp.getName() +
                    " ($" + String.format("%,.2f", emp.getSalary()) + ")");
            });
    }

    private void showAndThen() {
        int threshold = (int) ageSlider.getValue();
        String[] symbols = {">", "<", "="};
        String sym = symbols[filterMode];

        Function<Employee, String> upperFunc =
                nameAndDeptFunction.andThen(String::toUpperCase);

        List<String> result = masterList.stream()
                .filter(ageFilter)
                .map(upperFunc)
                .collect(Collectors.toList());

        printConsole("andThen() COMPOSITION  (Age " + sym + " " + threshold + ")",
            "Function<Employee, String> composed =\n" +
            "    nameAndDeptFunction.andThen(String::toUpperCase)\n\n" +
            "Applied via stream().filter(ageFilter).map(composed):\n\n" +
            (result.isEmpty() ? "  No employees match filter." : String.join("\n", result)));
        setStatus("andThen() composition: " + result.size() + " result(s).");
    }

    private void resetView() {
        filterMode = 0;
        filterModeBtn.setText(">");
        filterModeBtn.setStyle(
            "-fx-background-color: #e65100; -fx-text-fill: white;" +
            "-fx-font-size: 14px; -fx-font-weight: bold;" +
            "-fx-background-radius: 5; -fx-cursor: hand;");
        ageSlider.setValue(30);
        ageFilter = emp -> emp.getAge() > 30;
        sliderLabel.setText("Age > 30");
        tableView.setItems(masterList);
        updateStats(masterList);
        outputArea.clear();
        outputArea.appendText("View reset. Showing all " + masterList.size() + " employees.\n");
        setStatus("View reset.");
    }

    // ══════════════════════════════════════════════════════
    // HELPERS
    // ══════════════════════════════════════════════════════

    private void updateStats(ObservableList<Employee> list) {
        countLabel.setText("Count: " + list.size());
        if (list.isEmpty()) { avgSalaryLabel.setText("Avg Salary: N/A"); return; }
        double avg = list.stream().collect(Collectors.averagingDouble(Employee::getSalary));
        avgSalaryLabel.setText(String.format("Avg Salary: $%,.2f", avg));
    }

    private void printConsole(String title, String content) {
        String div = "=".repeat(52);
        outputArea.clear();
        outputArea.appendText(div + "\n  " + title + "\n" + div + "\n");
        outputArea.appendText(content + "\n");
    }

    private void setStatus(String msg) {
        if (statusLabel != null) statusLabel.setText(msg);
    }

    private Stage buildDialog(String title) {
        Stage dialog = new Stage();
        dialog.setTitle(title);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setResizable(false);
        return dialog;
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        styleAlert(alert);
        alert.showAndWait();
    }

    private void styleAlert(Alert alert) {
        alert.getDialogPane().setStyle("-fx-background-color: #1a1a2e; -fx-text-fill: white;");
    }

    private Button makeStreamButton(String text, String color) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        String base = "-fx-background-color:" + color + ";-fx-text-fill:white;" +
                      "-fx-font-size:11px;-fx-font-weight:bold;" +
                      "-fx-background-radius:5;-fx-cursor:hand;-fx-padding:7 10 7 10;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(base.replace(color, "derive(" + color + ",30%)")));
        btn.setOnMouseExited(e  -> btn.setStyle(base));
        return btn;
    }

    private Button makeCrudButton(String text, String color) {
        Button btn = new Button(text);
        String base = "-fx-background-color:" + color + ";-fx-text-fill:white;" +
                      "-fx-font-size:12px;-fx-font-weight:bold;" +
                      "-fx-background-radius:5;-fx-cursor:hand;-fx-padding:5 14 5 14;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(base.replace(color, "derive(" + color + ",30%)")));
        btn.setOnMouseExited(e  -> btn.setStyle(base));
        return btn;
    }

    private Button makeDialogButton(String text, String color) {
        Button btn = new Button(text);
        btn.setPrefWidth(100);
        btn.setStyle("-fx-background-color:" + color + ";-fx-text-fill:white;" +
                     "-fx-font-weight:bold;-fx-background-radius:5;-fx-cursor:hand;");
        return btn;
    }

    private void styleCol(TableColumn<Employee, ?> col, String color) {
        col.setStyle("-fx-text-fill:" + color + ";-fx-alignment:CENTER-LEFT;");
    }

    private TextField styledField(String prompt, String value) {
        TextField tf = new TextField(value);
        tf.setPromptText(prompt);
        tf.setStyle(
            "-fx-background-color:#16213e;-fx-text-fill:white;" +
            "-fx-prompt-text-fill:gray;-fx-border-color:#1565c0;" +
            "-fx-border-radius:4;-fx-background-radius:4;-fx-padding:6;");
        return tf;
    }

    private HBox formRow(String label, TextField field) {
        Label lbl = new Label(label);
        lbl.setTextFill(Color.LIGHTGRAY);
        lbl.setFont(Font.font("Arial", 12));
        lbl.setMinWidth(100);
        HBox row = new HBox(10, lbl, field);
        HBox.setHgrow(field, Priority.ALWAYS);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
