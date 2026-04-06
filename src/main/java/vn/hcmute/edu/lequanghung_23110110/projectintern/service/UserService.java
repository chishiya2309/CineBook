package vn.hcmute.edu.lequanghung_23110110.projectintern.service;

import vn.hcmute.edu.lequanghung_23110110.projectintern.controller.request.CustomerRegisterRequest;

public interface UserService {
    void registerCustomer(CustomerRegisterRequest req);

    void confirmEmail(String secretCode);
}
