package com.doanforces.modules.auth.service;

import com.doanforces.common.enums.AuthErrorCode;
import com.doanforces.common.enums.UserErrorCode;
import com.doanforces.common.exception.BusinessException;
import com.doanforces.common.service.BaseRedisService;
import com.doanforces.modules.user.entity.User;
import com.doanforces.modules.user.repository.UserRepository;
import com.doanforces.common.util.MailDetails;
import com.doanforces.common.util.MailUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.security.SecureRandom;

@Service
public class OTPService {

    private final MailUtil mailUtil;
    private final BaseRedisService baseRedisService;
    private static final String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private final UserRepository userRepository;

    public OTPService(MailUtil mailUtil, BaseRedisService baseRedisService, UserRepository userRepository) {
        this.mailUtil = mailUtil;
        this.baseRedisService = baseRedisService;
        this.userRepository = userRepository;
    }

    public static String generateOTP(int length) {

        StringBuilder sb = new StringBuilder();
        SecureRandom random = new SecureRandom();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    @Transactional
    public void createAndSendOTP(User user) {

        String otp = generateOTP(6);
        MailDetails mail = MailDetails.builder()
                .content("Your activate code: " + otp)
                .subject("DOANFORCES ACTIVATE CODE !")
                .recipient(user.getEmail())
                .build();

        mailUtil.send(mail);

        String otpKey = "otp:" + user.getEmail();
        baseRedisService.set(otpKey, otp, Duration.ofMinutes(5));
    }

    @Transactional
    public void verifyOTP(String email, String code) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND));

        String otpKey = "otp:" + user.getEmail();
        String OTP = baseRedisService.get(otpKey, String.class);

        if (OTP == null || !OTP.equals(code))
            throw new BusinessException(AuthErrorCode.OTP_INVALID);
        user.setActivated(true);

        baseRedisService.delete(otpKey);
    }
    // public sendOTP()
}
