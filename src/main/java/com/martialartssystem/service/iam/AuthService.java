package com.martialartssystem.service.iam;

import com.martialartssystem.dto.auth.RegisterForm;
import com.martialartssystem.model.iam.User;

public interface AuthService {

    User registerStudent(RegisterForm form);
}
