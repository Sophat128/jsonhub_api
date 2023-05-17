package com.example.jsonhubapi.email;

import com.example.jsonhubapi.features.user.UserRepository;
import com.example.jsonhubapi.model.request.MyUserRequest;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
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
        messageHelper.setSubject("Sakkkkk");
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
        messageHelper.setSubject("Google Verification Code");
        messageHelper.setText(emailContent, html);
        emailSender.send(mimeMessage);
    }

    @Override
    public void sendMassages(String emailByUserID) throws MessagingException {
        MimeMessage mimeMessage = emailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        boolean html = true;
        String username = userRepository.getUsernameByEmail(emailByUserID);
        Context thymeleafContext = new Context(LocaleContextHolder.getLocale());
        thymeleafContext.setVariable("name", username);
        final String emailContent = this.emailTemplateEngine.process(ADDING_USER, thymeleafContext);
        messageHelper.setTo(emailByUserID);
        messageHelper.setSubject("Add To Project");
        messageHelper.setText(emailContent, html);
        emailSender.send(mimeMessage);
    }

        public int generateOTP() {
        Random random = new Random();
            return 100000 + random.nextInt(900000);
    }

}
