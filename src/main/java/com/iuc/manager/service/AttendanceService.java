package com.iuc.manager.service;

import com.iuc.manager.dao.AttendanceDAO;
import com.iuc.manager.model.User;

public class AttendanceService {

    private final AttendanceDAO attendanceDAO;
    private final BiometricService biometricService;

    public AttendanceService(BiometricService biometricService) {
        this.attendanceDAO = new AttendanceDAO();
        this.biometricService = biometricService;
    }

    public boolean toggleAttendance(User user) {
        if (!biometricService.scanFingerprint()) {
            return false;
        }

        if (attendanceDAO.isOnCampus(user.getId())) {
            attendanceDAO.logCheckOut(user.getId());
            return true; // Returns success, and now off campus
        } else {
            attendanceDAO.logCheckIn(user.getId());
            return true; // Returns success, and now on campus
        }
    }
    
    public boolean isCurrentlyOnCampus(User user) {
        return attendanceDAO.isOnCampus(user.getId());
    }
}
