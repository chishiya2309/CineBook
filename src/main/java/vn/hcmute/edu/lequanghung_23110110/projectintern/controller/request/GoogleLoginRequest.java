package vn.hcmute.edu.lequanghung_23110110.projectintern.controller.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class GoogleLoginRequest implements Serializable {
    @NotBlank(message = "ID Token is required")
    private String idToken;
}
