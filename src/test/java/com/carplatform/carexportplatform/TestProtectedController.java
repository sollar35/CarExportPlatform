package com.carplatform.carexportplatform;


import com.carplatform.carexportplatform.entity.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class TestProtectedController {

    @GetMapping("/api/test/protected")
    public String protectedEndpoint(
            @AuthenticationPrincipal User user
    ) {
        return "Access granted " + user.getEmail();
    }

    @GetMapping("/api/manager/test")
    public String managerEndpoint() {
        return "Manager access granted";
    }

    @GetMapping("/api/admin/test")
    public String adminEndpoint() {
        return "Admin access granted";
    }

}
