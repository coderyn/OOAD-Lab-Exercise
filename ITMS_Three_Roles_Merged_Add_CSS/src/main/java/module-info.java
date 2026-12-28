module com.ooadlabexercise {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.ooadlabexercise to javafx.fxml;
    exports com.ooadlabexercise;
}
