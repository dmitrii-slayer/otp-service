package ru.mephi.sf.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.mephi.sf.dao.OtpCodeDao;

@Slf4j
@Component
@RequiredArgsConstructor
public class OtpExpiryScheduler {

    private final OtpCodeDao otpCodeDao;

    @Scheduled(fixedRateString = "${otp.expire.check.rate.ms}")
    public void checkExpiredOtpCodes() {
        log.info("Checking for expired OTP codes");

        int updatedCount = otpCodeDao.markExpiredOtpCodesAsExpired();
        if (updatedCount > 0) {
            log.info("Marked {} OTP codes as expired", updatedCount);
        }
    }
}
