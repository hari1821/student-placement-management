package com.mits.student_placment.service;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Service;

@Service
public class UserSessionService {

    public Long getStudentId(HttpSession session) {

        return (Long) session.getAttribute("studentId");
    }

    public Long getAdminId(HttpSession session) {

        return (Long) session.getAttribute("adminId");
    }

    public boolean isStudentLoggedIn(HttpSession session) {

        return getStudentId(session) != null;
    }

    public boolean isAdminLoggedIn(HttpSession session) {

        return getAdminId(session) != null;
    }

    public void logout(HttpSession session) {

        session.invalidate();
    }
}