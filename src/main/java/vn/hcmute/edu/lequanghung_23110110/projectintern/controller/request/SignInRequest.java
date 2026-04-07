package vn.hcmute.edu.lequanghung_23110110.projectintern.controller.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class SignInRequest implements Serializable {
    @Email(message = "Email invalid")
    private String email;

    @NotBlank(message = "Password must be not blank")
    private String password;
}
