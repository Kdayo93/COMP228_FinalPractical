import javafx.application.Application;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;

public class EmploymentApp extends Application {

    // -fields 
    private TextField nameField, phoneField, salaryField;
    private ComboBox<String> educationBox;
    private DatePicker datePicker;
    private TextField addressField, emailField, positionField, explainField;
    private ToggleGroup genderGroup, workAuthGroup, relativesGroup;

    @Override
    public void start(Stage stage) {
        // bordered form container 
        VBox formVBox = new VBox(18);
        formVBox.setAlignment(Pos.TOP_CENTER);
        formVBox.setPadding(new Insets(22));
        formVBox.setMaxWidth(720);
        formVBox.setStyle("""
            -fx-background-color: white;
            -fx-border-color: #D1D5DB;
            -fx-border-width: 2;
            -fx-border-radius: 12;
            -fx-background-radius: 12;
        """);

        // header
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(4, 4, 14, 4));

        ImageView logo = null;
        try {
            Image img = new Image(EmploymentApp.class.getResource("/Dayo.png").toExternalForm());
            logo = new ImageView(img);
            logo.setFitHeight(120);
            logo.setPreserveRatio(true);
            logo.setSmooth(true);
            logo.setCache(true);
        } catch (Exception ignored) { }
        Label title = new Label("Employment Application");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        title.setTextFill(Color.web("#111827"));
        if (logo != null) header.getChildren().addAll(logo, title);
        else header.getChildren().add(title);

        // Personal Information 
        GridPane personal = grid();
        addSectionHeader(personal, "Personal Information", 0);

        nameField = new TextField();  nameField.setPromptText("Full name (letters only, max 50)");
        addressField = new TextField();
        phoneField = new TextField(); phoneField.setPromptText("10-digit number");
        emailField = new TextField();

        educationBox = new ComboBox<>();
        educationBox.getItems().addAll("Masters", "Bachelors", "College Diploma");
        educationBox.setPromptText("Select one");

        genderGroup = new ToggleGroup();
        HBox genderBox = radios(genderGroup, "Male", "Female", "Other");

        int r = 1;
        personal.add(new Label("Full Name:"), 0, r); personal.add(nameField, 1, r++);
        personal.add(new Label("Current Address:"), 0, r); personal.add(addressField, 1, r++);
        personal.add(new Label("Contact Number:"), 0, r); personal.add(phoneField, 1, r++);
        personal.add(new Label("Email Address:"), 0, r); personal.add(emailField, 1, r++);
        personal.add(new Label("Highest Education:"), 0, r); personal.add(educationBox, 1, r++);
        personal.add(new Label("Gender:"), 0, r); personal.add(genderBox, 1, r++);

        //  Employment Eligibility 
        GridPane eligibility = grid();
        addSectionHeader(eligibility, "Employment Eligibility", 0);

        datePicker = new DatePicker();
        positionField = new TextField(); // required for EmploymentTable
        salaryField = new TextField();   salaryField.setPromptText("e.g., 12345678.50");

        workAuthGroup = new ToggleGroup();
        HBox workAuthBox = radios(workAuthGroup, "Yes", "No");

        relativesGroup = new ToggleGroup();
        HBox relativesBox = radios(relativesGroup, "Yes", "No");

        explainField = new TextField();

        r = 1;
        eligibility.add(new Label("Date Available:"), 0, r); eligibility.add(datePicker, 1, r++);
        eligibility.add(new Label("Desired Position:"), 0, r); eligibility.add(positionField, 1, r++);
        eligibility.add(new Label("Desired Salary ($):"), 0, r); eligibility.add(salaryField, 1, r++);
        eligibility.add(new Label("Authorized to work?"), 0, r); eligibility.add(workAuthBox, 1, r++);
        eligibility.add(new Label("Relatives working here?"), 0, r); eligibility.add(relativesBox, 1, r++);
        eligibility.add(new Label("If yes, please explain:"), 0, r); eligibility.add(explainField, 1, r++);

        // Submit row 
        Button submit = new Button("Submit");
        submit.setDefaultButton(true);
        submit.setStyle("""
            -fx-background-color:#16A34A;
            -fx-text-fill:white;
            -fx-font-weight:bold;
            -fx-background-radius:8;
            -fx-padding:10 16;
        """);
        submit.setMinWidth(100);

        Label disclaimerLabel = new Label(
            "By submitting this application, you agree to adhere to company policies " +
            "and provide accurate information throughout the employment process."
        );
        disclaimerLabel.setWrapText(true);
        disclaimerLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #6B7280;");
        HBox.setHgrow(disclaimerLabel, Priority.ALWAYS);
        disclaimerLabel.setMaxWidth(Double.MAX_VALUE);

        HBox submitRow = new HBox(16, submit, disclaimerLabel);
        submitRow.setAlignment(Pos.CENTER_LEFT);

        GridPane bottom = new GridPane();
        bottom.setHgap(12); bottom.setVgap(12); bottom.setPadding(new Insets(0,0,4,0));
        bottom.add(submitRow, 1, 0);
        GridPane.setHalignment(submitRow, HPos.LEFT);

        formVBox.getChildren().addAll(header, card(personal), card(eligibility), card(bottom));

        BorderPane root = new BorderPane();
        root.setCenter(formVBox);
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color:#F3F4F6;");

        Scene scene = new Scene(root, 980, 760);
        stage.setTitle("Employment Application");
        stage.setScene(scene);
        stage.show();

        // Submit handler 
        submit.setOnAction(e -> {
            String errors = validateFields();
            if (!errors.isEmpty()) {
                show(Alert.AlertType.ERROR, "Please fix the following", errors);
                return;
            }

            try {
                // 1) Applicant
                int applicantId = DatabaseHelper.insertApplicant(
                        nameField.getText().trim(),
                        phoneField.getText().trim(),
                        educationBox.getValue(),
                        datePicker.getValue(),
                        salaryField.getText().trim()
                );

                // 2) Employment (linked)
                String authYN = yesNo(workAuthGroup);
                String relYN  = yesNo(relativesGroup);

                DatabaseHelper.insertEmployment(
                        applicantId,
                        positionField.getText().trim(),
                        authYN,
                        relYN,
                        explainField.getText().trim()
                );

                show(Alert.AlertType.INFORMATION, "Success",
                        "Applicant and employment info saved successfully.");
                clearForm();

            } catch (Exception ex) {
                ex.printStackTrace();
                show(Alert.AlertType.ERROR, "Database Error",
                        "Could not save applicant: " + ex.getMessage());
            }
        });
    }

    //  validations
    private String validateFields() {
        StringBuilder sb = new StringBuilder();

        String name = nameField.getText().trim();
        if (!name.matches("[A-Za-z\\s]{1,50}"))
            sb.append("• Full Name: letters/spaces only, max 50.\n");

        String phone = phoneField.getText().trim();
        if (!phone.matches("\\d{10}"))
            sb.append("• Contact Number: exactly 10 digits.\n");

        if (educationBox.getValue() == null)
            sb.append("• Highest Education: choose Masters, Bachelors, or College Diploma.\n");

        LocalDate date = datePicker.getValue();
        if (date == null)
            sb.append("• Date Available: select a date.\n");

       
        if (positionField.getText().trim().isEmpty())
            sb.append("• Desired Position: required.\n");

        String salary = salaryField.getText().trim();
        if (!salary.matches("\\d{1,8}(\\.\\d{1,2})?"))
            sb.append("• Salary: up to 8 digits with optional .2 decimals (e.g., 12345678.50).\n");

        return sb.toString();
    }

    // helpers 
    private GridPane grid() {
        GridPane g = new GridPane();
        g.setHgap(14); g.setVgap(14);
        g.setPadding(new Insets(16));
        ColumnConstraints c1 = new ColumnConstraints(); c1.setPercentWidth(30);
        ColumnConstraints c2 = new ColumnConstraints(); c2.setPercentWidth(70);
        g.getColumnConstraints().addAll(c1, c2);
        return g;
    }

    private void addSectionHeader(GridPane grid, String text, int row) {
        Label hdr = new Label(text);
        hdr.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        hdr.setTextFill(Color.WHITE);
        HBox box = new HBox(hdr);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(8, 12, 8, 12));
        box.setStyle("-fx-background-color:#0F172A; -fx-background-radius:8;");
        grid.add(box, 0, row, 2, 1);
    }

    private HBox radios(ToggleGroup group, String... labels) {
        HBox box = new HBox(18); box.setAlignment(Pos.CENTER_LEFT);
        for (String l : labels) {
            RadioButton rb = new RadioButton(l);
            rb.setToggleGroup(group);
            box.getChildren().add(rb);
        }
        return box;
    }

    private VBox card(Region content) {
        VBox card = new VBox(content);
        card.setPadding(new Insets(0));
        content.setStyle("""
            -fx-background-color: white;
            -fx-background-radius: 10;
            -fx-border-color: #E5E7EB;
            -fx-border-radius: 10;
        """);
        return card;
    }

    private void show(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg);
        a.showAndWait();
    }

    private void clearForm() {
        nameField.clear();
        phoneField.clear();
        salaryField.clear();
        educationBox.getSelectionModel().clearSelection();
        datePicker.setValue(null);

        // extras
        if (genderGroup != null && genderGroup.getSelectedToggle() != null) genderGroup.getSelectedToggle().setSelected(false);
        if (workAuthGroup != null && workAuthGroup.getSelectedToggle() != null) workAuthGroup.getSelectedToggle().setSelected(false);
        if (relativesGroup != null && relativesGroup.getSelectedToggle() != null) relativesGroup.getSelectedToggle().setSelected(false);
        if (addressField != null) addressField.clear();
        if (emailField != null) emailField.clear();
        if (positionField != null) positionField.clear();
        if (explainField != null) explainField.clear();
    }

    /** YES/NO from radio groups as 'YES'|'NO' for DB */
    private String yesNo(ToggleGroup group) {
        if (group == null || group.getSelectedToggle() == null) return "NO";
        RadioButton rb = (RadioButton) group.getSelectedToggle();
        return rb.getText().equalsIgnoreCase("Yes") ? "YES" : "NO";
    }

    public static void main(String[] args) { launch(args); }
}




