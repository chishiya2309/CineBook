package vn.hcmute.edu.lequanghung_23110110.projectintern.controller.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

import java.io.Serializable;

@Getter
public class CustomerRegisterRequest implements Serializable {
    @NotBlank(message = "fullName must be not blank")
    private String fullName;

    @Email(message = "Email invalid")
    private String email;

    @NotBlank(message = "password must be not blank")
    private String password;

    @NotBlank(message = "confirmPassword must be not blank")
    private String confirmPassword;

}
