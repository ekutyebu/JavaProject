package com.iuc.manager.ui;

import com.iuc.manager.App;
import com.iuc.manager.model.Course;
import com.iuc.manager.model.User;
import com.iuc.manager.model.ExamResult;
import com.iuc.manager.service.*;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class MainDashboardController {

    @FXML
    private Label welcomeLabel;
    @FXML
    private Label roleLabel;
    @FXML
    private Label biometricStatusLabel;
    @FXML
    private VBox contentArea;
    @FXML
    private Button studentRegistryButton;
    @FXML
    private Button staffRegistryButton;
    @FXML
    private Button newsButton;
    @FXML
    private Button financeButton;
    @FXML
    private Button checkInButton;
    @FXML
    private Button courseManagementButton;
    @FXML
    private Button assignmentsButton;

    private final BiometricService biometricService;
    private final AttendanceService attendanceService;
    private final FinanceService financeService = new FinanceService();
    private final AcademicService academicService = new AcademicService();
    private final UserService userService = new UserService();
    private final NewsService newsService = new NewsService();
    private User currentUser;

    public MainDashboardController() {
        BiometricService bioService = new MockBiometricService();
        bioService.connect();
        this.biometricService = bioService;
        this.attendanceService = new AttendanceService(bioService);
    }

    @FXML
    public void initialize() {
        currentUser = AuthService.getCurrentUser();
        if (currentUser != null) {
            welcomeLabel.setText("Welcome, " + currentUser.getFullName());
            roleLabel.setText("Role: " + currentUser.getRole());
            configurePermissions();
            updateBiometricUI();
        }
    }

    private void updateBiometricUI() {
        if (attendanceService.isCurrentlyOnCampus(currentUser)) {
            biometricStatusLabel.setText("On Campus");
            biometricStatusLabel.setStyle(
                    "-fx-text-fill: white; -fx-background-color: #27ae60; -fx-padding: 5 10; -fx-background-radius: 5;");
        } else {
            biometricStatusLabel.setText("Off Campus");
            biometricStatusLabel.setStyle(
                    "-fx-text-fill: white; -fx-background-color: #7f8c8d; -fx-padding: 5 10; -fx-background-radius: 5;");
        }
    }

    private VBox createCard(String title, String value, String color) {
        VBox card = new VBox(5);
        card.setPadding(new javafx.geometry.Insets(15));
        card.setStyle("-fx-background-color: " + color
                + "; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 0);");
        card.setPrefWidth(200);

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }

    private void configurePermissions() {
        User.Role role = currentUser.getRole();

        // Registry Buttons visibility
        studentRegistryButton.setVisible(true);
        studentRegistryButton.setManaged(true);
        staffRegistryButton.setVisible(true);
        staffRegistryButton.setManaged(true);

        // Hide Student Registry from Students (they see Academics instead)
        if (role == User.Role.STUDENT) {
            studentRegistryButton.setVisible(false);
            studentRegistryButton.setManaged(false);
        }

        if (role == User.Role.SUPER_ADMIN || role == User.Role.ADMIN) {
            courseManagementButton.setVisible(true);
            courseManagementButton.setManaged(true);
        }

        // News visibility (All roles)
        newsButton.setVisible(true);
        newsButton.setManaged(true);

        // Finance visibility (Staff only)
        if (role != User.Role.STUDENT) {
            financeButton.setVisible(true);
            financeButton.setManaged(true);
        } else {
            checkInButton.setVisible(false);
            checkInButton.setManaged(false);
        }
    }

    @FXML
    private void handleHome() {
        contentArea.getChildren().clear();
        contentArea.setSpacing(20);

        Label title = new Label("University Intelligence Overview: "
                + (currentUser.getRole() == User.Role.SUPER_ADMIN ? "Global" : currentUser.getFaculty()));
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // Metrics - If not SuperAdmin, filter by faculty
        List<User> userScope = (currentUser.getRole() == User.Role.SUPER_ADMIN) ? userService.getAllUsers()
                : userService.getUsersForRegistry(currentUser);
        long students = userScope.stream().filter(u -> u.getRole() == User.Role.STUDENT).count();
        long staff = userScope.stream().filter(u -> u.getRole() == User.Role.LECTURER).count();
        int courseCount = academicService.getAllCourses().size();

        javafx.scene.layout.FlowPane cardRow = new javafx.scene.layout.FlowPane(20, 20);
        cardRow.getChildren().addAll(
                createCard("Total Students", String.valueOf(students), "#3498db"),
                createCard("Faculty Staff", String.valueOf(staff), "#e67e22"),
                createCard("Active Courses", String.valueOf(courseCount), "#9b59b6"),
                createCard("System Health", "Optimal", "#2ecc71"));

        // Population Chart
        PieChart chart = new PieChart();
        chart.getData().addAll(
                new PieChart.Data("Students", students),
                new PieChart.Data("Staff", staff));
        chart.setTitle("Institutional Presence");
        chart.setPrefHeight(250);

        // NEWS PREVIEW / SLIDER SECTION
        Label newsHeader = new Label("📣 Latest Announcements & Upcoming Events");
        newsHeader.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #c0392b;");

        VBox newsPreview = new VBox(10);
        newsPreview.setStyle(
                "-fx-background-color: #f1f2f6; -fx-padding: 15; -fx-border-radius: 8; -fx-background-radius: 8;");

        List<com.iuc.manager.model.News> latestNews = newsService.getAllNews();
        if (latestNews.size() > 3)
            latestNews = latestNews.subList(0, 3); // Top 3

        for (com.iuc.manager.model.News news : latestNews) {
            HBox newsLine = new HBox(10);
            newsLine.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            Label dateLbl = new Label("[" + news.getPublishedDate().toLocalDate() + "]");
            dateLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d;");
            Label titleLbl = new Label(news.getTitle());
            titleLbl.setStyle("-fx-font-weight: bold;");
            newsLine.getChildren().addAll(dateLbl, titleLbl);
            newsPreview.getChildren().add(newsLine);
        }

        if (latestNews.isEmpty()) {
            newsPreview.getChildren().add(new Label("No recent updates from the Rectorate."));
        }

        contentArea.getChildren().addAll(title, cardRow, chart, newsHeader, newsPreview);
        updateBiometricUI();
    }

    @FXML
    private void handleStudents() {
        handleRegistry(User.Role.STUDENT, "Institutional Student Registry");
    }

    @FXML
    private void handleStaff() {
        handleRegistry(User.Role.LECTURER, "Institutional Staff Registry");
    }

    @SuppressWarnings("unchecked")
    private void handleRegistry(User.Role filterRole, String titleText) {
        contentArea.getChildren().clear();
        contentArea.setSpacing(15);

        Label title = new Label(titleText);
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        TableView<User> table = new TableView<>();
        List<User> fullList = userService.getUsersForRegistry(currentUser);
        ObservableList<User> data = FXCollections.observableArrayList(
                fullList.stream().filter(u -> u.getRole() == filterRole).toList());

        System.out.println("DEBUG: Registry loaded " + data.size() + " " + filterRole + " entries.");

        TableColumn<User, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(u -> new ReadOnlyStringWrapper(u.getValue().getFullName()));

        TableColumn<User, String> emailCol = new TableColumn<>("Institutional Email");
        emailCol.setCellValueFactory(u -> new ReadOnlyStringWrapper(u.getValue().getEmail()));

        TableColumn<User, String> facultyCol = new TableColumn<>("Faculty");
        facultyCol.setCellValueFactory(u -> new ReadOnlyStringWrapper(u.getValue().getFaculty()));

        TableColumn<User, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(u -> new ReadOnlyStringWrapper(u.getValue().getDepartment()));

        table.getColumns().addAll(nameCol, emailCol, facultyCol, deptCol);

        if (filterRole == User.Role.LECTURER) {
            TableColumn<User, String> coursesCol = new TableColumn<>("Courses Taught");
            coursesCol.setCellValueFactory(
                    u -> new ReadOnlyStringWrapper(academicService.getCoursesTaughtByLecturer(u.getValue().getId())));
            table.getColumns().add(coursesCol);
        }
        table.setItems(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(400);

        table.setRowFactory(tv -> {
            javafx.scene.control.TableRow<User> row = new javafx.scene.control.TableRow<>();
            row.setStyle("-fx-text-fill: black; -fx-padding: 5;");
            return row;
        });

        HBox actions = new HBox(10);
        Button addBtn = new Button("+ Enroll " + (filterRole == User.Role.STUDENT ? "Student" : "Lecturer"));
        addBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        addBtn.setOnAction(e -> showAddUserDialog(data, filterRole));

        Button deleteBtn = new Button("Retire Record");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        deleteBtn.setOnAction(e -> {
            User selected = table.getSelectionModel().getSelectedItem();
            if (selected != null && selected.getId() != currentUser.getId()) {
                if (userService.deleteUser(selected.getId())) {
                    data.remove(selected);
                }
            }
        });

        Label statsLabel = new Label("Count: " + data.size());
        statsLabel.setStyle("-fx-font-style: italic; -fx-text-fill: #7f8c8d;");

        actions.getChildren().add(statsLabel);

        // Only Admins can modify records
        if (currentUser.getRole() == User.Role.SUPER_ADMIN || currentUser.getRole() == User.Role.ADMIN) {
            actions.getChildren().add(0, addBtn);
            actions.getChildren().add(1, deleteBtn);
        }

        if (currentUser.getRole() == User.Role.SUPER_ADMIN) {
            ComboBox<String> filterCombo = new ComboBox<>();
            filterCombo.getItems().addAll("Show All", "Engineering", "Sciences", "Business", "Arts", "Health Sciences");
            filterCombo.setPromptText("Filter by Faculty");
            filterCombo.setOnAction(e -> {
                String selected = filterCombo.getValue();
                if (selected == null || selected.equals("Show All")) {
                    data.setAll(fullList.stream().filter(u -> u.getRole() == filterRole).toList());
                } else {
                    data.setAll(userService
                            .getUsersForRegistry(new User(0, "", "", "", "", "", selected, User.Role.ADMIN, 0))
                            .stream().filter(u -> u.getRole() == filterRole).toList());
                }
            });
            actions.getChildren().add(new Label("  Jump to Faculty:"));
            actions.getChildren().add(filterCombo);
        }

        actions.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        VBox.setVgrow(table, Priority.ALWAYS);
        contentArea.getChildren().addAll(title, table, actions);
    }

    private void showAddUserDialog(ObservableList<User> data, User.Role forcedRole) {
        // Updated dialog to respect the forced role
        javafx.scene.control.Dialog<User> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Enroll New " + forcedRole);
        dialog.setHeaderText("Add an individual to the institutional database.");

        javafx.scene.control.ButtonType enrollButtonType = new javafx.scene.control.ButtonType("Enroll",
                javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(enrollButtonType, javafx.scene.control.ButtonType.CANCEL);

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        javafx.scene.control.TextField username = new javafx.scene.control.TextField();
        javafx.scene.control.TextField fullName = new javafx.scene.control.TextField();
        javafx.scene.control.ComboBox<String> facultyCombo = new javafx.scene.control.ComboBox<>();
        facultyCombo.getItems().addAll("Engineering", "Sciences", "Business", "Arts", "Health Sciences");
        facultyCombo.setValue(currentUser.getFaculty().equals("Global") ? "Engineering" : currentUser.getFaculty());

        grid.add(new Label("Username:"), 0, 0);
        grid.add(username, 1, 0);
        grid.add(new Label("Full Name:"), 0, 1);
        grid.add(fullName, 1, 1);
        grid.add(new Label("Role:"), 0, 2);
        grid.add(new Label(forcedRole.toString()), 1, 2);
        grid.add(new Label("Faculty:"), 0, 3);
        grid.add(facultyCombo, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == enrollButtonType) {
                User newUser = new User(0, username.getText(), fullName.getText(), "", "", "", facultyCombo.getValue(),
                        forcedRole, 4000.0);
                data.add(newUser);
                return newUser;
            }
            return null;
        });
        dialog.showAndWait();
    }

    @FXML
    private void handleAdmin() {
        handleStudents(); // Default to students
    }

    @FXML
    private void handleNews() {
        contentArea.getChildren().clear();
        contentArea.setSpacing(15);

        Label title = new Label("Institutional Announcements");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        contentArea.getChildren().add(title);

        if (currentUser.getRole() == User.Role.SUPER_ADMIN || currentUser.getRole() == User.Role.ADMIN) {
            Button postBtn = new Button("+ Post Institutional Announcement");
            postBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
            postBtn.setOnAction(e -> showPostNewsDialog());
            contentArea.getChildren().add(postBtn); // Added to end for safety, or at index 1 if preferred
        }

        for (com.iuc.manager.model.News news : newsService.getAllNews()) {
            VBox newsCard = new VBox(5);
            newsCard.setStyle(
                    "-fx-background-color: #f9f9f9; -fx-padding: 15; -fx-border-color: #ddd; -fx-border-radius: 5;");

            Label newsTitle = new Label(news.getTitle());
            newsTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

            Label newsMeta = new Label(
                    "Published by " + news.getAuthor() + " on " + news.getPublishedDate().toLocalDate());
            newsMeta.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");

            Label newsContent = new Label(news.getContent());
            newsContent.setWrapText(true);

            newsCard.getChildren().addAll(newsTitle, newsMeta, newsContent);
            contentArea.getChildren().add(newsCard);
        }

        if (contentArea.getChildren()
                .size() <= ((currentUser.getRole() == User.Role.SUPER_ADMIN || currentUser.getRole() == User.Role.ADMIN)
                        ? 2
                        : 1)) {
            contentArea.getChildren().add(new Label("No recent announcements."));
        }
    }

    private void showPostNewsDialog() {
        javafx.scene.control.Dialog<ButtonType> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Post New Announcement");
        dialog.setHeaderText("Broadcast news to all institutional users.");

        ButtonType postBtnType = new ButtonType("Post", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(postBtnType, ButtonType.CANCEL);

        VBox grid = new VBox(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        TextField newsTitle = new TextField();
        newsTitle.setPromptText("News Title");
        TextArea newsContent = new TextArea();
        newsContent.setPromptText("Write announcement content here...");
        newsContent.setPrefRowCount(5);

        grid.getChildren().addAll(new Label("Headline:"), newsTitle, new Label("Content:"), newsContent);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(b -> b == postBtnType ? postBtnType : null);
        dialog.showAndWait().ifPresent(response -> {
            if (newsService.addNews(newsTitle.getText(), newsContent.getText(), currentUser.getId())) {
                handleNews(); // Refresh
            }
        });
    }

    @SuppressWarnings("unchecked")
    @FXML
    private void handleAcademics() {
        contentArea.getChildren().clear();
        contentArea.setSpacing(20);

        if (currentUser.getRole() == User.Role.STUDENT) {
            Label studentTitle = new Label("Institutional Academic Portfolio");
            studentTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

            List<ExamResult> results = academicService.getExamResults(currentUser);
            List<Course> enrolled = academicService.getCoursesByStudent(currentUser);
            List<Course> completed = academicService.getCompletedCourses(currentUser);
            double avg = results.stream().mapToDouble(ExamResult::getScore).average().orElse(0.0);

            HBox summaryRow = new HBox(20);
            summaryRow.getChildren().addAll(
                    createCard("Current Average", String.format("%.1f%%", avg), avg > 70 ? "#27ae60" : "#f39c12"),
                    createCard("Enrolled Units", String.valueOf(enrolled.size()), "#2980b9"),
                    createCard("Completed Units", String.valueOf(completed.size()), "#27ae60"));

            // Enrolled Courses Table
            Label curHeader = new Label("📚 Active Academic Enrollments");
            curHeader.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2980b9;");
            TableView<Course> activeTable = createSimpleCourseTable(enrolled);

            // Completed Courses Table
            Label doneHeader = new Label("✅ Completed Academic Units (Credit Earned)");
            doneHeader.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
            TableView<Course> doneTable = createSimpleCourseTable(completed);

            // Timetable Display
            Label scheduleTitle = new Label("🗓️ Weekly Institutional Schedule");
            scheduleTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #8e44ad;");
            VBox scheduleBox = new VBox(5);
            scheduleBox.setStyle(
                    "-fx-background-color: #f5f6fa; -fx-padding: 10; -fx-border-color: #dcdde1; -fx-border-radius: 5;");
            for (String entry : academicService.getTimetable(currentUser)) {
                Label sl = new Label(entry);
                sl.setStyle("-fx-font-family: 'Courier New';");
                scheduleBox.getChildren().add(sl);
            }

            // Grade Table (Performance)
            Label perfHeader = new Label("📊 Assessment Performance History");
            perfHeader.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
            TableView<ExamResult> gradeTable = new TableView<>();
            gradeTable.setItems(FXCollections.observableArrayList(results));
            TableColumn<ExamResult, String> taskCol = new TableColumn<>("Assessment Item");
            taskCol.setCellValueFactory(er -> new ReadOnlyStringWrapper(er.getValue().getAssignmentTitle()));
            TableColumn<ExamResult, Double> scoreCol = new TableColumn<>("Score (%)");
            scoreCol.setCellValueFactory(
                    er -> new javafx.beans.property.SimpleObjectProperty<>(er.getValue().getScore()));
            gradeTable.getColumns().addAll(taskCol, scoreCol);
            gradeTable.setPrefHeight(200);

            VBox.setVgrow(activeTable, Priority.ALWAYS);
            VBox.setVgrow(doneTable, Priority.ALWAYS);
            VBox.setVgrow(gradeTable, Priority.ALWAYS);

            contentArea.getChildren().addAll(studentTitle, summaryRow, curHeader, activeTable, doneHeader, doneTable,
                    scheduleTitle, scheduleBox, perfHeader, gradeTable);

        } else if (currentUser.getRole() == User.Role.LECTURER) {
            Label staffTitle = new Label("Institutional Staff Academic Portal");
            staffTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

            // Teaching Units Table
            Label teachingHeader = new Label("📖 My Teaching Units");
            teachingHeader.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #d35400;");

            TableView<com.iuc.manager.model.Course> teachingTable = new TableView<>();
            teachingTable
                    .setItems(FXCollections.observableArrayList(academicService.getCoursesByLecturer(currentUser)));

            TableColumn<com.iuc.manager.model.Course, String> tcCodeCol = new TableColumn<>("Code");
            tcCodeCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCourseCode()));
            TableColumn<com.iuc.manager.model.Course, String> tcNameCol = new TableColumn<>("Course Name");
            tcNameCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCourseName()));

            teachingTable.getColumns().addAll(tcCodeCol, tcNameCol);
            teachingTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            teachingTable.setPrefHeight(150);

            // Timetable Display
            Label tShedTitle = new Label("🗓️ My Teaching Schedule");
            tShedTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
            VBox tShedBox = new VBox(5);
            tShedBox.setStyle(
                    "-fx-background-color: #f7f1e3; -fx-padding: 10; -fx-border-color: #d1ccc0; -fx-border-radius: 5;");
            for (String entry : academicService.getTimetable(currentUser)) {
                Label sl = new Label(entry);
                sl.setStyle("-fx-font-family: 'Courier New';");
                tShedBox.getChildren().add(sl);
            }

            Label regTitle = new Label("👥 Student Management Area");
            regTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            TableView<User> lecturerStudentTable = new TableView<>();
            lecturerStudentTable
                    .setItems(FXCollections.observableArrayList(academicService.getStudentsByLecturer(currentUser)));
            TableColumn<User, String> sNameCol = new TableColumn<>("Student Full Name");
            sNameCol.setCellValueFactory(u -> new ReadOnlyStringWrapper(u.getValue().getFullName()));
            lecturerStudentTable.getColumns().add(sNameCol);
            lecturerStudentTable.setPrefHeight(200);

            contentArea.getChildren().addAll(staffTitle, teachingHeader, teachingTable, tShedTitle, tShedBox, regTitle,
                    lecturerStudentTable);

        } else {
            Label globalTitle = new Label("Institutional Academic Course Catalog");
            globalTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

            TableView<Course> globalTable = new TableView<>();
            globalTable.setItems(FXCollections.observableArrayList(academicService.getAllCourses(currentUser)));

            TableColumn<Course, String> gcCol = new TableColumn<>("Code");
            gcCol.setMinWidth(80);
            gcCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCourseCode()));

            TableColumn<Course, String> gnCol = new TableColumn<>("Academic Unit Name");
            gnCol.setMinWidth(250);
            gnCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCourseName()));

            TableColumn<Course, String> glCol = new TableColumn<>("Assigned Lecturer(s)");
            glCol.setMinWidth(300);
            glCol.setCellValueFactory(c -> {
                List<String> lecturers = academicService.getLecturersForCourse(c.getValue().getId());
                return new ReadOnlyStringWrapper(String.join(", ", lecturers));
            });

            globalTable.getColumns().addAll(gcCol, gnCol, glCol);
            globalTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
            VBox.setVgrow(globalTable, Priority.ALWAYS);

            contentArea.getChildren().addAll(globalTitle, globalTable);
        }
    }

    private TableView<Course> createSimpleCourseTable(List<Course> data) {
        TableView<Course> table = new TableView<>(FXCollections.observableArrayList(data));
        TableColumn<Course, String> cCol = new TableColumn<>("Code");
        cCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCourseCode()));
        TableColumn<Course, String> nCol = new TableColumn<>("Course Name");
        nCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCourseName()));
        table.getColumns().addAll(cCol, nCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPrefHeight(150);
        return table;
    }

    @FXML
    private void handleCourseManagement() {
        contentArea.getChildren().clear();
        contentArea.setSpacing(15);

        Label title = new Label("Institutional Academic Board: Course Management");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        TableView<Course> table = new TableView<>();
        table.setPlaceholder(new Label("No institutional academic units found. Please create one or run the seeder."));
        ObservableList<Course> data = FXCollections.observableArrayList(academicService.getAllCourses());
        table.setItems(data);

        TableColumn<Course, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCourseCode()));
        TableColumn<Course, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCourseName()));
        TableColumn<Course, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDescription()));

        table.getColumns().addAll(codeCol, nameCol, descCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        VBox.setVgrow(table, Priority.ALWAYS);

        Button addBtn = new Button("+ Create Academic Unit");
        addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        addBtn.setOnAction(e -> showAddCourseDialog(data));

        contentArea.getChildren().addAll(title, table, addBtn);
    }

    private void showAddCourseDialog(ObservableList<Course> data) {
        Dialog<Course> dialog = new Dialog<>();
        dialog.setTitle("Create Academic Unit");
        dialog.setHeaderText("Add a new unit to the institutional catalog.");

        ButtonType addType = new ButtonType("Add Unit", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        TextField code = new TextField();
        code.setPromptText("e.g. CS101");
        TextField name = new TextField();
        name.setPromptText("Unit Name");
        TextArea desc = new TextArea();
        desc.setPromptText("Objectives...");

        grid.add(new Label("Course Code:"), 0, 0);
        grid.add(code, 1, 0);
        grid.add(new Label("Unit Name:"), 0, 1);
        grid.add(name, 1, 1);
        grid.add(new Label("Description:"), 0, 2);
        grid.add(desc, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(b -> {
            if (b == addType) {
                if (academicService.addCourse(code.getText(), name.getText(), desc.getText())) {
                    return new Course(0, code.getText(), name.getText(), desc.getText());
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(c -> handleCourseManagement());
    }

    @FXML
    private void handleFinance() {
        contentArea.getChildren().clear();
        contentArea.setSpacing(20);

        Label title = new Label("Payroll & Institutional Finance (FCFA)");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        contentArea.getChildren().add(title);

        double total = financeService.calculateWeeklyEarnings(currentUser);
        double projection = total * 4; // Monthly rough estimate

        HBox summaryRow = new HBox(20);
        summaryRow.getChildren().addAll(
                createCard("Weekly Balance", String.format("%,.0f FCFA", total), "#2ecc71"),
                createCard("Estimated Monthly", String.format("%,.0f FCFA", projection), "#27ae60"),
                createCard("Hourly Rate", "4,000 FCFA", "#16a085"));

        // Trend Chart
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Revenue Growth (FCFA)");
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Earnings Trend");

        Map<String, Double> data = financeService.getDailyEarningsForWeek(currentUser);
        data.forEach((day, amount) -> series.getData().add(new XYChart.Data<>(day, amount)));
        lineChart.getData().add(series);

        VBox infoBox = new VBox(10);
        infoBox.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 15; -fx-background-radius: 5;");
        infoBox.getChildren().addAll(
                new Label("Workday Policy: 08:00 AM - 05:00 PM (1 hour break)"),
                new Label("Rate: 4,000 FCFA per effective working hour."),
                new Label("Maximum Billable: 8 hours per day."));

        contentArea.getChildren().addAll(summaryRow, lineChart, infoBox);
    }

    @FXML
    private void handleCheckIn() {
        if (attendanceService.toggleAttendance(currentUser)) {
            updateBiometricUI();
            contentArea.getChildren().clear();
            contentArea.getChildren().add(new Label("Biometric Scan Successful: Attendance Updated."));
        } else {
            contentArea.getChildren().clear();
            contentArea.getChildren().add(new Label("Biometric Scan Failed. Please try again."));
        }
    }

    @FXML
    private void handleLogout() throws IOException {
        AuthService.logout();
        biometricService.disconnect();
        App.setRoot("login");
    }

    @FXML
    private void handleAssignments() {
        contentArea.getChildren().clear();
        contentArea.setSpacing(20);

        Label title = new Label("Institutional Academic Portal: Assignments & Grading");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        contentArea.getChildren().add(title);

        if (currentUser.getRole() == User.Role.LECTURER) {
            renderLecturerAssignments();
        } else if (currentUser.getRole() == User.Role.STUDENT) {
            renderStudentAssignments();
        } else {
            contentArea.getChildren()
                    .add(new Label("Please switch to a Student or Lecturer role to manage assignments."));
        }
    }

    private void renderLecturerAssignments() {
        Label subTitle = new Label("Staff Management: Courses & Work Packages");
        subTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        ComboBox<Course> courseBox = new ComboBox<>();
        courseBox.setPromptText("Select Course to Manage Assignments");
        courseBox.setItems(FXCollections.observableArrayList(academicService.getCoursesByLecturer(currentUser)));
        courseBox.setConverter(new javafx.util.StringConverter<Course>() {
            @Override
            public String toString(Course c) {
                return c == null ? "" : c.getCourseCode() + " - " + c.getCourseName();
            }

            @Override
            public Course fromString(String s) {
                return null;
            }
        });

        VBox assignmentListArea = new VBox(15);

        courseBox.setOnAction(e -> {
            Course selected = courseBox.getValue();
            if (selected != null) {
                refreshLecturerAssignmentList(selected, assignmentListArea);
            }
        });

        contentArea.getChildren().addAll(subTitle, courseBox, assignmentListArea);
    }

    private void refreshLecturerAssignmentList(Course course, VBox area) {
        area.getChildren().clear();

        HBox header = new HBox(15);
        header.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        Label lbl = new Label("Assignments for " + course.getCourseCode());
        lbl.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        Button addBtn = new Button("+ New Assignment");
        addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        addBtn.setOnAction(e -> showAddAssignmentDialog(course, () -> refreshLecturerAssignmentList(course, area)));
        header.getChildren().addAll(lbl, addBtn);

        TableView<com.iuc.manager.model.Assignment> table = new TableView<>();
        table.setItems(FXCollections.observableArrayList(academicService.getAssignmentsByCourse(course.getId())));

        @SuppressWarnings("unchecked")
        TableColumn<com.iuc.manager.model.Assignment, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTitle()));
        TableColumn<com.iuc.manager.model.Assignment, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getAssignmentType()));
        TableColumn<com.iuc.manager.model.Assignment, String> dateCol = new TableColumn<>("Due Date");
        dateCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDueDate().toString()));

        table.getColumns().addAll(titleCol, typeCol, dateCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPrefHeight(250);

        VBox submissionsArea = new VBox(10);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                renderSubmissionsForLecturer(newVal, submissionsArea);
            }
        });

        area.getChildren().addAll(header, table, submissionsArea);
    }

    private void renderSubmissionsForLecturer(com.iuc.manager.model.Assignment assignment, VBox area) {
        area.getChildren().clear();
        Label lbl = new Label("Student Submissions for: " + assignment.getTitle());
        lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #e67e22;");

        TableView<com.iuc.manager.model.Submission> table = new TableView<>();
        table.setItems(
                FXCollections
                        .observableArrayList(academicService.getSubmissionsByAssignment(assignment.getAssignmentId())));

        TableColumn<com.iuc.manager.model.Submission, String> studentCol = new TableColumn<>("Student");
        studentCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getStudentName()));
        TableColumn<com.iuc.manager.model.Submission, String> textCol = new TableColumn<>("Response/Link");
        textCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getSubmissionText()));

        table.getColumns().addAll(studentCol, textCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPrefHeight(200);

        Button markBtn = new Button("Record Mark");
        markBtn.setStyle("-fx-background-color: #f1c40f; -fx-text-fill: black; -fx-font-weight: bold;");
        markBtn.setOnAction(e -> {
            com.iuc.manager.model.Submission s = table.getSelectionModel().getSelectedItem();
            if (s != null) {
                showMarkDialog(s, assignment);
            }
        });

        area.getChildren().addAll(lbl, table, markBtn);
    }

    private void renderStudentAssignments() {
        Label subTitle = new Label("Student Learning: Coursework & Exams");
        subTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        ComboBox<Course> courseBox = new ComboBox<>();
        courseBox.setPromptText("Select Course to View Tasks");
        courseBox.setItems(FXCollections.observableArrayList(academicService.getCoursesByStudent(currentUser)));
        courseBox.setConverter(new javafx.util.StringConverter<Course>() {
            @Override
            public String toString(Course c) {
                return c == null ? "" : c.getCourseCode() + " - " + c.getCourseName();
            }

            @Override
            public Course fromString(String s) {
                return null;
            }
        });

        VBox assignmentListArea = new VBox(15);
        courseBox.setOnAction(e -> {
            Course selected = courseBox.getValue();
            if (selected != null) {
                refreshStudentAssignmentList(selected, assignmentListArea);
            }
        });

        contentArea.getChildren().addAll(subTitle, courseBox, assignmentListArea);
    }

    private void refreshStudentAssignmentList(Course course, VBox area) {
        area.getChildren().clear();
        Label lbl = new Label("Institutional Tasks for " + course.getCourseCode());
        lbl.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        TableView<com.iuc.manager.model.Assignment> table = new TableView<>();
        table.setItems(FXCollections.observableArrayList(academicService.getAssignmentsByCourse(course.getId())));

        @SuppressWarnings("unchecked")
        TableColumn<com.iuc.manager.model.Assignment, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTitle()));
        TableColumn<com.iuc.manager.model.Assignment, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDescription()));
        TableColumn<com.iuc.manager.model.Assignment, String> dateCol = new TableColumn<>("Due Date");
        dateCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDueDate().toString()));

        table.getColumns().addAll(titleCol, descCol, dateCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPrefHeight(300);

        Button submitBtn = new Button("Submit Homework");
        submitBtn.setStyle(
                "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        submitBtn.setOnAction(e -> {
            com.iuc.manager.model.Assignment a = table.getSelectionModel().getSelectedItem();
            if (a != null) {
                showSubmitDialog(a);
            }
        });

        area.getChildren().addAll(lbl, table, submitBtn);
    }

    private void showAddAssignmentDialog(Course course, Runnable onComplete) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Create Institutional Task: " + course.getCourseCode());
        ButtonType addType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        TextField title = new TextField();
        TextArea desc = new TextArea();
        desc.setPrefRowCount(3);
        ComboBox<String> type = new ComboBox<>();
        type.getItems().addAll("ASSIGNMENT", "QUIZ", "EXAM", "PROJECT");
        type.setValue("ASSIGNMENT");
        DatePicker date = new DatePicker(java.time.LocalDate.now().plusDays(7));

        grid.add(new Label("Title:"), 0, 0);
        grid.add(title, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(desc, 1, 1);
        grid.add(new Label("Type:"), 0, 2);
        grid.add(type, 1, 2);
        grid.add(new Label("Due Date:"), 0, 3);
        grid.add(date, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(b -> {
            if (b == addType) {
                return academicService.createAssignment(course.getId(), title.getText(), desc.getText(),
                        date.getValue().atTime(23, 59), type.getValue());
            }
            return null;
        });
        dialog.showAndWait().ifPresent(res -> {
            if (res)
                onComplete.run();
        });
    }

    private void showSubmitDialog(com.iuc.manager.model.Assignment assignment) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Academic Submission: " + assignment.getTitle());
        ButtonType subType = new ButtonType("Submit Work", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(subType, ButtonType.CANCEL);

        VBox box = new VBox(15);
        box.setPadding(new javafx.geometry.Insets(20));
        Label lbl = new Label("Type your solution or paste external link below:");
        lbl.setStyle("-fx-font-weight: bold;");
        TextArea text = new TextArea();
        text.setPromptText("Institutional response text...");
        box.getChildren().addAll(lbl, text);

        dialog.getDialogPane().setContent(box);
        dialog.setResultConverter(b -> {
            if (b == subType) {
                return academicService.submitWork(assignment.getAssignmentId(), currentUser.getId(), text.getText());
            }
            return null;
        });
        dialog.showAndWait().ifPresent(res -> {
            if (res != null && res) {
                Alert a = new Alert(Alert.AlertType.INFORMATION, "Academic Work Submitted Successfully!");
                a.show();
            }
        });
    }

    private void showMarkDialog(com.iuc.manager.model.Submission submission,
            com.iuc.manager.model.Assignment assignment) {
        TextInputDialog dialog = new TextInputDialog("0");
        dialog.setTitle("Institutional Grading");
        dialog.setHeaderText(
                "Grade Candidate: " + submission.getStudentName() + "\nAssignment: " + assignment.getTitle());
        dialog.setContentText("Enter Score (0-100):");

        dialog.showAndWait().ifPresent(scoreStr -> {
            try {
                double score = Double.parseDouble(scoreStr);
                if (academicService.recordMark(assignment.getAssignmentId(), submission.getStudentId(), score)) {
                    Alert a = new Alert(Alert.AlertType.INFORMATION, "Success: Institutional record updated!");
                    a.show();
                }
            } catch (Exception ex) {
                Alert a = new Alert(Alert.AlertType.ERROR, "Invalid: Please enter a numeric score.");
                a.show();
            }
        });
    }
}
