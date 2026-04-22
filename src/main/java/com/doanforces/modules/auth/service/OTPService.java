package com.doanforces.service;

import com.doanforces.common.exception.BusinessException;
import com.doanforces.common.exception.ErrorCode;
import com.doanforces.model.entity.User;
import com.doanforces.repository.UserRepository;
import com.doanforces.common.util.MailDetails;
import com.doanforces.common.util.MailUtil;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

@Service
public class OTPService {

    private final MailUtil mailUtil;
    private final RedisTemplate<Object, Object> redisTemplate;
    private static final String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private final UserRepository userRepository;

    public OTPService(MailUtil mailUtil, RedisTemplate<Object, Object> redisTemplate, UserRepository userRepository) {
        this.mailUtil = mailUtil;
        this.redisTemplate = redisTemplate;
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
        redisTemplate.opsForValue().set(otpKey, otp, 5, TimeUnit.MINUTES);
    }

    @Transactional
    public void verifyOTP(String email, String code) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        String otpKey = "otp:" + user.getEmail();
        Object OTP = redisTemplate.opsForValue().get(otpKey);

        if (OTP == null || !OTP.toString().equals(code))
            throw new BusinessException(ErrorCode.OTP_INVALID);
        user.setActivated(true);

        redisTemplate.delete(otpKey);
    }
    // public sendOTP()
}
