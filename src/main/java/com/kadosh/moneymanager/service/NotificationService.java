package com.kadosh.moneymanager.service;

import com.kadosh.moneymanager.dto.ExpenseDTO;
import com.kadosh.moneymanager.entity.ProfileEntity;
import com.kadosh.moneymanager.repository.ProfileRepository;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.logging.Logger;

@Service
public class NotificationService {

//    private static final Logger logger = (Logger) LoggerFactory.getLogger(NotificationService.class);

    private final ProfileRepository profileRepository;
    private final EmailService emailService;
    private final ExpenseService expenseService;

    @Value("${money.manager.frontend.url}")
    private String frontendUrl;

    public NotificationService(ProfileRepository profileRepository, EmailService emailService, ExpenseService expenseService) {
        this.profileRepository = profileRepository;
        this.emailService = emailService;
        this.expenseService = expenseService;
    }

    @Scheduled(cron = "0 0 22 * * *", zone = "IST")
    public void sendDailyIncomeExpenseReminder() {
//        logger.info("Job started: sendDailyIncomeExpenseReminder()");

        List<ProfileEntity> profiles = profileRepository.findAll();

        for(ProfileEntity profile : profiles) {
            String body = "Hi " + profile.getFullName() + ",<br><br>" +
                    "This is a friendly reminder to add your incomes and expenses for today in Money Manager.<br><br>" +
                    "<a href="+frontendUrl+" style='display:inline-block;padding:10px 20px;background-color:#4CAF50;color:#fff;text-decoration:none;border-radius:5px;font-weight:bold;'>Go to Money Manager</a>" +
                    "<br><br>Best regards,<br>Money Manager Team";

            emailService.sendEmail(profile.getEmail(), "Daily reminder: Add your incomes and expenses",body);
        }

//        logger.info("Job completed: sendDailyIncomeExpenseReminder()");
    }

    @Scheduled(cron = "0 0 23 * * *", zone = "IST")
    public void sendDailyExpenseSummary() {
//        logger.info("Job started: sendDailyExpenseSummary()");

        List<ProfileEntity> profiles = profileRepository.findAll();

        for(ProfileEntity profile : profiles) {
            List<ExpenseDTO> todaysExpenses = expenseService.getExpensesForUserOnDate(profile.getId(), LocalDate.now());

            if(!todaysExpenses.isEmpty()) {
                StringBuilder table = new StringBuilder();
                table.append("<table style='border-collapse:collapse;width:100%;'>");
                table.append(
                        "<tr style='background-color:#f2f2f2;'>" +
                            "<th style='border:1px solid #ddd;padding:8px;'>Amount</th>" +
                            "<th style='border:1px solid #ddd;padding:8px;'>Category</th>" +
                        "</tr>"
                );

                int i = 1;
                for(ExpenseDTO expense : todaysExpenses) {
                    table.append("<tr>");
                    table.append("<td style='border:1px solid #ddd;padding:8px;'>").append(i++).append("</td>");
                    table.append("<td style='border:1px solid #ddd;padding:8px;'>").append(expense.getName()).append("</td>");
                    table.append("<td style='border:1px solid #ddd;padding:8px;'>").append(expense.getAmount()).append("</td>");
                    table.append("<td style='border:1px solid #ddd;padding:8px;'>")
                            .append(expense.getCategoryId() != null ? expense.getCategoryId() : "N/A")
                            .append("</td>");
                    table.append("</tr>");
                }

                table.append("</table>");

                String body = "Hi " + profile.getFullName() + ",<br/><br/>" +
                        "Here is a summary of your expenses for a today:<br/>" +
                        table + "<br/><br/>" +
                        "<br><br>Best regards,<br>Money Manager Team";

                emailService.sendEmail(
                        profile.getEmail(),
                        "Daily reminder: Add your incomes and expenses",
                        body
                );

            }
        }

//        logger.info("Job completed: sendDailyExpenseSummary()");
    }

}