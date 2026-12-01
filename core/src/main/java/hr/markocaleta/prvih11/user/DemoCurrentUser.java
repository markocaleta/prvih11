package hr.markocaleta.prvih11.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DemoCurrentUser implements CurrentUser {

    public static final String DEMO_USERNAME = "demo";

    private final AppUserRepository appUserRepository;

    @Override
    public AppUser get() {
        return appUserRepository.findByUsername(DEMO_USERNAME)
                .orElseThrow(() -> new IllegalStateException("Demo user does not exist"));
    }
}
