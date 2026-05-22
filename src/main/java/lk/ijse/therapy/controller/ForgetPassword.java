package lk.ijse.therapy.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import lk.ijse.therapy.bo.BOFactory;
import lk.ijse.therapy.bo.BOType;
import lk.ijse.therapy.bo.custom.UserBO;
import lk.ijse.therapy.controller.Util.PasswordUtil;
import lk.ijse.therapy.controller.Util.SessionHolder;
import lombok.Setter;

import java.net.URL;
import java.util.ResourceBundle;

public class ForgetPassword implements Initializable {

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        passwordFieldOne.setVisible(true);
        passwordFieldTwo.setVisible(true);
        passWordText.setVisible(false);
        confirmPassword.setVisible(false);

        SessionHolder.currentRole = role;
    }

    @FXML
    private TextField Email;

    @FXML
    private Button change;

    @FXML
    private TextField confirmPassword;

    @FXML
    private ImageView image;

    @FXML
    private TextField passWordText;

    @FXML
    private PasswordField passwordFieldOne;

    @FXML
    private PasswordField passwordFieldTwo;

    @FXML
    private CheckBox showPassWord;

    @FXML
    private TextField userName;

    @Setter
    private String role;

    UserBO userBO = BOFactory.getInstance().getBO(BOType.USER);

    @FXML
    void changeAction(ActionEvent event) {
        String UserName = userName.getText().trim();
        String email = Email.getText().trim();
        String PassWord = "";
        String ConfirmPassword = "";

        if (showPassWord.isSelected()) {
            PassWord = passWordText.getText();
            ConfirmPassword = confirmPassword.getText();
        } else {
            PassWord = passwordFieldOne.getText();
            ConfirmPassword = passwordFieldTwo.getText();
        }


        // Empty Validation
        if (UserName.isEmpty() || email.isEmpty() || PassWord.isEmpty() || ConfirmPassword.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "All fields are required!", ButtonType.OK).show();
            return;
        }

        // Email Pattern Validation
        String mailPattern = "^[\\w!#$%&'*+/=?`{|}~^-]+(?:\\.[\\w!#$%&'*+/=?`{|}~^-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,6}$";
        if (!email.matches(mailPattern)) {
            Email.setStyle("-fx-border-color: red;");
            new Alert(Alert.AlertType.ERROR, "Invalid Email Format!", ButtonType.OK).show();
            return;
        } else {
            Email.setStyle("");
        }

        // Password Pattern Validation
        String passwordPattern = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@#$%^&+=!])[A-Za-z\\d@#$%^&+=!]{8,}$";
        if (!PassWord.matches(passwordPattern)) {
            new Alert(Alert.AlertType.INFORMATION, "Password Requirements:\n" +
                    "• Minimum 8 characters\n" +
                    "• At least one uppercase letter (A-Z)\n" +
                    "• At least one lowercase letter (a-z)\n" +
                    "• At least one digit (0-9)\n" +
                    "• At least one special character (@, #, $, %, etc.)",
                    ButtonType.OK).show();
            return;
        }

        // Password Match Validation
        if (!PassWord.equals(ConfirmPassword)) {
            new Alert(Alert.AlertType.ERROR, "Passwords do not match!", ButtonType.OK).show();
            return;
        }

        // 💡 3. BCrypt හරහා Hash කරලා ඩේටාබේස් එක අප්ඩේට් කිරීම
        boolean isSaved = false;
        try {
            String hashedPassword = PasswordUtil.hashPassword(PassWord);
            isSaved = userBO.updateUser(UserName, email, hashedPassword);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (isSaved) {
            new Alert(Alert.AlertType.INFORMATION, "Password changed successfully!", ButtonType.OK).show();

            userName.clear();
            Email.clear();
            passWordText.clear();
            confirmPassword.clear();
            passwordFieldOne.clear();
            passwordFieldTwo.clear();
        } else {
            new Alert(Alert.AlertType.ERROR, "Operation Failed! Please check Username and Email.", ButtonType.OK).show();
        }
    }
    @FXML
    void showPassWordAction(ActionEvent event) {
        if (showPassWord.isSelected()) {
            passWordText.setText(passwordFieldOne.getText());
            confirmPassword.setText(passwordFieldTwo.getText());

            passwordFieldOne.setVisible(false);
            passwordFieldTwo.setVisible(false);
            passWordText.setVisible(true);
            confirmPassword.setVisible(true);
        } else {
            passwordFieldOne.setText(passWordText.getText());
            passwordFieldTwo.setText(confirmPassword.getText());

            passwordFieldOne.setVisible(true);
            passwordFieldTwo.setVisible(true);
            passWordText.setVisible(false);
            confirmPassword.setVisible(false);
        }
    }
}