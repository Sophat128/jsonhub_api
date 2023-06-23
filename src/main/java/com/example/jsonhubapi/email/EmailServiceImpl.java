package com.example.jsonhubapi.email;

import com.example.jsonhubapi.features.user.UserRepository;
import com.example.jsonhubapi.model.request.MyUserRequest;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Service
public class EmailServiceImpl implements EmailService {

    private final TemplateEngine emailTemplateEngine;
    private static final String VERIFICATION_CODE = "verification-code";
    private static final String RESET_PASSWORD = "reset-password";
    private static final String ADDING_USER = "adding-user";
    private final UserRepository userRepository;

    private final JavaMailSender emailSender;

    public EmailServiceImpl(TemplateEngine htmlTemplateEngine, UserRepository userRepository, JavaMailSender emailSender) {
        this.emailTemplateEngine = htmlTemplateEngine;
        this.userRepository = userRepository;
        this.emailSender = emailSender;
    }

    @Value("${spring.mail.username}")
    private String sender;

    @Override
    public int verifyCode(MyUserRequest myUserRequest) throws MessagingException {
        MimeMessage mimeMessage = emailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        int otp = generateOTP();
        boolean html = true;

        String username = userRepository.getUsernameByEmail(myUserRequest.getEmail());
        Context thymeleafContext = new Context(LocaleContextHolder.getLocale());
        thymeleafContext.setVariable("name", username);
        thymeleafContext.setVariable("otp", otp);
        System.out.println("OTP: "+otp);
        System.out.println("Name: "+myUserRequest.getEmail());
        final String emailContent = this.emailTemplateEngine.process(VERIFICATION_CODE, thymeleafContext);

        messageHelper.setFrom(sender);
        messageHelper.setTo(myUserRequest.getEmail());
        System.out.println("Send TO: "+ myUserRequest.getEmail());
        messageHelper.setSubject("Verification Code");
        messageHelper.setText(emailContent, html);
        emailSender.send(mimeMessage);

        return otp;
    }

    @Override
    public void resendCode(String email) throws MessagingException {
        MimeMessage mimeMessage = emailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        int otp = generateOTP();

        UUID findUserId = userRepository.getUserId(email);

        userRepository.updateCode(otp,findUserId, LocalDateTime.now().plusMinutes(2));
        boolean html = true;
        Context thymeleafContext = new Context(LocaleContextHolder.getLocale());
        String username = userRepository.getUsernameByEmail(email);
        thymeleafContext.setVariable("name", username);
        thymeleafContext.setVariable("otp", otp);
        final String emailContent = this.emailTemplateEngine.process(VERIFICATION_CODE, thymeleafContext);
        messageHelper.setTo(email);
        messageHelper.setSubject("JSONHub Verification Code");
        messageHelper.setText(emailContent, html);
        emailSender.send(mimeMessage);
    }

    @Override
    public void invitationUser(String emailByUserID) throws MessagingException {
        MimeMessage mimeMessage = emailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        boolean html = true;
        String username = userRepository.getUsernameByEmail(emailByUserID);
        String sendFrom = userRepository.getUsernameByEmail(getUsernameOfCurrentUser());
        Context thymeleafContext = new Context(LocaleContextHolder.getLocale());
        thymeleafContext.setVariable("name", username);
        thymeleafContext.setVariable("userSender", sendFrom);
        final String emailContent = this.emailTemplateEngine.process(ADDING_USER, thymeleafContext);
        messageHelper.setTo(emailByUserID);
        messageHelper.setSubject("Add To Project");
        messageHelper.setText(emailContent, html);
        emailSender.send(mimeMessage);
    }

    @Override
    public void resetPassword(String email) throws MessagingException {
        MimeMessage mimeMessage = emailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        int otp = generateOTP();
        UUID findUserId = userRepository.getUserId(email);

        userRepository.updateCode(otp,findUserId, LocalDateTime.now().plusMinutes(2));
        boolean html = true;
        Context thymeleafContext = new Context(LocaleContextHolder.getLocale());
        String username = userRepository.getUsernameByEmail(email);
        thymeleafContext.setVariable("name", username);
        thymeleafContext.setVariable("otp", otp);
        final String emailContent = this.emailTemplateEngine.process(RESET_PASSWORD, thymeleafContext);
        messageHelper.setTo(email);
        messageHelper.setSubject("JSONHub Verification Code");
        messageHelper.setText(emailContent, html);
        emailSender.send(mimeMessage);
    }

    public int generateOTP() {
        Random random = new Random();
            return 100000 + random.nextInt(900000);
    }

    String getUsernameOfCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }


}
