package com.prodapt.License_Tracker.ServiceImpl;

import com.prodapt.License_Tracker.Service.AlertService;
import org.springframework.stereotype.Service;

@Service
public class AlertServiceImpl implements AlertService {

    @Override
    public void sendExpiryEmail(int days) {
        System.out.println("Sending expiry alert for licenses expiring in " + days + " days");
    }
}
