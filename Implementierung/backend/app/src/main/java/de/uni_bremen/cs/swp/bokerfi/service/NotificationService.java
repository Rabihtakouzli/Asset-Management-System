package de.uni_bremen.cs.swp.bokerfi.service;

import de.uni_bremen.cs.swp.bokerfi.model.Asset;
import de.uni_bremen.cs.swp.bokerfi.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import org.springframework.scheduling.annotation.Scheduled;
import de.uni_bremen.cs.swp.bokerfi.model.AssetAssignment;
import de.uni_bremen.cs.swp.bokerfi.persistence.AssetAssignmentRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for handling notifications (M8).
 * Currently logs to console, but can be extended to use JavaMailSender.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final org.springframework.mail.javamail.JavaMailSender mailSender;
    private final AssetAssignmentRepository assignmentRepository;

    public NotificationService(org.springframework.mail.javamail.JavaMailSender mailSender,
            AssetAssignmentRepository assignmentRepository) {
        this.mailSender = mailSender;
        this.assignmentRepository = assignmentRepository;
    }

    /**
     * Notify user about asset assignment.
     */
    public void sendAssignmentNotification(User user, Asset asset, LocalDateTime returnDeadline) {
        sendEmail(user.getEmail(),
                "New Asset Assigned: " + asset.getName(),
                String.format(
                        "Hello %s %s,\n\nYou have been assigned the asset '%s' (Inventory #: %s).\n\nReturn Deadline: %s\n\nBest regards,\nSystem Management",
                        user.getFirstName(), user.getLastName(), asset.getName(), asset.getInventoryNumber(),
                        returnDeadline != null ? returnDeadline.toString() : "Indefinite"));
    }

    /**
     * Notify user about asset availability after repair/maintenance.
     */
    public void sendAvailabilityNotification(User user, Asset asset) {
        sendEmail(user.getEmail(),
                "Asset Available for Pickup: " + asset.getName(),
                String.format(
                        "Hello %s %s,\n\nYour asset '%s' (Inventory #: %s) is now available for pickup after maintenance/repair.\n\nPlease collect it at your earliest convenience.\n\nBest regards,\nSystem Management",
                        user.getFirstName(), user.getLastName(), asset.getName(), asset.getInventoryNumber()));
    }

    /**
     * Notify user about overdue return or potential loss.
     */
    public void sendReturnReminder(User user, Asset asset) {
        sendEmail(user.getEmail(),
                "Return Reminder: " + asset.getName(),
                String.format(
                        "Hello %s %s,\n\nPlease return the asset '%s' (Inventory #: %s) as soon as possible.\n\nIf you have already returned it, please contact support.\n\nBest regards,\nSystem Management",
                        user.getFirstName(), user.getLastName(), asset.getName(), asset.getInventoryNumber()));
    }

    private void sendEmail(String to, String subject, String text) {
        try {
            org.springframework.mail.SimpleMailMessage message = new org.springframework.mail.SimpleMailMessage();
            message.setFrom("System Management <noreply@bokerfi.de>");
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
            log.info("Email sent to {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    /**
     * Tägliche Überprüfung auf überfällige Assets (Täglich um 08:00 Uhr).
     */
    @Scheduled(cron = "0 0 8 * * ?") // Seconds Minutes Hours DayOfMonth Month DayOfWeek
    @Transactional(readOnly = true)
    public void checkForOverdueAssets() {
        log.info("Running daily overdue asset check...");
        java.util.List<AssetAssignment> overdue = assignmentRepository
                .findByActiveTrueAndReturnDeadlineBefore(LocalDateTime.now());

        if (overdue.isEmpty()) {
            log.info("No overdue assets found.");
            return;
        }

        log.info("Found {} overdue assets. Sending reminders...", overdue.size());
        for (AssetAssignment assignment : overdue) {
            if (assignment.getUser() != null && assignment.getAsset() != null) {
                sendReturnReminder(assignment.getUser(), assignment.getAsset());
            }
        }
    }
}
