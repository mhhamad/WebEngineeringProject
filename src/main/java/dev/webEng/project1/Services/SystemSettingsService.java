package dev.webEng.project1.Services;

import static dev.webEng.project1.Services.Errors.badRequest;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.webEng.project1.DTO.SystemSettingsRequest;
import dev.webEng.project1.Models.SystemSettings;
import dev.webEng.project1.Repositories.SystemSettingsRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SystemSettingsService {

    private static final String DOMAIN_PATTERN = "([a-z0-9-]+\\.)+[a-z]{2,}";

    private final SystemSettingsRepository repository;

    /** The saved settings, or the defaults when nothing was saved yet. */
    public SystemSettings getSettings() {
        return repository.findById(SystemSettings.ONLY_ID).orElseGet(SystemSettings::new);
    }

    @Transactional
    public SystemSettings updateSettings(SystemSettingsRequest request) {
        SystemSettings settings = getSettings();
        settings.setRegistrationOpen(request.registrationOpen());
        settings.setAllowedEmailDomain(normalizeDomain(request.allowedEmailDomain()));
        settings.setMaxReservationHours(request.maxReservationHours());
        return repository.save(settings);
    }

    /** Refuses an email outside the allowed domain. Subdomains are accepted. */
    public void requireAllowedEmail(String email) {
        String domain = getSettings().getAllowedEmailDomain();//just.edu.jo
        if (domain != null &&
                !email.endsWith("@" + domain) &&
                !email.endsWith("." + domain)) {
            throw badRequest("Only " + domain + " email addresses are allowed");
        }
    }

    private String normalizeDomain(String domain) {
        if (domain == null || domain.isBlank()) {
            return null;
        }
        String value = domain.trim().toLowerCase();
        if (value.startsWith("@")) {
            value = value.substring(1);
        }
        if (!value.matches(DOMAIN_PATTERN)) {
            throw badRequest("The email domain is not valid. Example: just.edu.jo");
        }
        return value;
    }
}
