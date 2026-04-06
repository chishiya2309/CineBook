package vn.hcmute.edu.lequanghung_23110110.projectintern.service;

public interface EmailService {
    public void emailVerification(String to, String name);
    public void emailVerification(String to, String name, String secretCode);
}
